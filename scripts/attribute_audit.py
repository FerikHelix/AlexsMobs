#!/usr/bin/env python3
"""Entity attribute-completeness audit for the 26.4 tree.

Fails (exit 1) when a mob's attribute supplier cannot satisfy the attributes
its AI goals / vanilla superclass code paths read. Vanilla 26.4 code throws
``IllegalArgumentException: Can't find attribute ...`` at tick time when a
required attribute is missing from the supplier (e.g. ``TemptGoal.canUse()``
reads ``minecraft:tempt_range``, which only ``Animal``-based suppliers
provide). This audit encodes that contract at source level so regressions
fail fast, without launching the game:

1. Registration: every LivingEntity type must have a supplier registered in
   ``AMEntityRegistry`` (part entities and non-living types are exempt).
2. Tempt: Animal/TamableAnimal-hierarchy mobs, and any mob constructing a
   vanilla tempt path (``TemptGoal`` or a ``TemptGoal`` subclass that does not
   override ``canUse()``), must provide ``TEMPT_RANGE``.
3. Attack: mobs whose code (or instantiated AI classes) reads
   ``ATTACK_DAMAGE``, calls ``doHurtTarget``, or constructs
   ``MeleeAttackGoal`` must explicitly add ``ATTACK_DAMAGE`` (the Animal
   basis does not provide it).
4. Flying: mobs constructing vanilla ``FlyingMoveControl`` must provide
   ``FLYING_SPEED``.

Supplier contents are computed from the ``bakeAttributes()`` chain: the
vanilla base factories expand to their known attribute sets (see
``BASE_FACTORIES``) plus every explicit ``.add(Attributes.X, ...)``.

Usage:
    python scripts/attribute_audit.py [--root DIR] [--verbose]
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

# Intentional non-coverage, keyed by (entity class, rule). Empty today:
# every LivingEntity type satisfies all rules.
EXCEPTIONS: dict[tuple[str, str], str] = {
    # ("EntityExample", "tempt"): "reason",
}

# Vanilla 26.4 attribute bases (LivingEntity.createLivingAttributes, then
# Mob/Monster/Animal factories layer on top).
LIVING_BASE = {
    "MAX_HEALTH", "KNOCKBACK_RESISTANCE", "MOVEMENT_SPEED", "ARMOR",
    "ARMOR_TOUGHNESS", "MAX_ABSORPTION", "STEP_HEIGHT", "SCALE", "GRAVITY",
    "SAFE_FALL_DISTANCE", "FALL_DAMAGE_MULTIPLIER", "JUMP_STRENGTH",
    "ENTITY_INTERACTION_RANGE", "OXYGEN_BONUS", "BURNING_TIME",
    "EXPLOSION_KNOCKBACK_RESISTANCE", "WATER_MOVEMENT_EFFICIENCY",
    "MOVEMENT_EFFICIENCY", "ATTACK_KNOCKBACK", "CAMERA_DISTANCE",
    "WAYPOINT_TRANSMIT_RANGE", "BOUNCINESS", "AIR_DRAG_MODIFIER",
    "FRICTION_MODIFIER", "NAME_TAG_DISTANCE", "BELOW_NAME_DISTANCE",
}
MOB_BASE = LIVING_BASE | {"FOLLOW_RANGE"}
BASE_FACTORIES = {
    "createLivingAttributes": LIVING_BASE,
    "createMobAttributes": MOB_BASE,
    "createMonsterAttributes": MOB_BASE | {"ATTACK_DAMAGE"},
    "createAnimalAttributes": MOB_BASE | {"TEMPT_RANGE"},
}

# Vanilla superclass -> parent, for hierarchy resolution. Anything not listed
# here and not a repo class is treated as non-living (exempt).
VANILLA_PARENTS = {
    "TamableAnimal": "Animal",
    "Animal": "AgeableMob",
    "AgeableMob": "PathfinderMob",
    "WaterAnimal": "PathfinderMob",
    "Monster": "PathfinderMob",
    "PathfinderMob": "Mob",
    "Mob": "LivingEntity",
    "LivingEntity": None,
    "PartEntity": "Entity",
}

CLASS_RE = re.compile(r"class\s+(\w+)\s+extends\s+(\w+)")
TYPE_DECL_RE = re.compile(
    r"DeferredHolder<EntityType<\?>, EntityType<(\w+)>>\s+(\w+)"
)
PUT_RE = re.compile(r"event\.put\((\w+)\.get\(\),\s*(\w+)\.bakeAttributes\(\)")
ADD_RE = re.compile(r"\.add\(Attributes\.([A-Z_]+)")
BASE_CALL_RE = re.compile(
    r"(createLivingAttributes|createMobAttributes|createMonsterAttributes|createAnimalAttributes)\(\)"
)
ATTACK_READ_RE = re.compile(
    r"getAttribute(?:Value|BaseValue)?\(Attributes\.ATTACK_DAMAGE\)"
    r"|doHurtTarget\(|new MeleeAttackGoal\("
)


class EntityClass:
    def __init__(self, name: str, superclass: str, path: Path, text: str):
        self.name = name
        self.superclass = superclass
        self.path = path
        self.text = text


def load_classes(entity_dir: Path) -> dict[str, EntityClass]:
    classes: dict[str, EntityClass] = {}
    for path in sorted(entity_dir.rglob("*.java")):
        text = path.read_text(encoding="utf-8", errors="ignore")
        for m in CLASS_RE.finditer(text):
            classes.setdefault(
                m.group(1), EntityClass(m.group(1), m.group(2), path, text)
            )
    return classes


def hierarchy(classes: dict[str, EntityClass], name: str) -> list[str]:
    """Superclass chain for a repo class, ending at a vanilla root name."""
    chain: list[str] = []
    seen: set[str] = set()
    current = classes[name].superclass if name in classes else name
    while current is not None and current not in seen:
        seen.add(current)
        chain.append(current)
        if current in classes:
            current = classes[current].superclass
        elif current in VANILLA_PARENTS:
            current = VANILLA_PARENTS[current]
        else:
            break
    return chain


def is_living(classes: dict[str, EntityClass], name: str) -> bool:
    chain = hierarchy(classes, name)
    return "LivingEntity" in chain and "PartEntity" not in chain


def find_bake(classes: dict[str, EntityClass], name: str) -> tuple[str, str] | None:
    """(owning class, bakeAttributes body) resolving inherited bake methods."""
    for cls_name in [name] + hierarchy(classes, name):
        info = classes.get(cls_name)
        if info is None:
            continue
        m = re.search(r"bakeAttributes\(\)\s*\{", info.text)
        if m:
            body = info.text[m.end(): m.end() + 2000]
            end = body.find(";")
            return cls_name, body[:end] if end != -1 else body
    return None


def provided_attributes(body: str) -> tuple[set[str], set[str]]:
    """(all provided attributes, explicitly added attributes) for a bake body."""
    provided: set[str] = set()
    base = BASE_CALL_RE.search(body)
    if base:
        provided |= BASE_FACTORIES[base.group(1)]
    explicit = set(ADD_RE.findall(body))
    provided |= explicit
    return provided, explicit


def dangerous_tempt_ai(ai_classes: dict[str, EntityClass]) -> set[str]:
    """Repo AI classes extending TemptGoal without overriding canUse()."""
    dangerous = set()
    for name, info in ai_classes.items():
        if re.search(r"class\s+" + name + r"\s+extends\s+TemptGoal\b", info.text):
            if not re.search(r"boolean canUse\(\)", info.text):
                dangerous.add(name)
    return dangerous


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--root", default=str(Path(__file__).resolve().parent.parent))
    parser.add_argument("--verbose", action="store_true")
    args = parser.parse_args()

    root = Path(args.root)
    entity_dir = root / "src/main/java/com/github/alexthe666/alexsmobs/entity"
    classes = load_classes(entity_dir)
    ai_classes = {
        n: c for n, c in classes.items() if c.path.parent.name == "ai"
    }
    tempt_dangerous = dangerous_tempt_ai(ai_classes)
    ai_attack_readers = {
        n for n, c in ai_classes.items() if ATTACK_READ_RE.search(c.text)
    }

    registry_text = (entity_dir / "AMEntityRegistry.java").read_text(
        encoding="utf-8", errors="ignore"
    )
    type_to_class = {const: cls for cls, const in TYPE_DECL_RE.findall(registry_text)}
    supplier_class = {const: cls for const, cls in PUT_RE.findall(registry_text)}

    failures: list[str] = []
    checked = 0
    for const, cls in sorted(type_to_class.items()):
        if cls not in classes:
            failures.append(f"[registration] {cls} ({const}): class not found")
            continue
        if not is_living(classes, cls):
            continue
        checked += 1
        chain = hierarchy(classes, cls)
        branch = "Animal" if "Animal" in chain else "Monster-branch"
        info = classes[cls]

        def fail(rule: str, message: str) -> None:
            if (cls, rule) in EXCEPTIONS:
                return
            failures.append(f"[{rule}] {cls} ({const}): {message}")

        # Rule 1: registered supplier exists.
        if const not in supplier_class:
            fail("registration", "no attribute supplier registered in AMEntityRegistry")
            continue

        bake = find_bake(classes, supplier_class[const])
        if bake is None:
            fail("registration", "supplier class has no bakeAttributes()")
            continue
        provided, explicit = provided_attributes(bake[1])

        # Rule 2: tempt range.
        tempt_triggers = []
        if "Animal" in chain:
            tempt_triggers.append("Animal-hierarchy")
        if re.search(r"new TemptGoal\(", info.text):
            tempt_triggers.append("constructs TemptGoal")
        if re.search(r"new FlyingAITempt\(", info.text):
            tempt_triggers.append("constructs FlyingAITempt")
        for name in tempt_dangerous:
            if re.search(r"new " + name + r"\(", info.text):
                tempt_triggers.append(f"constructs {name}")
        if tempt_triggers and "TEMPT_RANGE" not in provided:
            fail(
                "tempt",
                "missing TEMPT_RANGE (via Animal base or explicit add); "
                f"triggers: {', '.join(sorted(set(tempt_triggers)))}",
            )

        # Rule 3: attack damage (explicit where the basis cannot supply it).
        attack_own = bool(ATTACK_READ_RE.search(info.text))
        attack_ai = sorted(
            n for n in ai_attack_readers if re.search(r"new " + n + r"\(", info.text)
        )
        if attack_own or attack_ai:
            if "ATTACK_DAMAGE" not in provided:
                fail("attack", "reads ATTACK_DAMAGE but supplier does not provide it")
            elif "Animal" in chain and "ATTACK_DAMAGE" not in explicit:
                fail(
                    "attack",
                    "reads ATTACK_DAMAGE on the Animal basis without an "
                    "explicit .add(Attributes.ATTACK_DAMAGE, ...)",
                )

        # Rule 4: flying speed.
        if re.search(r"new FlyingMoveControl\(", info.text) and "FLYING_SPEED" not in provided:
            fail("flying", "constructs FlyingMoveControl but supplier lacks FLYING_SPEED")

        if args.verbose:
            print(
                f"{cls}: branch={branch} tempt={'TEMPT_RANGE' in provided} "
                f"attack_explicit={'ATTACK_DAMAGE' in explicit}"
            )

    print(f"attribute_audit: checked {checked} LivingEntity types")
    if failures:
        print(f"FAIL: {len(failures)} problem(s):")
        for failure in failures:
            print(f"  {failure}")
        return 1
    print("PASS: all attribute suppliers complete")
    return 0


if __name__ == "__main__":
    sys.exit(main())
