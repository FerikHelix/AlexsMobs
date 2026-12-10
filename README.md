# AlexsMobs

Minecraft mod that adds 80+ new creatures to the game.

## Compatibility

- Minecraft **26.4**, NeoForge **26.4.0.4-beta**, Java **25**
- Requires **Citadel 2.7.1+** (26.4 build — see Building; no published jar yet)
- This branch (`neoforge-26.4`) is not compatible with 1.20.1 or 1.21.1 installs.
  Use the `1.20` / `neoforge-1.21.1` branches for those versions.
- NeoForge is pinned to the 26.4.0.4-beta build until a non-beta build is verified.
  On bump: rebuild Citadel, update `neo_version` in `gradle.properties`, then
  re-run the build, smoke tests, and `python scripts/parity_audit.py`.

## Status

Port to 26.4 is implemented and verified by automated smoke tests:

- Dedicated server reaches Done with no datapack parse errors; representative
  mobs summon and tick via console commands.
- Client reaches the main menu with both mods loaded.
- Parity audit against 1.20 (`scripts/parity_audit.py`): no missing registry
  IDs, assets, language keys, config keys, or data paths (2 documented
  exceptions). Results in `openspec/changes/port-to-neoforge-26-4/`.
- Clean build produces `build/libs/alexsmobs-1.22.9.jar`.

Still open: an in-world visual pass (rendering details, sounds, spawn eggs)
needs a manual client session. Known limitations below.

## What changed in the 26.4 port

- Build: ModDevGradle 2.0.150, Gradle 9.9.3, Java 25, official Mojang mappings
  (no Parchment build for 26.4 yet). Mod metadata generated from
  `src/main/templates/META-INF/neoforge.mods.toml`.
- Rendering rewritten onto 26.4 render states (`createRenderState` /
  `extractRenderState` / `SubmitNodeCollector`), item models onto
  `SpecialModelRenderer` with generated `assets/alexsmobs/items/*.json`
  definitions, GUI onto `GuiGraphicsExtractor`.
- Networking on 26.4 payload handlers; custom entity-data serializers registered
  in `NeoForgeRegistries.ENTITY_DATA_SERIALIZERS`.
- Datapack formats updated to 26.4: string recipe ingredients, `uniform` loot
  rolls, `entity_properties` advancement conditions with `minecraft:` predicate
  keys, loot-modifier `"type"` conditions, singular data directories
  (`loot_table/`, `recipe/`, ...). Added armor-repair item tags and the
  structure-spawn datapack (`neoforge/structure_modifier/am_mob_spawns.json`).
- 26.4 registration rules applied throughout: `Properties.setId(...)` on all
  blocks/items, deferred (holder-based) client registration, concrete
  render-stage event subclasses, biome spawns via `addSpawn`.
- Citadel ported alongside (sibling checkout): entity tag is now a data
  attachment, several mixins retargeted or removed for the 26.4 clock/worldgen
  changes.

## Known limitations

- Villager and wandering-trader offers are not ported yet (need datapack trade
  JSON). Dispenser/composter behaviours still need data components.
- Visual approximations: armor glint, Farseer/Tiger transparency, rainbow
  nameplate layer, Underminer crack overlay, baby-scale handling.
- Removed with 26.4/Citadel: patreon and Tetris rendering, post-effects, Tabula
  book rendering, server day-time tick-rate scaling.
- Eight advancement icons that used animated `custom_render_display` items now
  show the plain item.

## Building

Requires JDK 25 and network access on first build. Citadel must be built first —
this build references `../Citadel/build/libs/citadel-26.4-2.7.1.jar` directly.

```powershell
git clone https://github.com/Alex-the-666/Citadel.git   # sibling directory
cd Citadel; git checkout neoforge-26.4; .\gradlew.bat build
cd ..\AlexsMobs; .\gradlew.bat build
```

(Use `./gradlew` on Unix.) If the Citadel checkout lives elsewhere, update the
`implementation files(...)` line in `build.gradle`.

Run with `gradlew.bat runClient` / `runServer`. To install into a launcher:
put `alexsmobs-1.22.9.jar` and `citadel-26.4-2.7.1.jar` in the mods folder of a
NeoForge 26.4.0.4-beta profile.
