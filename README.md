# AlexsMobs

Minecraft mod that adds 80+ creatures. This branch is the port to
Minecraft 26.4 with NeoForge.

Latest release: https://github.com/FerikHelix/AlexsMobs/releases/latest

## Feature parity with the 1.20.1 original

Measured against the `1.20` baseline by `scripts/parity_audit.py`
(0 missing baseline IDs/paths/keys in every category, one documented
exception; recorded output in
`openspec/changes/fix-known-limitations/parity-audit-results.md`).
Attribute audit, GameTests (attribute completeness and fix-limitations), and
dedicated-server and client smokes pass; see
`openspec/changes/fix-known-limitations/verification-results.md`.

| Feature | 1.20.1 | 26.4 port (1.22.10) |
|---|---|---|
| Mobs, AI, multipart entities, projectiles (89 spawnable) | - | Ported |
| Blocks, items, models, textures, sounds | - | Ported |
| Biome and structure spawns, spawn config | - | Ported |
| Loot tables and loot modifiers | - | Ported (26.4 layout; index file replaced by folder scan) |
| Recipes, incl. brewing and special recipes | - | Ported |
| Advancements, incl. custom icons | - | Ported (8 fancy-item icons restored in 1.22.10) |
| Config options (248 keys) | - | Ported (248/248) |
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
## Credits

Original Alex's Mobs and Citadel by Alex Mod Guy (Alexthe666):
[AlexModGuy/AlexsMobs](https://github.com/AlexModGuy/AlexsMobs) and
[AlexModGuy/Citadel](https://github.com/AlexModGuy/Citadel).
This fork maintains the 26.4 port. Also Carro1001 and Paint_Ninja.

Note on the port: the Minecraft 26.4 port was written with the
assistance of an AI coding agent. Testing, verification, and release
decisions were done by the maintainer.

License: GNU Lesser General Public License, as declared in the mod
metadata.
## Download and install

You need both jars. Citadel is a required dependency, not optional.

1. Install Minecraft 26.4 and NeoForge 26.4.0.4-beta from
   [neoforged.net](https://neoforged.net/). Run the installer and
   select your Minecraft installation.
2. Download both assets from the release page:
   - `alexsmobs-1.22.10.jar`
   - `citadel-26.4-2.7.2.jar` (required library mod)
3. Copy both jars into the `mods` folder of your NeoForge instance:
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
   - Modpacks and other launchers: the instance `mods` folder
4. Start the NeoForge profile. Both mods should appear in the Mods
   list. Then create a new world or load an existing one.

Keep the jar file names unchanged.
## Compatibility

- Minecraft 26.4, NeoForge 26.4.0.4-beta, Java 25. The launcher
  provides the right Java for this version. You only need a JDK 25
  install yourself if you build from source.
- Citadel 2.7.2 for 26.4. It is included in the release download.
- Not compatible with Minecraft 1.20.1 or 1.21.1 installs. Use the
  `1.20` branch for 1.20.1 and the `neoforge-1.21.1` branch for 1.21.1.
- NeoForge stays pinned to 26.4.0.4-beta until a non-beta build is
  verified. To bump it: rebuild Citadel, update `neo_version` in
  `gradle.properties`, rerun the build and smoke tests, then run
  `python scripts/parity_audit.py`.

## Known limitations

- Visual approximations remain in a few places: armor glint, Farseer and
  Tiger transparency, the rainbow nameplate layer, the Underminer crack
  overlay, and baby scale handling.
- Removed in 26.4 and the Citadel port: patreon and Tetris rendering,
  post effects, server day time tick rate scaling, and Tabula book
  rendering. Tabula is no loss for this mod: every animal dictionary
  page carries an empty `tabula_renders` list (true in 1.20.1 as well)
  and illustrates through the working `entity_renders` instead.

## Building

You need JDK 25 and network access on the first build. Build Citadel
first. This project expects its jar at
`../Citadel/build/libs/citadel-26.4-2.7.2.jar`, so clone both repos
into the same parent directory. The 26.4 branches are on the
FerikHelix forks:

```powershell
git clone https://github.com/FerikHelix/Citadel.git
cd Citadel; git checkout neoforge-26.4; .\gradlew.bat build
cd ..
git clone https://github.com/FerikHelix/AlexsMobs.git
cd AlexsMobs; git checkout neoforge-26.4; .\gradlew.bat build
```

Use `./gradlew` on Unix. If your Citadel checkout is somewhere else,
update the `implementation files(...)` line in `build.gradle`.

Run a dev client or server with `gradlew.bat runClient` or
`gradlew.bat runServer`. To install a local build, copy both jars into
`mods` as described above, or just use the release jars.

Releases are built by [`.github/workflows/release.yml`](.github/workflows/release.yml).
Pushing a `v*` tag builds Citadel and Alex's Mobs from source on
JDK 25 and attaches both jars to a GitHub Release.
