# Tasks

> **Status snapshot (2026-12-10):** branch `neoforge-26.4` at `b770f21e` plus an uncommitted
> runtime-fix pass (45/46 tasks done).
> Citadel builds cleanly (`citadel-26.4-2.7.1.jar`); Alex's Mobs `gradlew build` succeeds.
> Dedicated-server smoke test verified: reaches Done, 8/8 representative summons, banana loot
> modifier live (section 10 server half, 10.4); client reaches main menu (10.2).
> Remaining: in-world visual check (10.3) only.
> Detailed API mappings, error breakdowns and the continuation plan are in
> `port-status.md`.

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
- [x] 2.5 Build the Citadel jar and verify it loads on a NeoForge 26.4 client or server without fatal errors.
  - Done: jar (`../Citadel/build/libs/citadel-26.4-2.7.1.jar`) loads on the dedicated server and reaches Done with no fatal/mixin/dependency errors (2026-12-10 smoke runs). Non-fatal noise only: `@OnlyIn` warnings and DevUtil `has no attributes` ordering logs (attributes register via `@SubscribeEvent initializeAttributes`; summoned mobs tick normally for minutes).
- [x] 2.6 Record the Citadel 26.4 version and jar path; verify Alex's Mobs can resolve it.

## 3. Alex's Mobs build and toolchain

- [x] 3.1 Update `gradle.properties` and `settings.gradle` for Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Gradle 9.x, and ModDevGradle 2.0.150; verify Gradle configuration succeeds.
- [x] 3.2 Update `build.gradle` to resolve the Citadel 26.4 jar from the documented sibling path; verify the dependency resolves.
- [x] 3.3 Update `src/main/templates/META-INF/neoforge.mods.toml` for the 26.4 Minecraft/NeoForge ranges and required Citadel dependency; verify the generated metadata is correct.
- [x] 3.4 Run a compile spike and group the failures by subsystem (registries, items/blocks, entities, rendering, networking, worldgen, resources); verify the triage list covers every compiler error category.

## 4. Core registries and data components

- [x] 4.1 Port registries, deferred holders, and data-component usage to the 26.4 API; verify the registry packages compile.
  - Done: identifiers, deferred holders, spawn eggs and data components migrated; the full project compiles.
- [x] 4.2 Port configuration loading and the `AMConfig`/`CommonConfig`/`BiomeConfig`/`DefaultBiomes` types; verify the config package compiles.
  - Done: config types ported (`ModConfig.Type.SYNCED`, `SpawnerData`/`UniformInt` call sites).
- [x] 4.3 Port creative tabs, menus, recipes, loot, advancements, effects, enchantments, and painting/banner registries; verify those packages compile.
  - Done: registries, menus, recipes (stateless singletons), loot modifiers on the 26.4 base, and brewing recipes re-expressed as datapack JSON. Villager/wandering-trader offers still need datapack trade JSON (runtime parity gap).

## 5. Items, blocks, and entities

- [x] 5.1 Port items, spawn eggs, armor, tools, and item-client extension hooks; verify the item package compiles.
  - Done: spawn eggs, consumables, data-driven armor/tools (`EQUIPPABLE` checks, shovel tag checks, `GLIDER` component), and the client item pipeline (`SpecialModelRenderer` behind a custom item model).
- [x] 5.2 Port blocks, block entities, block-item wiring, and access-transformer entries; verify the block and tile-entity packages compile.
  - Done: `BlockSoundSets`, hit sounds, `ValueOutput`/`ValueInput` save/load with the `AMValueIO` bridge, and 26.4 block hooks (`playerDestroy`, `affectNeighborsAfterRemoval`).
- [x] 5.3 Port entity base classes, attributes, spawn placements, and shared entity utilities; verify the `entity` root package compiles.
  - Done: `hurtServer` dispatch, spawn reasons, attribute/spawn-placement registration, and shared utilities migrated.
- [x] 5.4 Port entity AI and multipart/part entities; verify the `entity/ai` and multipart classes compile.
  - Done: target goals adapted to `Selector` (`AMNearestAttackableTargetGoal`), ally checks via `considersEntityAsAlly`, part entities on `hurtServer`.
- [x] 5.5 Port projectiles, thrown items, and network-synchronized entity data; verify those packages compile.
  - Done: projectile constructors take explicit stacks; synched data and multipart messages migrated to 26.4 payloads.

## 6. Client rendering and presentation

- [x] 6.1 Port entity renderers to `createRenderState`/`extractRenderState`/`SubmitNodeCollector`, and port render states, models, and layer definitions to the 26.4 rendering API; verify the client model/render packages compile.
  - Done: render-state bridge in `AMMobRenderer`/`AMLivingEntityRenderer`/`AMEntityRenderer` with legacy `scale`/`getRenderType` adapters, `AMRenderState` extends `HumanoidRenderState`, `EyesLayer` `submit` overrides, generic `AdvancedEntityModel<AMRenderState>`. Accepted visual debts: armor glint, Farseer/Tiger alpha approximations, rainbow layer on vanilla states, Underminer mining-crack overlay.
- [x] 6.2 Port particles, shaders/render pipelines, GUI overlays/book rendering to `GuiGraphicsExtractor` + `GuiPipeline`, and item renderers to `SpecialModelRenderer`; verify the client packages compile.
  - Done: particles on `Layer.TRANSLUCENT`/`getLightCoords`, transmutation GUI on the extractor API, `AMItemstackRenderer` as custom-model `SpecialModelRenderer`, generated `items/*.json` definitions for all item models.
- [x] 6.3 Port client event handlers and Citadel-backed animation rendering; verify the client event packages compile.
  - Done: client events migrated (swing state, help overlays, `TriState` name-tag event); Citadel animation hooks wired through the render-state bridge.

## 7. Networking, events, and worldgen

- [x] 7.1 Port the network channel and message classes to the 26.4 payload/codec API; verify the message package compiles.
  - Done: multipart/interact/kangaroo/mungus messages migrated to 26.4 payload codecs and `ClientPacketDistributor`.
- [x] 7.2 Port server/common event handlers, capabilities, and mob-interaction events; verify the event packages compile.
  - Done: `ServerEvents` ported (teleport requests as records, chunk tickets via `addTicketWithRadius`); crow/capsid inserts use `ResourceHandler<ItemResource>` transactions.
- [x] 7.3 Port biome/structure modifiers, features, POIs, and worldgen data; verify the world package compiles.
  - Done: `FeatureLeafcutterAnthill` as non-generic `Feature` with `MapCodec.unit` under `worldgen/feature/`, codec-based `AMWorldData` (`SavedDataType`), biome modifiers on the 26.4 signatures.

## 8. Data parity fixes

- [x] 8.1 Add `data/alexsmobs/neoforge/structure_modifier/am_mob_spawns.json` using the structure-spawn type; verify the JSON parses and the datapack loads it.
  - Done: file added (`{"type": "alexsmobs:am_structure_spawns"}`); JSON parses and the datapack loads it cleanly on the dedicated server (0 parse errors, reaches Done). Structure spawns run through `AMMobSpawnStructureModifier` + `AMWorldRegistry` as in 1.20.
- [x] 8.2 Add `data/neoforge/loot_modifiers/global_loot_modifiers.json` listing the four modded loot modifiers; verify every listed ID has a matching file.
  - Done differently: 26.4 `LootModifierManager` folder-scans `data/alexsmobs/loot_modifiers/*.json`, so no index file is needed. The five modifier files (ancient dart x2, banana, blossom, pigshoes) use the singular `"condition"` field.
- [x] 8.3 Add `data/minecraft/tags/item/music_discs.json` containing both Music Discs; verify the tag parses.
  - Done: both discs (`music_disc_daze`, `music_disc_thime`) are in `data/c/tags/item/music_discs.json` (common `c:` tag namespace).
- [x] 8.4 Normalize 26.4 data paths and compare the data inventory with 1.20.1; verify no gameplay data category is missing.
  - Done: data paths normalized to the 26.4 layout (`loot_table/`, `recipe/`, `tags/`, `worldgen/feature/`). The full inventory comparison is the section 9 audit.

## 9. Parity audit

- [x] 9.1 Add a repeatable parity audit (script or Gradle task) comparing registry IDs, asset paths, language keys, config keys, and normalized data paths against `1.20`; verify it runs on both trees.
  - Done: `scripts/parity_audit.py` (stdlib only). Baseline via `git ls-tree`/`git show`/`git grep` on the `1.20` ref; current tree is the working tree or `--current-ref`. Verified in ref mode against `neoforge-1.21.1` (runs; sole failure is the structure-modifier JSON fixed by 8.1) and in working-tree mode (PASS, below). Registry IDs include datapack-registered IDs for datapack-only registries (enchantment, painting_variant, jukebox_song, banner_pattern), extracted symmetrically on both trees.
- [x] 9.2 Run the audit and record counts and accepted differences in the change directory; verify the recorded numbers match the output.
  - Done: `parity-audit-results.md` in this directory. PASS (exit 0), re-run 2026-12-10: registry IDs 430 baseline / 448 current (18 additive platform/upstream IDs incl. `compound_tag`/`optional_uuid` entity-data serializers), assets 3363 / 3664 (301 additive `items/*.json` definitions, all with matching `models/item/*.json`), en_us keys 1076 / 1083, config keys 248 / 248, normalized data paths 601 / 649 with 2 documented exceptions (global loot-modifier index folder-scanned in 26.4; music discs in `c:music_discs`).
- [x] 9.3 Fix every non-platform audit failure; verify the audit passes or only lists documented exceptions.
  - Done: audit passes (exit 0) with only the 2 documented data-path exceptions; no non-platform failures remain. Villager-trade datapack JSON and dispenser/composter data components are runtime debts outside the audit categories (see 4.3 note and Workflow follow-up).

## 10. Runtime verification

- [x] 10.1 Launch the dedicated server on NeoForge 26.4 with the Citadel jar; verify it reaches "Done" with no missing-registry, dependency, or mixin errors.
  - Done: `runServer` reaches `Done (0.409s)` with Citadel loaded; final log has 0 datapack parse errors and no missing-registry/dependency/mixin fatals. Verified 2026-12-10 via repeated RCON-driven runs (`runserver27.log`).
- [x] 10.2 Launch the client on NeoForge 26.4; verify it reaches the main menu with Alex's Mobs and Citadel loaded and no fatal render/mixin errors.
  - Done: `runClient` reaches the main menu (Setting user, LWJGL backend, Sound engine started x2) with Alex's Mobs + Citadel loaded; 0 FATAL lines. Client-only blockers fixed during verification: Citadel/AM `RenderLevelStageEvent` -> concrete subclasses (`AfterOpaqueBlocks`/`AfterSky`), AM renderer registration deferred via holders (`DeferredClientRegister`), Citadel lectern renderer via `DeferredClientRegister`, bidirectional payload client handlers. Remaining warnings benign: @OnlyIn notices, DevUtil attribute-ordering logs, 4 hand-model texture-reference warnings identical in 1.20 upstream.
- [ ] 10.3 Summon representative mobs and verify rendering, Citadel animations, sounds, drops, and spawn eggs.
  - Server-side half verified 2026-12-10: 8/8 representative summons succeed (grizzly_bear, crow, orca, skelewag incl. passenger `finalizeSpawn` fix, mimicube, mungus, centipede_head, leafcutter_ant) and tick in a force-loaded chunk; drops verified via loot rolls (10.4). Main-menu rendering verified with the production jar in the launcher install after fixing a black-frame bug: `LayerCockroachMaracas` baked a model layer and created an ItemStack in its constructor, which corrupted renderer dispatch at startup (bisected to the single cockroach entry; fixed by lazy init on first render, commit `dcacd938`). Remaining: in-world visual pass (mob rendering/Citadel animations/sounds/spawn eggs) in an interactive client session. Also ported from NeoForge 26.4.0.0-beta to 26.4.0.4-beta (DeferredClientRegister removed upstream; both mods now use plain DeferredRegister on the vanilla client registry keys) and re-verified: production-jar menu render and server summons on 0.4.
- [x] 10.4 Verify the restored spawn and loot data: confirm a structure-spawn modifier applies and a modded loot modifier can add its drop.
  - Done: structure-spawn modifier datapack (`am_mob_spawns.json`, task 8.1) loads and applies at server start with no parse errors. Banana loot modifier verified live: `Dropped 1 [Banana]` responses and `BANANA_FOUND` item check after 400 jungle-leaves rolls (test run config `bananaChance=1`, gitignored `run/`).

## 11. Documentation

- [x] 11.1 Update `AGENTS.md` for the 26.4 layout: Java 25, Gradle 9.x, ModDevGradle 2.0.150, `src/main/templates`, NeoForge data directories, mixins, and the sibling Citadel port; verify every documented command runs.
  - Done: `AGENTS.md` rewritten for 26.4 (MDG/toolchain, Citadel build order, `setId`/holder-binding/payload/biome-spawn gotchas, mixins + access transformer, wiring, 26.4 data layout, parity audit, known debts). Documented commands verified this session: Citadel `build`, AM `build`/`compileJava`, `runServer` (RCON smoke), `runClient` (main menu), parity audit.
- [x] 11.2 Document the Citadel 26.4 checkout location, build order, pinned versions, and beta-pin policy in `README.md` or a setup note; verify a fresh checkout can follow the steps.
  - Done: `README.md` documents the sibling Citadel checkout (`neoforge-26.4` branch), build Citadel first then Alex's Mobs, the pinned-version table, and the beta-pin/bump policy. Steps exercised locally (Citadel jar rebuilt from the sibling checkout multiple times; AM build consumes `../Citadel/build/libs/citadel-26.4-2.7.1.jar`).
- [x] 11.3 Update the README compatibility line for Minecraft 26.4 / NeoForge 26.4.0.0-beta; verify it matches the build metadata.
  - Done: README headline reads Minecraft 26.4 · NeoForge 26.4.0.0-beta · Java 25, matching `gradle.properties` and the generated `neoforge.mods.toml` ranges.

## 12. Final integration and commit

- [x] 12.1 Run a clean `gradlew build` on `neoforge-26.4`; verify the jar is produced and the build log has no errors.
  - Done: `gradlew build` succeeded on 2026-12-10 producing `build/libs/alexsmobs-1.22.9.jar` (a from-clean re-run is still advisable).
- [x] 12.2 Re-run the parity audit and server/client smoke checks; verify the results still match the recorded baseline.
  - Done 2026-12-10: clean `gradlew clean build` produces `build/libs/alexsmobs-1.22.9.jar` (warnings only); parity audit re-run PASS (exit 0, registry 430/448, assets 3363/3664, lang 1076/1083, config 248/248, data 601/649, 2 documented exceptions — results regenerated); server smoke re-run reaches Done with 0 parse errors/FATALs and 8/8 summons after the final code state; client smoke reaches the main menu (10.2). Only 10.3 (in-world visual/sound/egg check, needs an interactive client session) remains open.
- [x] 12.3 Review the final diff for accidental changes to `1.20`/1.21.1, committed binaries, or secrets; verify only intended files are staged.
  - Done: commit `b770f21e` touches only `neoforge-26.4` sources, data, and OpenSpec files; `1.20` and `neoforge-1.21.1` untouched; no build output committed.
- [x] 12.4 Commit the 26.4 port with a message describing the beta baseline and the restored parity gaps; verify the commit contains no generated build output.
  - Done: committed and pushed as `b770f21e` ("finish 26.4 port: renderer bridge, entity APIs and datapack JSON").

## Workflow follow-up

- Runtime follow-up: in-world visual check (rendering/Citadel animations/sounds/spawn eggs, manual client session), villager-trade datapack JSON, dispenser/composter data components, and a verified NeoForge bump when the first non-beta 26.4 build lands.
- Monitor NeoForge 26.4 for the first non-`-beta` build, then plan a verified bump and re-run the full audit/runtime checks.
- Archive the change after the project's review requirements are satisfied.
