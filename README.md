# Alex's Mobs — NeoForge (Minecraft 26.4)

80+ creatures, blocks, items and more for Minecraft 26.4 with NeoForge.
Community port of Alex Mod Guy's Alex's Mobs (1.20.1) by FerikHelix.

**Download:** [Latest release](https://github.com/FerikHelix/AlexsMobs/releases/latest) —
`alexsmobs-1.22.11.jar` + `citadel-26.4-2.7.2.jar`
(Citadel is a required library mod, included in the release).

## Install

1. Install Minecraft 26.4 and NeoForge 26.4.0.4-beta (Java 25 is
   provided by the launcher).
2. Download both jars above. Keep the jar file names unchanged.
3. Put both jars in your `mods` folder and launch.

## Compatibility & upgrading

- Minecraft 26.4 · NeoForge 26.4.0.4-beta · Citadel 2.7.2 (in the
  release). Not compatible with Minecraft 1.20.1 or 1.21.1 installs.
- Upgrading from older 26.4 builds: generated biome-spawn configs
  (`config/alexsmobs/*_spawns.json`) are migrated automatically on
  startup; delete those files to regenerate them from defaults.
- Newly generated chunks are pre-populated with mob packs. Tune or
  disable via `naturalPackSeedingEnabled` / `naturalPackSeedBudget`
  in `config/alexsmobs.toml`.

## Known limitations

- Visual approximations: armor glint, Farseer/Tiger transparency,
  rainbow nameplate layer, Underminer crack overlay, baby scale.
- Removed in 26.4: Citadel patreon/Tetris rendering, post effects,
  Tabula book rendering (no loss — book pages use `entity_renders`),
  and server day-time tick-rate scaling.
- JEI integration is not ported yet (no JEI build for 26.4).
- Leafcutter ants can crash the server when returning to their hive
  (known bug).

<details>
<summary>Feature parity with the 1.20.1 original</summary>

Measured against the `1.20` baseline by `scripts/parity_audit.py`
(0 missing baseline IDs/paths/keys; recorded output in
`openspec/changes/fix-known-limitations/parity-audit-results.md`).
Attribute and biome-spawn audits and GameTests pass; see
`openspec/changes/archive/2026-12-11-fix-natural-spawn-density/verification-results.md`
for the latest spawn-density verification.

| Feature | 1.20.1 | 26.4 port (1.22.11) |
|---|---|---|
| Mobs, AI, multipart entities, projectiles (89 spawnable) | - | Ported |
| Blocks, items, models, textures, sounds | - | Ported |
| Biome and structure spawns, spawn config | - | Ported |
| Loot tables and loot modifiers | - | Ported (26.4 layout; index file replaced by folder scan) |
| Recipes, incl. brewing and special recipes | - | Ported |
| Advancements, incl. custom icons | - | Ported (8 fancy-item icons restored in 1.22.10) |
| Config options (248 keys) | - | Ported (248/248 baseline keys, +2 seeding keys in 1.22.11) |
| English language keys | - | Ported (1076/1076 baseline keys) |
| Villager and wandering trader offers | Code-registered | Ported in 1.22.10 (datapack trades, config gates) |
| Dispenser behaviours (projectiles, filled buckets) | Code-registered | Ported in 1.22.10 (datapack dispense behaviour) |
| Composter (banana, banana peel, acacia blossom, gongylidia) | - | Ported in 1.22.10 |
| Mungus biome transformation and revert | - | Ported in 1.22.10 (persists; client-synced both ways) |
| Lava Vision fluid and fog | - | Ported (effect-gated renderer via client mixin) |
| Spawn egg colours | - | Ported in 1.22.10 (owned template model, constant tints) |
| Animal Dictionary book | - | Ported (text, entity renders, recipes) |
| Transmutation table, capsid storage | - | Ported |
| Mob effects and potions | - | Ported |
| Custom item rendering (12 items) | Baked-model based | Ported (26.4 special-model path) |
| Citadel animations and models | - | Ported (render-state bridge) |
| Citadel fancy item / `custom_render_display` | - | Restored in Citadel 2.7.2 (dropped in the initial port) |
| Citadel lectern book rendering | - | Ported |
| JEI integration | Present | Not ported: no JEI build for 26.4 yet |
| Ghostly pickaxe custom model | Custom baked model | Partial: item works, renders as a plain handheld |
| Baby scale (custom `getScale`) | Custom values | Partial: 26.4 `getScale` is final; overrides deleted |
| Armor glint layers, Farseer/Tiger alpha, rainbow nameplate, Underminer crack overlay | Custom shaders/overlays | Partial: stock approximations (see Known limitations) |
| Citadel patreon/Tetris/capes, post-effect shaders, video and colour-mapped textures | - | Removed: 26.4 pipeline redesign; not used by AM gameplay |
| Server day-time tick-rate scaling | - | Removed: 26.4 clock redesign |
| Tabula JSON block-model loading, book Tabula renders | - | Removed: no AM-visible loss (book `tabula_renders` are empty in 1.20.1 too) |

</details>

## Credits

Original Alex's Mobs and Citadel by Alex Mod Guy (Alexthe666):
[AlexModGuy/AlexsMobs](https://github.com/AlexModGuy/AlexsMobs) and
[AlexModGuy/Citadel](https://github.com/AlexModGuy/Citadel).
Also Carro1001 and Paint_Ninja. The Minecraft 26.4 port was written
with the assistance of an AI coding agent; testing, verification, and
release decisions were done by the maintainer.

License: LGPL (see the mod metadata in the jar).

## Building

Requires JDK 25. This project's build expects the Citadel jar at
`../Citadel/build/libs/citadel-26.4-2.7.2.jar`, so clone both forks
into the same parent directory, build Citadel first, then this project:

```powershell
git clone https://github.com/FerikHelix/Citadel.git
cd Citadel; git checkout neoforge-26.4; .\gradlew.bat build
cd ..
git clone https://github.com/FerikHelix/AlexsMobs.git
cd AlexsMobs; git checkout neoforge-26.4; .\gradlew.bat build
```

Releases: push a `v*` tag (e.g. `v26.4-1.22.11`) —
[`.github/workflows/release.yml`](.github/workflows/release.yml)
builds both jars on JDK 25 and publishes them with
[`.github/release-notes.md`](.github/release-notes.md).
