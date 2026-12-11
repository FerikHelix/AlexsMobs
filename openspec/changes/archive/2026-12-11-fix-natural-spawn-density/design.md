# Design

## Context

See `proposal.md` for motivation and the `natural-spawning` spec delta for requirements. Facts verified on the `neoforge-26.4` branch (12 Dec 2026 testing) that shape this design:

- `DefaultBiomes` references 30 biome tags; 17 do not exist in 26.4. All are 1.20 `forge:*` ids. NeoForge 26.4 ships the equivalents under the common namespace `c:` (94 biome tags in the NeoForge universal jar), and Alex's Mobs' own `data/alexsmobs/tags/worldgen/biome/` tags (9 files) already use `c:`/`minecraft:` references.
- Simulated pool matching against the 69 vanilla biomes (26.4 tag data): plains/desert/swamp/snowy_plains/mushroom_fields and cold/frozen oceans have 0 Alex's Mobs CREATURE weight now; 8 species match no vanilla biome. Spawn weights and group sizes are byte-identical to 1.20, so this is a tag-resolution regression, not a tuning change.
- Citadel's `SpawnBiomeConfig.create()` reads `config/alexsmobs/<path>.json` if present (generated from `DefaultBiomes` on first run), so generated configs persist dead tags across updates. Confirmed in a fresh worktree `run/config/alexsmobs/*.json`.
- Vanilla chunk generation already seeds CREATURE packs: `NaturalSpawner.spawnMobsForChunkGeneration` (called from `NoiseBasedChunkGenerator`) loops while `random.nextFloat() < CREATURE_WORLD_GEN_SPAWN_PROBABILITY` (default `0.1F`), picks weighted species from the biome's effective `NATURAL_MOB_SPAWNS` settings, samples group count, tries up to 4 positions per animal using `SpawnPlacements.isSpawnPositionOk` + `checkSpawnRules(..., CHUNK_GENERATION, ...)`, then `finalizeSpawn` + `addFreshEntityWithPassengers`. Expected rate is ~0.11 packs per new chunk, CREATURE only — correct pools after the tag fix still leave first views mostly empty.
- NeoForge 26.4 `ChunkEvent.Load` exposes `isNewChunk()` (verified via `javap` against the universal jar), distinguishing freshly generated chunks from chunks loaded from disk — the hook for first-load-only seeding with no persisted flag bookkeeping.
- 88 biome spawns in `AMWorldRegistry` (51 CREATURE, 14 MONSTER, 9 WATER_AMBIENT, 7 AMBIENT, 7 WATER_CREATURE), all gated by config weight > 0 and by `BiomeConfig.test(...)` against the Citadel-generated pool configs.

## Goals / Non-Goals

**Goals:**

- Every default spawn-pool tag reference resolves in 26.4, restoring intended 1.20 pools (including correct negated exclusions), with an audit that fails if a dead reference returns.
- Existing installs' generated biome-spawn configs are migrated in place, preserving user customisations.
- Newly generated chunks are populated with a bounded number of natural packs from their effective biome spawn settings, for all categories, without re-seeding on reload.
- All new behaviour is config-toggleable and verified by fresh-world density counts before/after.

**Non-Goals:**

- No changes to 1.20 spawn weights or group sizes, entity registrations, or existing config keys.
- No new `MobCategory` and no changes to vanilla category caps.
- No Citadel repo changes; migration happens in Alex's Mobs before Citadel reads the files.
- No changes to structure spawns, the leafcutter-ant biome modifier/feature, fishing, or spawn-egg/summon behaviour.
- No pack seeding for chunks loaded from disk, already-explored worlds' existing chunks, or client-side.

## Decisions

### D1. Tag mapping: `forge:` → `c:` with designed special cases

| 1.20 ref | 26.4 ref | Notes |
|---|---|---|
| `forge:is_<x>` (15 refs) | `c:is_<x>` | 1:1 equivalents exist, incl. `c:no_default_monsters` = mushroom_fields + deep_dark |
| `forge:is_coniferous` | `c:is_tree/coniferous` | = `#c:is_taiga` + grove; only bald-eagle pool0 |
| `forge:is_dense/overworld` | `c:is_dense_vegetation/overworld` | komodo exclusion (negated), banana-slug pool2 |
| `forge:is_wasteland` | `c:is_wasteland` | Tag exists but is empty in 26.4; moose pool0 stays dead, pool1 (snowy+taiga) is the live intended path |

Special pools, decided individually rather than by blind rename:

- `MEADOWS` (gelada monkey): pool0 was `forge:is_plains AND forge:is_plateau`. In 26.4 `c:is_plains` is plains+sunflower only and `c:is_plateau` is meadow/cherry_grove/savanna_plateau/wooded_badlands, so the AND matches nothing. Replace pool0 with a single `REGISTRY_NAME minecraft:meadow` entry — the biome the 1.20 forge tags jointly described — keeping all other pools (Terralith/BOP names) unchanged.
- `SKREECHER`: pool0 is `NOT forge:no_default_monsters AND alexsmobs:skreechers_can_spawn_wardens` (= deep_dark only). `c:no_default_monsters` contains deep_dark, so a rename makes the pool unsatisfiable. Drop the negated entry from this pool only; the AM tag alone expresses the intent.
- `EMPTY` pools (warped mosco, void worm): intentional summon-only defaults; unchanged. The audit must not flag them (they reference no tags).

Alternative considered: define Alex's Mobs' own `forge:`-namespaced biome tags mirroring `c:` contents. Rejected: perpetuates a non-standard namespace, still needs the same migration, and loses common-tag interoperability with other mods' biomes.

### D2. Config auto-migration in `BiomeConfig.init`, before Citadel reads

`BiomeConfig.init()` currently builds `biomeConfigValues` by calling `SpawnBiomeConfig.create(id, data)` per entry, which reads the existing JSON if present. Before that call for each entry, Alex's Mobs will:

1. Resolve the same file Citadel will read: `<configDir>/alexsmobs/<biome-config-path>.json` (namespace from the config id, path + `.json` — mirroring Citadel's `SpawnBiomeConfig` file naming; verified against generated files in `run/config/alexsmobs/`).
2. If the file exists, parse it as the `SpawnBiomeData` JSON shape (`biomes[][]` pools of `{type, negate/remove, value}` — exact field names confirmed from Citadel's serializer during implementation).

   Implementation notes (task 1.2 findings, confirmed from Citadel sibling source + generated `run/config/alexsmobs/*.json`): the on-disk shape is `{"biomes": [[{"type": "BIOME_TAG"|"REGISTRY_NAME", "negate": <bool>, "value": "<id>"}], ...]}` — Gson field names of Citadel's `SpawnBiomeEntry` are exactly `type`, `negate`, `value`; outer array index is the pool (OR between pools, AND within a pool, matching `SpawnBiomeData.matches`). The file Citadel reads is `FMLPaths.CONFIGDIR/<namespace>/<path>.json` built from the config `Identifier` (e.g. `alexsmobs:gelada_monkey_spawns` → `config/alexsmobs/gelada_monkey_spawns.json`; `alexsmobs:skreecher` → `config/alexsmobs/skreecher.json`, whose pool0 is the negated `forge:no_default_monsters` entry plus `alexsmobs:skreechers_can_spawn_wardens`). Migration in task 2.1 must operate on this exact shape and path, rewriting pretty-printed JSON equivalently (Citadel reads it back with Gson, so formatting need not be byte-preserved, but entry order and unknown fields must be).
3. Rewrite `BIOME_TAG` values present in the D1 mapping table to their corrected values; apply the two special cases (remove the negated `no_default_monsters` entry in the skreecher file; no string replacement can express MEADOWS, so a pre-existing MEADOWS file with the old plains+plateau AND pool is left semantically repaired only by the D1 registry-name default if the file is regenerated — the migration instead rewrites that pool to the single `minecraft:meadow` registry entry when the file's pool0 exactly matches the pre-fix shape).
4. Write back only if something changed; preserve all unknown/custom entries untouched. On parse failure, log a warning and leave the file alone (Citadel will then apply its own error handling).

Alternative considered: fix migration inside Citadel's `SpawnBiomeConfig`. Rejected for this change: cross-repo, and Citadel is generic infrastructure that should not know Alex's Mobs' tag history. The AM-side pre-pass needs no Citadel change and ships with the mod that owns the pools.

### D3. Biome-spawn audit script

New `scripts/biome_spawn_audit.py`, modelled on `scripts/parity_audit.py`/`attribute_audit.py` (stdlib-only, exit non-zero on failure):

- Parse `DefaultBiomes.java` for every `BIOME_TAG` reference (both negated and required).
- Build the available-tag set from: the 26.4 Minecraft jar and NeoForge universal jar in the local Gradle cache / project `build/moddev/artifacts` (glob, same approach as existing audits' toolchain assumptions), plus Alex's Mobs' own `data/**/tags/worldgen/biome/*.json`.
- Fail listing each unresolved reference with its pool name. `EMPTY` pools and `REGISTRY_NAME` entries are out of scope (names for uninstalled modded biomes are legitimate).

Wire it into `check` like `attributeAudit` if the Gradle wiring follows the existing pattern cleanly (single sequential hub-file task); otherwise ship standalone and document in `AGENTS.md`. This is a build-file decision made in the implementation task, not a spec change.

### D4. First-load pack seeding on `ChunkEvent.Load(isNewChunk)`

A server-side handler (registered alongside existing spawn registration, in `world/`):

- Fires only when `event.isNewChunk()` is true and the level is a `ServerLevel`. Does nothing for disk-loaded chunks — that is the no-duplicate guarantee, with no persisted chunk flags to corrupt.
- Reads effective spawn settings exactly as vanilla chunk generation does: `level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos)` (this already includes NeoForge biome-modifier additions), and honours the `SPAWN_MOBS` game rule.
- Generalises vanilla's algorithm from CREATURE-only to every defined category in the settings: per chunk, spend from a config budget (`naturalPackSeedBudget`, pack attempts per chunk, default tuned by the verification counts — starting point 3); pick a weighted species from a category, sample its group count, then per animal try up to 4 positions in the chunk (top-non-colliding position via the species' heightmap/placement type, mirroring `NaturalSpawner`'s private helper), requiring `SpawnPlacements.isSpawnPositionOk`, collision-free spawn AABB, `SpawnPlacements.checkSpawnRules(..., EntitySpawnReason.CHUNK_GENERATION, ...)` (so `rollSpawn` gating and every registered/custom spawn predicate apply unchanged) and NeoForge's spawn-position hook. Spawn via `finalizeSpawn(..., CHUNK_GENERATION, groupData)` so herd/group data and species finalisation behaviour match natural generation.
- Category attempt order is shuffled per chunk so MONSTER/AMBIENT/WATER attempts do not starve CREATURE when the budget is small; failed placement attempts consume budget only per pack, not per animal position try.
- New config keys in the `spawns` section following the existing pattern (field defaults in `AMConfig`, `bake()`, `CommonConfig` spec): a boolean toggle (default on) and the budget integer (default from verification). New keys are additive; `parity_audit.py` exceptions/recorded results are updated for them.

Alternatives considered:

- *Raise `CREATURE_WORLD_GEN_SPAWN_PROBABILITY` via biome environment-attribute modification.* Rejected as the sole mechanism: CREATURE-only (user chose all categories), and raising the geometric-loop probability enough to feel populated (~0.75 for ~3 expected packs/chunk) also multiplies vanilla-animal generation packs in every biome, including ones where Alex's Mobs pools are intentionally absent.
- *Worldgen configured features placing packs.* Rejected: features run before final spawn-settings/biome-modifier resolution is convenient to reuse, would need per-species feature JSON for 88 spawns, and bypass `checkSpawnRules`/placement predicates modelled above.
- *Continuous top-up spawner ticking near players.* Rejected: more moving parts (player tracking, despawn interplay), and it does not address the first-view emptiness in newly generated chunks the user reported.

### D5. Verification by counts, not vibes

Implementation tasks include a fresh-world protocol (dedicated server or client, fixed seed) recording, per biome (plains/desert/forest/savanna/swamp at minimum): size of the effective Alex's Mobs pool, animal counts within 128 blocks at first load, +1 min and +5 min, before vs after. The audit script (D3) proves tag resolution mechanically; the counts prove the pools and seeding produce visible density. TPS/startup chunk-load time is eyeballed from server logs (tick times) to catch seeding stalls.

## Risks / Trade-offs

- [Seeding during chunk load slows generation or interacts with chunk ticket/threading] → Seeding runs in the `ChunkEvent.Load` handler on the server thread with a small hard budget; positions are inside the already-loaded chunk. Verified by chunk-load timing in the count protocol; toggle-off restores today's behaviour exactly.
- [Double population: vanilla generation packs + seeding in the same chunk] → Accepted by design (vanilla expected ~0.11 packs/chunk is noise against the budget); the budget is the tuning knob, and counts verify the total feels right.
- [MONSTER/WATER seeding mostly fails placement (daylight surface, dry chunk)] → Attempts are wasted budget, mitigated by shuffled category order and pack-level (not per-position) budget accounting. Underground monsters remain the natural spawner's job.
- [Config migration corrupts a hand-edited JSON] → Parse-then-rewrite only on recognised shapes; unparseable or unknown entries are left untouched and logged. Migration only replaces values in the D1 table (plus the two named special cases).
- [MEADOWS/SKREECHER special cases diverge from 1.20 pool text] → Both are documented repairs of pools that are unsatisfiable or empty under 26.4 tag contents; intent (meadow for gelada, deep_dark-only for skreecher) is preserved and called out in the audit exceptions/results.
- [New config keys fail parity audit] → Expected and handled: additive keys with documented exceptions in `parity_audit.py` results, per project convention for platform-required additions.
- [Seeding spawns species in chunks whose biome changed after generation (e.g. mungus-transformed chunks)] → Seeding reads settings at the position at load time, so transformed biomes seed their current pools; transformed-after-load chunks are not re-seeded (disk-loaded), matching vanilla generation behaviour.

## Migration Plan

1. Land tag fixes + audit script first (separate commits/tasks within the change): audit fails on current code, passes after D1. No behaviour change beyond restored pools.
2. Land config auto-migration (D2); verify against a copy of pre-fix `config/alexsmobs/*.json` files: diff shows only mapped values changed, custom entries intact.
3. Land pack seeding behind the new toggle (default on after count verification; if counts show problems, ship default off and tune).
4. Rollback: toggle off disables seeding. Tag/migration rollback is a plain revert — migrated configs contain `c:` values that even pre-fix code resolves in 26.4 for the mapped entries, so a revert does not strand configs.
5. Release-note line for upgraders: biome-spawn configs are auto-migrated; delete `config/alexsmobs/*_spawns.json` to regenerate from defaults.

## Open Questions

- Exact default seed budget value — decided by the D5 count protocol during implementation; spec behaviour (bounded, toggleable) does not depend on the number.
- Whether `check` wiring for the new audit follows the `attributeAudit` Gradle pattern cleanly — build-file detail settled in its implementation task.
