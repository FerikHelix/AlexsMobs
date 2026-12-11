## Alex's Mobs 1.22.11 — NeoForge (Minecraft 26.4)

Requires: Minecraft 26.4 · NeoForge 26.4.0.4-beta · Citadel 2.7.2 (included)

### Fixes

- Natural spawns restored in plains, desert, swamp and other biomes
  (dead 1.20 `forge:` biome tags mapped to the 26.4 `c:` tags).
  Species that never spawned before (orca, moose, guster, mungus,
  shoebill, ...) can appear in their intended biomes again.
- Newly generated chunks now come pre-populated with mob packs, so
  fresh areas feel alive immediately. Tune or disable with
  `naturalPackSeedingEnabled` / `naturalPackSeedBudget` in
  `config/alexsmobs.toml`.
- Biome-spawn configs from older builds are migrated automatically on
  startup. Delete `config/alexsmobs/*_spawns.json` to regenerate them
  from defaults.

### Install

1. Install Minecraft 26.4 and NeoForge 26.4.0.4-beta.
2. Download `alexsmobs-1.22.11.jar` and `citadel-26.4-2.7.2.jar` below
   (both required — keep the jar names unchanged).
3. Put both jars in your `mods` folder and launch.

### Known issues

- Visual approximations remain (armor glint, Farseer/Tiger alpha,
  baby scale); JEI is not ported yet. See the README for details.
- Leafcutter ants can crash the server when returning to their hive
  (known bug, fix in progress).

Original mod by Alex Mod Guy (Alex-the-666); 26.4 port by FerikHelix. LGPL.
