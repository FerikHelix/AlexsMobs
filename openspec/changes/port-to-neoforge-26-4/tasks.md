# Tasks

## 1. Environment and branches

- [x] 1.1 Install or provision a JDK 25 and verify `java -version` reports 25 for the Gradle build.
- [x] 1.2 Add the upstream Alex's Mobs and Citadel remotes, fetch their `1.21` branches, and create `neoforge-26.4` while keeping `1.20` and a `neoforge-1.21.1` fallback; verify with `git branch --show-current` and `git status`.
- [x] 1.3 Update the Gradle wrapper to the 26.4-compatible Gradle 9.x release and verify `gradlew --version` reports the expected Gradle and Java 25.
- [x] 1.4 Record the pinned Alex's Mobs, Citadel, NeoForge `26.4.0.0-beta`, Gradle, and ModDevGradle versions in the change notes; verify the values match the build files.

## 2. Citadel 26.4 port

- [x] 2.1 Clone Citadel `1.21` into the sibling directory `../Citadel`; verify the checkout is on the expected branch and record its commit hash.
- [x] 2.2 Update the Citadel build to Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, and ModDevGradle 2.0.150; verify Gradle configuration succeeds.
- [x] 2.3 Compile Citadel and fix 26.4 API errors in its build/entrypoint layer; verify the error count drops to zero in that layer.
- [x] 2.4 Port Citadel's animation, model, book, pathfinding, and biome-spawn helpers used by Alex's Mobs, rewriting entity/TESR renderers onto `createRenderState`/`extractRenderState`/`SubmitNodeCollector` and screens onto `GuiGraphicsExtractor`; verify each package compiles.
- [ ] 2.5 Build the Citadel jar and verify it loads on a NeoForge 26.4 client or server without fatal errors. (Jar built: `citadel-26.4-2.7.1.jar`; runtime smoke test pending.)
- [x] 2.6 Record the Citadel 26.4 version and jar path; verify Alex's Mobs can resolve it.

## 3. Alex's Mobs build and toolchain

- [x] 3.1 Update `gradle.properties` and `settings.gradle` for Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Gradle 9.x, and ModDevGradle 2.0.150; verify Gradle configuration succeeds.
- [x] 3.2 Update `build.gradle` to resolve the Citadel 26.4 jar from the documented sibling path; verify the dependency resolves.
- [x] 3.3 Update `src/main/templates/META-INF/neoforge.mods.toml` for the 26.4 Minecraft/NeoForge ranges and required Citadel dependency; verify the generated metadata is correct.
- [x] 3.4 Run a compile spike and group the failures by subsystem (registries, items/blocks, entities, rendering, networking, worldgen, resources); verify the triage list covers every compiler error category.

## 4. Core registries and data components

- [ ] 4.1 Port registries, deferred holders, and data-component usage to the 26.4 API; verify the registry packages compile.
- [ ] 4.2 Port configuration loading and the `AMConfig`/`CommonConfig`/`BiomeConfig`/`DefaultBiomes` types; verify the config package compiles.
- [ ] 4.3 Port creative tabs, menus, recipes, loot, advancements, effects, enchantments, and painting/banner registries; verify those packages compile.

## 5. Items, blocks, and entities

- [ ] 5.1 Port items, spawn eggs, armor, tools, and item-client extension hooks; verify the item package compiles.
- [ ] 5.2 Port blocks, block entities, block-item wiring, and access-transformer entries; verify the block and tile-entity packages compile.
- [ ] 5.3 Port entity base classes, attributes, spawn placements, and shared entity utilities; verify the `entity` root package compiles.
- [ ] 5.4 Port entity AI and multipart/part entities; verify the `entity/ai` and multipart classes compile.
- [ ] 5.5 Port projectiles, thrown items, and network-synchronized entity data; verify those packages compile.

## 6. Client rendering and presentation

- [ ] 6.1 Port entity renderers to `createRenderState`/`extractRenderState`/`SubmitNodeCollector`, and port render states, models, and layer definitions to the 26.4 rendering API; verify the client model/render packages compile.
- [ ] 6.2 Port particles, shaders/render pipelines, GUI overlays/book rendering to `GuiGraphicsExtractor` + `GuiPipeline`, and item renderers to `SpecialModelRenderer`; verify the client packages compile.
- [ ] 6.3 Port client event handlers and Citadel-backed animation rendering; verify the client event packages compile.

## 7. Networking, events, and worldgen

- [ ] 7.1 Port the network channel and message classes to the 26.4 payload/codec API; verify the message package compiles.
- [ ] 7.2 Port server/common event handlers, capabilities, and mob-interaction events; verify the event packages compile.
- [ ] 7.3 Port biome/structure modifiers, features, POIs, and worldgen data; verify the world package compiles.

## 8. Data parity fixes

- [ ] 8.1 Add `data/alexsmobs/neoforge/structure_modifier/am_mob_spawns.json` using the structure-spawn type; verify the JSON parses and the datapack loads it.
- [ ] 8.2 Add `data/neoforge/loot_modifiers/global_loot_modifiers.json` listing the four modded loot modifiers; verify every listed ID has a matching file.
- [ ] 8.3 Add `data/minecraft/tags/item/music_discs.json` containing both Music Discs; verify the tag parses.
- [ ] 8.4 Normalize 26.4 data paths and compare the data inventory with 1.20.1; verify no gameplay data category is missing.

## 9. Parity audit

- [ ] 9.1 Add a repeatable parity audit (script or Gradle task) comparing registry IDs, asset paths, language keys, config keys, and normalized data paths against `1.20`; verify it runs on both trees.
- [ ] 9.2 Run the audit and record counts and accepted differences in the change directory; verify the recorded numbers match the output.
- [ ] 9.3 Fix every non-platform audit failure; verify the audit passes or only lists documented exceptions.

## 10. Runtime verification

- [ ] 10.1 Launch the dedicated server on NeoForge 26.4 with the Citadel jar; verify it reaches "Done" with no missing-registry, dependency, or mixin errors.
- [ ] 10.2 Launch the client on NeoForge 26.4; verify it reaches the main menu with Alex's Mobs and Citadel loaded and no fatal render/mixin errors.
- [ ] 10.3 Summon representative mobs and verify rendering, Citadel animations, sounds, drops, and spawn eggs.
- [ ] 10.4 Verify the restored spawn and loot data: confirm a structure-spawn modifier applies and a modded loot modifier can add its drop.

## 11. Documentation

- [ ] 11.1 Update `AGENTS.md` for the 26.4 layout: Java 25, Gradle 9.x, ModDevGradle 2.0.150, `src/main/templates`, NeoForge data directories, mixins, and the sibling Citadel port; verify every documented command runs.
- [ ] 11.2 Document the Citadel 26.4 checkout location, build order, pinned versions, and beta-pin policy in `README.md` or a setup note; verify a fresh checkout can follow the steps.
- [ ] 11.3 Update the README compatibility line for Minecraft 26.4 / NeoForge 26.4.0.0-beta; verify it matches the build metadata.

## 12. Final integration and commit

- [ ] 12.1 Run a clean `gradlew build` on `neoforge-26.4`; verify the jar is produced and the build log has no errors.
- [ ] 12.2 Re-run the parity audit and server/client smoke checks; verify the results still match the recorded baseline.
- [ ] 12.3 Review the final diff for accidental changes to `1.20`/1.21.1, committed binaries, or secrets; verify only intended files are staged.
- [ ] 12.4 Commit the 26.4 port with a message describing the beta baseline and the restored parity gaps; verify the commit contains no generated build output.

## Workflow follow-up

- Monitor NeoForge 26.4 for the first non-`-beta` build, then plan a verified bump and re-run the full audit/runtime checks.
- Archive the change after the project's review requirements are satisfied.
