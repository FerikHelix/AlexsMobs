#!/usr/bin/env python3
"""Repeatable content-parity audit: 1.20.1 baseline vs the 26.4 tree.

Compares registry IDs, asset paths, English language keys, config keys and
(normalized) data paths between a baseline git ref (default ``1.20``) and a
second tree, which is either the working tree (default) or another git ref
(``--current-ref``), so the audit can run on either checkout.

26.4 data-path renames are normalized away before comparison:
``advancement(s)``, ``loot_table(s)``, ``recipe(s)``, ``tags/{block,item,
entity_type}`` singulars, ``worldgen/configured_feature`` ->
``worldgen/feature``, ``data/<ns>/forge/`` -> ``data/<ns>/neoforge/`` and
``data/forge/`` -> ``data/c/``.

Paths that are intentionally absent in 26.4 are listed in ``EXCEPTIONS``
with the reason; they are reported but do not fail the audit. Anything else
present in the baseline but missing in the current tree fails (exit 1).
Additions in the current tree are reported as informational.

Usage:
    python scripts/parity_audit.py [--baseline-ref 1.20]
                                   [--current-ref <ref> | --current-dir .]
"""

from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

# Additive config keys on 26.4 with no 1.20.1 baseline counterpart
# (reported as informational additions by the Config keys section, never
# failures): naturalPackSeedingEnabled, naturalPackSeedBudget
# (fix-natural-spawn-density task 3.1, first-load pack seeding).

# Baseline (canonical) data paths intentionally absent on 26.4, with reason.
EXCEPTIONS = {
    # keys are in normalized (canonical) form, see normalize_data_path()
    "src/main/resources/data/c/loot_modifiers/global_loot_modifiers.json":
        "26.4 LootModifierManager folder-scans data/alexsmobs/loot_modifiers/*.json; no index file needed (task 8.2).",
    "src/main/resources/data/minecraft/tags/items/music_discs.json":
        "Moved to the common c:music_discs tag in data/c/tags/item/music_discs.json (task 8.3).",
}

REGISTER_RE = re.compile(r'register\("([^"]+)"')

# Registries that are datapack-only in 26.4: their IDs live in data file names.
DATA_REGISTRIES = ("enchantment", "painting_variant", "jukebox_song", "banner_pattern")
CONFIG_RE = re.compile(
    r'build\w+\(\s*builder\s*,\s*"([^"]+)"'   # buildBoolean/Int/Double(builder, "key", ...)
    r'|defineList\("([^"]+)"'
    r'|\.define\("([^"]+)"'
    r'|\.defineInRange\("([^"]+)"'
)


def normalize_data_path(path: str) -> str:
    """Map a data path from either layout to one canonical form."""
    p = path.replace("\\", "/")
    # namespace-level renames
    if p.startswith("src/main/resources/data/forge/"):
        p = "src/main/resources/data/c/" + p[len("src/main/resources/data/forge/"):]
    p = p.replace("/forge/biome_modifier/", "/neoforge/biome_modifier/")
    p = p.replace("/forge/structure_modifier/", "/neoforge/structure_modifier/")
    parts = p.split("/")
    out = []
    for i, seg in enumerate(parts):
        prev = parts[i - 1] if i else ""
        if seg == "advancement":
            seg = "advancements"
        elif seg == "loot_table":
            seg = "loot_tables"
        elif seg == "recipe":
            seg = "recipes"
        elif prev == "tags" and seg == "block":
            seg = "blocks"
        elif prev == "tags" and seg == "item":
            seg = "items"
        elif prev == "tags" and seg == "entity_type":
            seg = "entity_types"
        elif prev == "worldgen" and seg == "configured_feature":
            seg = "feature"
        out.append(seg)
    return "/".join(out)


class Tree:
    """A file tree backed by a git ref or by the working directory."""

    def __init__(self, ref: str | None, root: Path):
        self.ref = ref
        self.root = root

    def list_files(self, prefix: str) -> list[str]:
        if self.ref:
            out = subprocess.check_output(
                ["git", "ls-tree", "-r", "--name-only", self.ref, "--", prefix],
                cwd=self.root, text=True)
            return [l for l in out.splitlines() if l]
        base = self.root / prefix
        if not base.exists():
            return []
        return [str(p.relative_to(self.root)).replace("\\", "/")
                for p in base.rglob("*") if p.is_file()]

    def read_text(self, path: str) -> str:
        if self.ref:
            return subprocess.check_output(
                ["git", "show", f"{self.ref}:{path}"],
                cwd=self.root, text=True, errors="replace")
        return (self.root / path).read_text(encoding="utf-8", errors="replace")

    def registry_ids(self) -> set[str]:
        if self.ref:
            out = subprocess.run(
                ["git", "grep", "-h", "-o", "-E", r'register\("[^"]+',
                 self.ref, "--", "src/main/java"],
                cwd=self.root, capture_output=True, text=True).stdout
            ids = set()
            for line in out.splitlines():
                m = re.search(r'register\("([^"]+)', line)
                if m:
                    ids.add(m.group(1))
            return ids
        ids: set[str] = set()
        for p in (self.root / "src/main/java").rglob("*.java"):
            ids.update(REGISTER_RE.findall(p.read_text(encoding="utf-8", errors="replace")))
        return ids


def section(title: str, baseline: set[str], current: set[str],
            exceptions: dict[str, str] | None = None, verbose_added: bool = True) -> tuple[str, bool]:
    exceptions = exceptions or {}
    missing_all = sorted(baseline - current)
    missing = [m for m in missing_all if m not in exceptions]
    exc = [m for m in missing_all if m in exceptions]
    added = sorted(current - baseline)
    lines = [
        f"### {title}",
        "",
        f"- baseline: {len(baseline)}",
        f"- current: {len(current)}",
        f"- missing (FAIL): {len(missing)}",
    ]
    lines += [f"  - `{m}`" for m in missing]
    lines.append(f"- documented exceptions: {len(exc)}")
    lines += [f"  - `{e}` - {exceptions[e]}" for e in exc]
    lines.append(f"- added (informational): {len(added)}")
    if verbose_added:
        lines += [f"  - `{a}`" for a in added]
    return "\n".join(lines), not missing


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--baseline-ref", default="1.20")
    ap.add_argument("--current-ref", default=None,
                    help="git ref for the current tree (default: working tree)")
    ap.add_argument("--current-dir", default=".",
                    help="working tree root when --current-ref is not given")
    ap.add_argument("--output", default=None,
                    help="also write the report to this path (UTF-8)")
    args = ap.parse_args()

    root = Path(subprocess.check_output(
        ["git", "rev-parse", "--show-toplevel"], text=True).strip())
    baseline = Tree(args.baseline_ref, root)
    current = Tree(args.current_ref, root if args.current_ref else (root / args.current_dir).resolve())

    ok_all = True
    out = [
        "# Parity audit",
        "",
        f"- baseline ref: `{args.baseline_ref}`",
        f"- current: {'ref `' + args.current_ref + '`' if args.current_ref else 'working tree'}",
        "",
    ]

    # Registry IDs (`.register("id", ...)` literals across the Java tree,
    # plus datapack-registered IDs for datapack-only registries)
    def all_registry_ids(tree: Tree) -> set[str]:
        ids = tree.registry_ids()
        for cat in DATA_REGISTRIES:
            for p in tree.list_files(f"src/main/resources/data/alexsmobs/{cat}"):
                ids.add(Path(p).stem)
        return ids
    text, ok = section("Registry IDs (code + datapack registries)",
                       all_registry_ids(baseline), all_registry_ids(current))
    out += [text, ""]; ok_all &= ok

    # Asset paths
    asset_pre = "src/main/resources/assets/alexsmobs"
    b_assets = set(baseline.list_files(asset_pre))
    c_assets = set(current.list_files(asset_pre))
    text, ok = section("Asset paths", b_assets, c_assets, verbose_added=False)
    out += [text, ""]; ok_all &= ok
    item_defs = sorted(p for p in c_assets if "/items/" in p)
    orphan_defs = [p for p in item_defs
                   if p.replace("/items/", "/models/item/") not in c_assets]
    out += [f"26.4 item definitions (`assets/alexsmobs/items/*.json`): {len(item_defs)}; "
            f"without a matching `models/item/*.json`: {len(orphan_defs)}", ""]
    out += [f"  - `{o}`" for o in orphan_defs]
    if orphan_defs:
        ok_all = False
    out.append("")

    # Language keys
    lang = "src/main/resources/assets/alexsmobs/lang/en_us.json"
    b_lang = set(json.loads(baseline.read_text(lang)))
    c_lang = set(json.loads(current.read_text(lang)))
    text, ok = section("Language keys (en_us)", b_lang, c_lang)
    out += [text, ""]; ok_all &= ok

    # Config keys
    cfg = "src/main/java/com/github/alexthe666/alexsmobs/config/CommonConfig.java"
    def config_keys(tree: Tree) -> set[str]:
        keys: set[str] = set()
        for m in CONFIG_RE.finditer(tree.read_text(cfg)):
            keys.add(next(g for g in m.groups() if g))
        return keys
    text, ok = section("Config keys (CommonConfig)", config_keys(baseline), config_keys(current))
    out += [text, ""]; ok_all &= ok

    # Data paths (normalized)
    data_pre = "src/main/resources/data"
    b_data = {normalize_data_path(p) for p in baseline.list_files(data_pre)}
    c_data = {normalize_data_path(p) for p in current.list_files(data_pre)}
    text, ok = section("Data paths (normalized)", b_data, c_data, exceptions=EXCEPTIONS)
    out += [text, ""]; ok_all &= ok

    out.append("## Result")
    out.append("")
    out.append("PASS - no non-exception baseline content is missing."
               if ok_all else "FAIL - see missing entries above.")
    report = "\n".join(out) + "\n"
    if args.output:
        Path(args.output).write_text(report, encoding="utf-8")
    print(report)
    return 0 if ok_all else 1


if __name__ == "__main__":
    sys.exit(main())
