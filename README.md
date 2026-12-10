# AlexsMobs

Minecraft mod that adds 80+ creatures. This branch is the port to
Minecraft 26.4 with NeoForge.

Latest release: https://github.com/FerikHelix/AlexsMobs/releases/latest

## Download and install

You need both jars. Citadel is a required dependency, not optional.

1. Install Minecraft 26.4 and NeoForge 26.4.0.4-beta from
   [neoforged.net](https://neoforged.net/). Run the installer and
   select your Minecraft installation.
2. Download both assets from the release page:
   - `alexsmobs-1.22.9.jar`
   - `citadel-26.4-2.7.1.jar` (required library mod)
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
- Citadel 2.7.1 for 26.4. It is included in the release download.
- Not compatible with Minecraft 1.20.1 or 1.21.1 installs. Use the
  `1.20` branch for 1.20.1 and the `neoforge-1.21.1` branch for 1.21.1.
- NeoForge stays pinned to 26.4.0.4-beta until a non-beta build is
  verified. To bump it: rebuild Citadel, update `neo_version` in
  `gradle.properties`, rerun the build and smoke tests, then run
  `python scripts/parity_audit.py`.

## Status

Stable release of the 26.4 port. Current checks:

- Playtested in game. Worlds load, mobs spawn and tick. The
  world creation crash about `tempt_range` is fixed.
- Dedicated server reaches Done with no datapack parse errors.
  Representative mobs summon and tick from the console.
- Client reaches the main menu with both mods loaded.
- Attribute audit (`scripts/attribute_audit.py`, run as part of
  `check` in `gradlew build`) and the summon-all GameTest
  (`gradlew.bat runGameTestServer`) pass for all 96 LivingEntity types.
- Parity audit against 1.20 (`scripts/parity_audit.py`): no missing
  registry IDs, assets, language keys, config keys, or data paths,
  apart from 2 documented exceptions. Results are in
  `openspec/changes/archive/2026-12-10-port-to-neoforge-26-4/`.
- A clean build produces `build/libs/alexsmobs-1.22.9.jar`.

One cosmetic bug is still open. See Known limitations below.

## What changed in the 26.4 port

- Build: ModDevGradle 2.0.150, Gradle 9.9.3, Java 25, official Mojang
  mappings (no Parchment build for 26.4 yet). Mod metadata is generated
  from `src/main/templates/META-INF/neoforge.mods.toml`.
- Rendering now uses 26.4 render states (`createRenderState`,
  `extractRenderState`, `SubmitNodeCollector`). Item models use
  `SpecialModelRenderer` with generated `assets/alexsmobs/items/*.json`
  definitions. GUI code uses `GuiGraphicsExtractor`.
- Networking uses 26.4 payload handlers. Custom entity data serializers
  are registered in `NeoForgeRegistries.ENTITY_DATA_SERIALIZERS`.
- Datapack formats moved to the 26.4 layout: string recipe ingredients,
  `uniform` loot rolls, `entity_properties` advancement conditions with
  `minecraft:` predicate keys, loot modifier `"type"` conditions, and
  singular data directories (`loot_table/`, `recipe/`, and so on).
  Armor repair item tags and the structure spawn datapack
  (`neoforge/structure_modifier/am_mob_spawns.json`) were added.
- 26.4 registration rules are applied throughout: `Properties.setId(...)`
  on blocks and items, deferred holder based client registration,
  concrete render stage event subclasses, and `addSpawn` for biome spawns.
- Citadel was ported in the sibling checkout. Its entity tag is now a
  data attachment. Several mixins were retargeted or removed for the
  26.4 clock and worldgen changes.

## Known limitations

- Spawn egg textures. Some spawn eggs show the missing texture
  checkerboard (purple and black) in creative inventory search. The mob
  still spawns normally. Fix is planned.
- Villager and wandering trader offers are not ported yet. They need
  datapack trade JSON. Dispenser and composter behaviours still need
  data components.
- Visual approximations remain in a few places: armor glint, Farseer and
  Tiger transparency, the rainbow nameplate layer, the Underminer crack
  overlay, and baby scale handling.
- Removed in 26.4 and the Citadel port: patreon and Tetris rendering,
  post effects, Tabula book rendering, and server day time tick rate
  scaling.
- Eight advancement icons that used animated `custom_render_display`
  items now show the plain item.

## Building

You need JDK 25 and network access on the first build. Build Citadel
first. This project expects its jar at
`../Citadel/build/libs/citadel-26.4-2.7.1.jar`, so clone both repos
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
