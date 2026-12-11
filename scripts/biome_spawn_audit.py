#!/usr/bin/env python3
"""Biome spawn-pool tag audit for the 26.4 tree.

Fails (exit 1) when a ``BIOME_TAG`` reference in ``DefaultBiomes.java``
does not resolve to a biome tag that exists in the loaded 26.4
environment. A missing tag is not a parse error anywhere: required
entries simply never match (whole pools/biomes/species silently dead)
and negated entries always pass (pools silently widened). The 1.20
``forge:is_*`` tags are the regression this guards: they do not exist
in 26.4, where the common equivalents live under ``c:``.

Available tags are collected from:

1. The patched Minecraft jar under ``build/moddev/artifacts/``
   (``data/<ns>/tags/worldgen/biome/*.json``).
2. The NeoForge universal jar in the local Gradle cache (same layout).
3. Alex's Mobs' own ``src/main/resources/data/*/tags/worldgen/biome/``.

``REGISTRY_NAME`` entries are out of scope (names for optional modded
biomes legitimately may not exist), as are pools with no tag entries
(the intentional ``EMPTY`` summon-only pools).

Usage:
    python scripts/biome_spawn_audit.py [--root DIR]
        [--default-biomes PATH] [--verbose]
"""

from __future__ import annotations

import argparse
import glob
import os
import re
import sys
import zipfile
from pathlib import Path

# Intentional non-coverage, keyed by (pool name, tag). Empty today:
# every referenced tag must resolve.
EXCEPTIONS: dict[tuple[str, str], str] = {
    # ("POOL_NAME", "mod:tag"): "reason",
}

ENTRY_RE = re.compile(
    r'addBiomeEntry\(BiomeEntryType\.BIOME_TAG,\s*(true|false),\s*"([^"]+)"\s*,\s*(\d+)\)'
)
BLOCK_RE = re.compile(
    r'public static final SpawnBiomeData (\w+) =(.+?);', re.S
)
TAG_PATH_RE = re.compile(r'data/([^/]+)/tags/worldgen/biome/(.+)\.json$')


def collect_jar_tags(jar_paths: list[Path]) -> set[str]:
    tags: set[str] = set()
    for jar in jar_paths:
        try:
            with zipfile.ZipFile(jar) as zf:
                for name in zf.namelist():
                    m = TAG_PATH_RE.match(name)
                    if m:
                        tags.add(f"{m.group(1)}:{m.group(2)}")
        except (OSError, zipfile.BadZipFile):
            continue
    return tags


def find_jars(root: Path) -> list[Path]:
    jars: list[Path] = []
    artifacts = root / "build" / "moddev" / "artifacts"
    if artifacts.is_dir():
        for jar in sorted(artifacts.glob("*.jar")):
            if "-sources" not in jar.name:
                jars.append(jar)
    gradle_home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
    pattern = str(
        gradle_home
        / "caches" / "modules-2" / "files-2.1" / "net.neoforged" / "neoforge"
        / "*" / "*" / "neoforge-*-universal.jar"
    )
    jars.extend(Path(p) for p in glob.glob(pattern))
    return jars


def collect_am_tags(root: Path) -> set[str]:
    tags: set[str] = set()
    data_dir = root / "src" / "main" / "resources" / "data"
    if data_dir.is_dir():
        for path in data_dir.glob("*/tags/worldgen/biome/*.json"):
            namespace = path.relative_to(data_dir).parts[0]
            rel = path.relative_to(data_dir / namespace / "tags" / "worldgen" / "biome")
            tags.add(f"{namespace}:{rel.with_suffix('').as_posix()}")
    return tags


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument(
        "--root",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="repository root (default: parent of scripts/)",
    )
    parser.add_argument(
        "--default-biomes",
        type=Path,
        default=None,
        help="alternate DefaultBiomes.java to audit (default: in-tree copy)",
    )
    parser.add_argument("--verbose", action="store_true")
    args = parser.parse_args()

    root: Path = args.root
    source = args.default_biomes or (
        root
        / "src/main/java/com/github/alexthe666/alexsmobs/config/DefaultBiomes.java"
    )
    if not source.is_file():
        print(f"FAIL: DefaultBiomes.java not found at {source}", file=sys.stderr)
        return 2
    text = source.read_text(encoding="utf-8")

    jars = find_jars(root)
    if not jars:
        print(
            "FAIL: no 26.4 jars found (build/moddev/artifacts or the Gradle "
            "cache); run a Gradle build first so ModDevGradle creates them",
            file=sys.stderr,
        )
        return 2
    available = collect_jar_tags(jars) | collect_am_tags(root)

    failures: list[str] = []
    checked = 0
    for block in BLOCK_RE.finditer(text):
        pool_name, body = block.group(1), block.group(2)
        for entry in ENTRY_RE.finditer(body):
            negate, tag = entry.group(1) == "true", entry.group(2)
            checked += 1
            if (pool_name, tag) in EXCEPTIONS:
                continue
            if tag not in available:
                kind = "negated" if negate else "required"
                failures.append(f"{pool_name}: {tag} ({kind} entry, unresolved)")
            elif args.verbose:
                print(f"ok: {pool_name}: {tag}")

    if failures:
        print(
            f"FAIL: {len(failures)} unresolved biome tag reference(s) "
            f"in DefaultBiomes.java:",
            file=sys.stderr,
        )
        for failure in sorted(set(failures)):
            print(f"  {failure}", file=sys.stderr)
        return 1

    print(
        f"PASS: all {checked} biome tag references in DefaultBiomes.java "
        f"resolve against {len(available)} available 26.4 biome tags"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
