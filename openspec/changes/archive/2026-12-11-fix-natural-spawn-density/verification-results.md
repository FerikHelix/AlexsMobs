# Verification results — fix-natural-spawn-density

Recorded during apply (tasks 3.2/3.3) on the `neoforge-26.4` worktree, dedicated server over RCON, JDK 25, Citadel NeoForge jar built first.

## Density protocol (tasks 3.2–3.3)

- Fresh worlds `density-on` (seeding enabled) and `density-off` (`naturalPackSeedingEnabled=false`), same seed `424242`, regenerated areas identical between runs.
- Per biome: `/locate` nearest point, `forceload add` a 7×7-chunk (49-chunk, 96×96-block) area around it, wait 25 s for generation/seeding, then count per species with `tp @e[type=<id>,x=<cx>,y=<cy>,z=<cz>,distance=..80] <cx> <cy> <cz>` ("Teleported N entities" = pack count found; teleporting to the centre is the counting method, so animals are gathered at the centre afterwards).
- Biome centres (seed 424242): plains (384, -128), savanna (-768, -992), desert (-2016, 1728), forest (256, -224), swamp (-1728, -1056).

### First-load counts (49 chunks per biome)

| Biome | Species | Seeding ON | Seeding OFF |
|---|---|---:|---:|
| plains | bison / crow / raccoon / sheep (control) | 0 / 7 / 0 / 0 | 0 / 0 / 0 / 0 |
| savanna | gazelle / elephant / kangaroo | 7 / 15 / 0 | 0 / 4 / 0 |
| desert | roadrunner / rattlesnake / jerboa | 2 / 9 / 0 | 0 / 0 / 0 |
| forest | grizzly bear / crow / blue jay | 11 / 18 / 5 | 2 / 6 / 5 |
| swamp | crocodile / shoebill / anaconda | 2 / 2 / 0 | 0 / 0 / 0 |
| **Total counted AM animals** | | **78** | **17** |

Every tested biome is above its toggle-off baseline (78 vs 17 overall). OFF counts are vanilla chunk-generation packs only (probability 0.1/chunk): desert, plains and swamp areas had zero Alex's Mobs animals with seeding off — desert and swamp pools were completely dead before the tag fix (`DefaultBiomes` `forge:` refs, task 1.3).

Defaults kept: `naturalPackSeedingEnabled = true`, `naturalPackSeedBudget = 3`. At budget 3 every biome clears its baseline without any observed chunk-load stall (all 49-chunk areas generated and seeded inside the 25 s settle windows; forceload responses immediate).

### Reload / no-duplicate-seeding check

Savanna area was unloaded (`forceload remove` + `save-all flush`) and re-added (disk load, `isNewChunk == false`):

- Seeding ON: elephant 15 before unload → 15 after reload (no duplicates). Gazelle 7 → 0: the counting teleport drops animals at the locate point `y=105`, well above savanna ground; gazelles (low health) died from the fall between sessions. Counting-method artefact, not seeding behaviour.
- Seeding OFF: elephant 4 → 4.

A later recount session on `density-on` (disk-loaded chunks, wider selector `y=95, distance=..100`, so not strictly comparable to the table above) also found the seeded animals persisted: plains crow 8, raccoon 7 (raccoons were outside the first run's 80-block sphere), forest grizzly 17, crow 18, blue jay 3. Bison remained 0 in the plains sample in both runs (plains pool-mix/variance in one 49-chunk sample; crow seeding in the same area proves the plains mechanism ran).

### +1 min / +5 min counts

Not measured as natural-fill growth: a dedicated server with no connected player does not run natural spawn attempts around forceloaded chunks, so counts after first load only change by deaths/dispersal. The +60 s recount attempted during this protocol was interrupted by the pre-existing leafcutter crash below (~7 s into the wait; the disk-load recount above is the persistence evidence). Player-present +1 min/+5 min fill remains vanilla behaviour (unchanged by this change); to eyeball it in a client: create a world, fly to a fresh plains/desert chunk, note first-view animals with seeding on vs off in `config/alexsmobs.toml`, then wait and recount.

Species with zero counts in both runs (bison, kangaroo, jerboa, anaconda in these samples) have stricter placement/roll gates (e.g. kangaroo spawn-block tag + brightness, jerboa 1-in-2 roll, anaconda sea-level cap) and are not evidence against the seeder, which demonstrably placed other species in the same areas and categories.

## Observed pre-existing issues (not introduced or touched by this change)

1. **Leafcutter ant server crash** while ticking in a forceloaded desert anthill area: `ClassCastException: IntArrayTag cannot be cast to CompoundTag` at `AMValueIO.writeBlockPos` (`AMValueIO.java:75`) via `EntityLeafcutterAnt.addAdditionalSaveData` ← `TileEntityLeafcutterAnthill.tryEnterHive` ← `ReturnToHiveGoal.tick`. Full report: `run/crash-reports/crash-2026-12-11_12.41.06-server.txt` in the test worktree. Leafcutter ants are anthill-feature spawns, not biome-settings spawns, so the seeder cannot create them; this change touches none of `AMValueIO`, `EntityLeafcutterAnt`, or `TileEntityLeafcutterAnthill`. Recommend a separate fix change.
2. **Citadel pathfinding NPE warnings** (`[Citadel Pathfinding Worker] Pathfinding Exception / NullPointerException`) while packs tick in forceloaded chunks — present in both seeding ON and OFF density runs (50 occurrences in the OFF run's log), absent in short smoke runs with no ticking packs.
3. **Config-unload exception on server stop** (`IllegalStateException: Cannot get config value before config is loaded` at `AMConfig.bake`, via `AlexsMobs.onModConfigEvent` during `ConfigTracker.unloadConfigs`) — reproduced on every dedicated-server stop before and after this change.

## Full verification suite (task 4.1, after all implementation)

Run serialized, Citadel first, JDK 25:

- Citadel `gradlew build` — SUCCESSFUL (NeoForge jar at `../Citadel/build/libs/citadel-26.4-2.7.2.jar`).
- Alex's Mobs `gradlew build` — SUCCESSFUL; `check` now runs `attributeAudit` and `biomeSpawnAudit` (7 tasks).
- `python scripts/parity_audit.py` — PASS (new `naturalPackSeedingEnabled`/`naturalPackSeedBudget` keys listed as additive informational, missing = 0).
- `python scripts/biome_spawn_audit.py` — PASS (169 tag references resolve).
- `python scripts/attribute_audit.py` — PASS (96 LivingEntity types).
- `gradlew runGameTestServer` — BUILD SUCCESSFUL, 3/3 tests pass, attribute checks `failures=0`. Note on baseline: the `fix_limitations` dispenser checks (emu egg, enderiophage rocket) **failed** in the pre-change baseline run earlier the same day and **passed** in this run; this change touches no dispenser/projectile code, so treat that test as flaky baseline timing, not a regression either way.
- Dedicated-server smoke — reaches Done, zero `Can't find attribute` errors, zero biome-config errors; config migration is idempotent (no `Migrated legacy biome tags` lines on the second start, configs already carry `c:` values).
