# Proposal

## Why

Creating a world crashes with `IllegalArgumentException: Can't find attribute minecraft:tempt_range` (ticking entity). Every Alex's Mobs entity builds its attributes from `Monster.createMonsterAttributes()`, which lacks `TEMPT_RANGE`; vanilla 26.4 `TemptGoal.canUse()` reads that attribute unconditionally, so any mob with a vanilla tempt goal throws on its first goal tick during natural spawn. 38 entities use `TemptGoal` directly and one more (`EntityBlueJay`, via `FlyingAITempt` inheriting vanilla `canUse()`) — all crash. The project has no lint/static-analysis setup to catch this class: `javac` compile succeeds and `scripts/parity_audit.py` only compares data/registry parity, never Java attribute contracts, so the bug survived a green `build`.

## What Changes

- Fix `bakeAttributes()` suppliers to match each entity's vanilla hierarchy: `Animal`/`TamableAnimal` entities switch from `Monster.createMonsterAttributes()` to `Animal.createAnimalAttributes()` (which supplies `TEMPT_RANGE`), keeping every explicit `ATTACK_DAMAGE` addition they already declare (vanilla `Mob.doHurtTarget` reads it); `WaterAnimal` tempt users (e.g. catfish) get an explicit `TEMPT_RANGE`; true monsters keep the Monster base unchanged.
- Register `TEMPT_RANGE` for all animal-hierarchy mobs (72 entities), not only the 39 that crash today, so future vanilla readers (brain sensors, datapack attribute functions) are covered.
- Add `scripts/attribute_audit.py`: a fast source-level audit (stdlib only, same pattern as `parity_audit.py`) that fails when a mob's supplier cannot satisfy the attributes its goals/code read — `TemptGoal`/`FlyingAITempt` ⇒ `TEMPT_RANGE`, vanilla `FlyingMoveControl` ⇒ `FLYING_SPEED`, melee/`ATTACK_DAMAGE` readers ⇒ `ATTACK_DAMAGE`, and every `LivingEntity` type ⇒ a registered supplier.
- Add NeoForge GameTests that summon each applicable mob type, tick it, and assert required attributes exist; add a `gameTestServer` run configuration so `gradlew runGameTestServer` exercises the real vanilla goal code paths.
- Wire both checks to fail immediately (audit failure or GameTest failure fails verification) rather than warn-only, since both encode crash contracts.
- Deferred follow-up (explicitly out of scope here): general Java static analysis (Error Prone / SpotBugs) and formatting. Those tools cannot detect this attribute contract and are better introduced separately in warn-only/baseline mode on this legacy codebase.

No breaking changes intended: mobs gain a supplier attribute they should have had; no registry IDs, save format, or public APIs change.

## Capabilities

### New Capabilities
- `entity-attributes`: completeness contract for entity attribute suppliers — every LivingEntity type must register the attributes its AI goals and vanilla superclass code paths read (tempt range, attack damage, flying speed), so ticking any mob can never throw "Can't find attribute".

### Modified Capabilities
<!-- No main specs exist yet (openspec/specs/ is empty; the port change is still in flight), so there is nothing to modify. -->
- (none)

## Impact

- **Code**: `bakeAttributes()` in ~72 animal-hierarchy entity classes under `src/main/java/com/github/alexthe666/alexsmobs/entity/` (base-class swap, explicit adds preserved); new audit script under `scripts/`; new GameTest classes (expected under a `gametest` package in the main source set, per NeoForge test-framework conventions for 26.4); `build.gradle` gains a `gameTestServer` run config and audit wiring. Citadel (sibling jar) is untouched — verified it has no tempt-goal entities.
- **Dependencies**: none added. Audit uses Python stdlib (like `parity_audit.py`); GameTests use the test framework already provided by ModDevGradle/NeoForge 26.4.0.4-beta.
- **Systems**: `gradlew build` unchanged (still compile-only); new verification commands are `python scripts/attribute_audit.py`, `gradlew runGameTestServer`, existing `python scripts/parity_audit.py`, and a `runServer` summon/tick smoke test. Existing worlds are expected to load unchanged (new supplier defaults apply on entity load); this is verified by smoke test rather than assumed.
- **Docs**: `AGENTS.md` build/verify section updated to describe the audit + GameTest commands once they exist.
