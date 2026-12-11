# Proposal

## Why

On NeoForge 26.4, Alex's Mobs feel unnaturally sparse at first spawn: fresh areas look empty and several species never appear naturally at all. Testing on the `neoforge-26.4` branch found a verified root cause underneath the general spawn-fill behaviour — `DefaultBiomes` still references 1.20 `forge:is_*` biome tags, which do not exist in 26.4 (the common equivalents are `c:is_*`). Simulated against real 26.4 biome/tag data, plains, desert, swamp, snowy plains, mushroom fields and cold/frozen oceans currently have **zero** Alex's Mobs CREATURE spawn weight, and orca, hammerhead shark, mimic octopus, moose, guster, mungus, shoebill and others match no vanilla biome at all. This breaks the content-parity "Spawn modifiers apply" scenario (biome modifiers must be able to add the same mobs as 1.20.1), and generated `config/alexsmobs/*_spawns.json` files carry the dead tags back in on every startup. Even with correct pools, vanilla's shared category caps and slow natural fill mean a first view still feels empty compared to real-world animal density, so packs should be present when an area is first loaded.

## What Changes

- Fix all dead biome-tag references in `DefaultBiomes` for 26.4: map `forge:is_*` to `c:is_*` equivalents, with explicitly designed replacements for refs with no 1:1 equivalent (`forge:is_coniferous`, `forge:is_dense/overworld`) and for the `MEADOWS` pool (gelada monkey), which matches no vanilla biome even after a naive rename. Negated entries regain their intended exclusions (e.g. flying fish out of cold/hot oceans, platypus/crocodile out of frozen river, cave mobs out of mushroom fields).
- Auto-migrate existing installs: on startup, rewrite known `forge:` tag values to corrected values in `config/alexsmobs/*.json` biome-spawn configs before Citadel reads them, preserving user-customised biome lists instead of requiring manual deletion.
- Add a biome-spawn audit script that fails when any `DefaultBiomes` tag reference does not resolve in 26.4 (core, NeoForge common tags, or Alex's Mobs' own biome tags), so dead tags cannot silently return.
- Pre-populate natural packs on first chunk load: when a chunk is loaded for the first time, seed a bounded number of packs using the already-effective biome spawn settings (species weight, group size, category, spawn-placement/check-spawn rules), for all categories and dimensions, behind a config toggle with a density budget. No re-seeding when a previously populated chunk is reloaded.
- Add config entries for the pack-seeding toggle/budget (documented parity-audit exception for the new additive keys).
- Record before/after first-spawn density counts (fresh world, t=0 / 1 min / 5 min, plains/desert/forest/savanna/swamp) and update the known-debts/docs note for the stale-config migration.

No spawn weights, group sizes, entity registrations, or config keys from 1.20.1 are removed or renamed; default weights/groups stay as in 1.20.1 except where a corrected pool changes which biomes a species can appear in.

## Capabilities

### New Capabilities

- `natural-spawning`: Biome-tag validity for spawn pools, migration of generated biome-spawn configs, and first-load natural pack population that respects effective biome spawn settings, spawn-placement rules and category budgets.

### Modified Capabilities

- None. The existing `content-parity` requirement text ("Spawn modifiers apply … can add the same modded mobs as the 1.20.1 release") is unchanged; this change repairs its currently-failing 26.4 behaviour and adds the new `natural-spawning` capability above it.

## Impact

- Code: `src/main/java/com/github/alexthe666/alexsmobs/config/DefaultBiomes.java` (tag refs), `src/main/java/com/github/alexthe666/alexsmobs/config/BiomeConfig.java` (config auto-migration before Citadel `SpawnBiomeConfig.create` reads files), new chunk-load pack-seeding handler under `world/` (wired via the mod/game bus alongside existing spawn registration), `AMConfig` + `CommonConfig` (toggle/budget keys, `bake()`), `scripts/parity_audit.py` exceptions/recorded results for the new config keys.
- New tooling: `scripts/biome_spawn_audit.py` (read-only audit; optionally wired into `check` like `attributeAudit`).
- Data/config behaviour: existing `config/alexsmobs/*.json` files are rewritten in place for known dead tag values only; user-added entries are preserved. Fresh installs generate corrected configs directly.
- Dependencies: none new. Citadel stays a required sibling library; the migration runs in Alex's Mobs before Citadel reads the files, so no Citadel change is required. Chunk-load seeding uses NeoForge 26.4 chunk-load lifecycle and the effective `MobSpawnSettings` produced by the existing biome modifiers (`AMWorldRegistry.addBiomeSpawns`).
- Verification cost/risk: first-load seeding runs during chunk generation/load, so the design must bound attempts per chunk and be testable for TPS impact and duplicate-seeding on reload.
