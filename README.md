# AlexsMobs

Minecraft mod that adds 80+ new creatures to the game.

> **First stable release for Minecraft 26.4 is out!** Download both jars
> (Alex's Mobs + the required Citadel library) from the
> [latest release](https://github.com/FerikHelix/AlexsMobs/releases/latest)
> — see [Download & install](#download--install) below.
>
> Huge shoutout to **Alex Mod Guy (Alexthe666)**, creator of the original
> [Alex's Mobs](https://github.com/AlexModGuy/AlexsMobs) and
> [Citadel](https://github.com/AlexModGuy/Citadel). This 26.4 port stands
> on his work.

## Download & install

1. Install **Minecraft 26.4** and **NeoForge 26.4.0.4-beta**
   ([neoforged.net](https://neoforged.net/)) — run the NeoForge installer
   and select your Minecraft installation.
2. Download **both** jars from the
   [latest release](https://github.com/FerikHelix/AlexsMobs/releases/latest):
   - `alexsmobs-1.22.9.jar` — the mod itself
   - `citadel-26.4-2.7.1.jar` — **required** library mod (Alex's Mobs will
     not load without it; NeoForge reports the missing dependency)
3. Put both jars into the `mods` folder of your NeoForge instance, e.g.:
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
   - Modpacks/launchers: the instance's `mods` folder
4. Launch the NeoForge profile. Alex's Mobs and Citadel should appear in
   the Mods list, and you can create a new world or load an existing one.

Do not rename the jars.

## Compatibility

- Minecraft **26.4**, NeoForge **26.4.0.4-beta**, Java **25** (bundled with
  the launcher for this version; a separate JDK is only needed to build
  from source)
- Requires **Citadel 2.7.1** (26.4 build) — included in the release
  download above
- This branch (`neoforge-26.4`) is not compatible with 1.20.1 or 1.21.1
  installs. Use the `1.20` / `neoforge-1.21.1` branches for those versions.
- NeoForge is pinned to the 26.4.0.4-beta build until a non-beta build is
  verified. On bump: rebuild Citadel, update `neo_version` in
  `gradle.properties`, then re-run the build, smoke tests, and
  `python scripts/parity_audit.py`.

## Status

First stable release of the 26.4 port. Verified:

- Playtested in-world: worlds load, mobs spawn and tick (the world-creation
  `tempt_range` crash is fixed).
- Dedicated server reaches Done with no datapack parse errors;
  representative mobs summon and tick via console commands.
- Client reaches the main menu with both mods loaded.
- Attribute audit (`scripts/attribute_audit.py`, wired into
  `gradlew build` via `check`) and the summon-all GameTest
  (`gradlew.bat runGameTestServer`) pass over all 96 LivingEntity types.
- Parity audit against 1.20 (`scripts/parity_audit.py`): no missing
  registry IDs, assets, language keys, config keys, or data paths
  (2 documented exceptions). Results in
  `openspec/changes/archive/2026-12-10-port-to-neoforge-26-4/`.
- Clean build produces `build/libs/alexsmobs-1.22.9.jar`.

Still open (cosmetic): some spawn eggs show the missing-texture
(purple/black checkerboard) texture in creative inventory search.
Spawning and ticking are unaffected; a fix is tracked for a follow-up
release. Known limitations below.

## What changed in the 26.4 port

- Build: ModDevGradle 2.0.150, Gradle 9.9.3, Java 25, official Mojang
  mappings (no Parchment build for 26.4 yet). Mod metadata generated from
  `src/main/templates/META-INF/neoforge.mods.toml`.
- Rendering rewritten onto 26.4 render states (`createRenderState` /
  `extractRenderState` / `SubmitNodeCollector`), item models onto
  `SpecialModelRenderer` with generated `assets/alexsmobs/items/*.json`
  definitions, GUI onto `GuiGraphicsExtractor`.
- Networking on 26.4 payload handlers; custom entity-data serializers
  registered in `NeoForgeRegistries.ENTITY_DATA_SERIALIZERS`.
- Datapack formats updated to 26.4: string recipe ingredients, `uniform`
  loot rolls, `entity_properties` advancement conditions with
  `minecraft:` predicate keys, loot-modifier `"type"` conditions, singular
  data directories (`loot_table/`, `recipe/`, ...). Added armor-repair
  item tags and the structure-spawn datapack
  (`neoforge/structure_modifier/am_mob_spawns.json`).
- 26.4 registration rules applied throughout: `Properties.setId(...)` on
  all blocks/items, deferred (holder-based) client registration, concrete
  render-stage event subclasses, biome spawns via `addSpawn`.
- Citadel ported alongside (sibling checkout): entity tag is now a data
  attachment, several mixins retargeted or removed for the 26.4
  clock/worldgen changes.

## Known limitations

- Spawn-egg textures: some spawn eggs render with the missing-texture
  checkerboard in creative inventory search (cosmetic; fix in progress).
- Villager and wandering-trader offers are not ported yet (need datapack
  trade JSON). Dispenser/composter behaviours still need data components.
- Visual approximations: armor glint, Farseer/Tiger transparency, rainbow
  nameplate layer, Underminer crack overlay, baby-scale handling.
- Removed with 26.4/Citadel: patreon and Tetris rendering, post-effects,
  Tabula book rendering, server day-time tick-rate scaling.
- Eight advancement icons that used animated `custom_render_display`
  items now show the plain item.

## Building

Requires JDK 25 and network access on first build. Citadel must be built
first — this build references `../Citadel/build/libs/citadel-26.4-2.7.1.jar`
directly, so the two repos must be siblings. The 26.4 Citadel branch lives
on this fork:

```powershell
git clone https://github.com/FerikHelix/Citadel.git
cd Citadel; git checkout neoforge-26.4; .\gradlew.bat build
cd ..
git clone https://github.com/FerikHelix/AlexsMobs.git
cd AlexsMobs; git checkout neoforge-26.4; .\gradlew.bat build
```

(Use `./gradlew` on Unix.) If the Citadel checkout lives elsewhere, update
the `implementation files(...)` line in `build.gradle`.

Run with `gradlew.bat runClient` / `runServer`. To install a local build,
copy `alexsmobs-1.22.9.jar` and `citadel-26.4-2.7.1.jar` into the `mods`
folder as in [Download & install](#download--install) — or just use the
official release jars.

Releases are built by [`.github/workflows/release.yml`](.github/workflows/release.yml):
pushing a `v*` tag builds Citadel + Alex's Mobs from source on JDK 25 and
publishes both jars to the GitHub Release.

## Credits

Huge shoutout to **Alex Mod Guy (Alexthe666)** — creator of the original
Alex's Mobs and Citadel. This fork maintains the Minecraft 26.4 /
NeoForge port. Additional thanks to Carro1001 and Paint_Ninja.

License: GNU Lesser General Public License, as declared in the mod
metadata.
