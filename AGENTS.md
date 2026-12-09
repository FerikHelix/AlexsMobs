# AGENTS.md

Forge 1.20.1 mod (Java 17) adding 80+ mobs. Single Gradle module; Java lives under
`src/main/java/com/github/alexthe666/alexsmobs`, resources under `src/main/resources`.
No tests, CI, lint, or formatter configs exist.

## Build and verify

- Windows: `gradlew.bat build`, `gradlew.bat runClient`, `gradlew.bat runServer`.
  Unix: `./gradlew ...` (wrapper is Gradle 8.1.1).
- First build downloads NeoForge 47.1.65 and Citadel from CurseMaven; it needs network
  access and takes several minutes. `gradle.properties` intentionally disables the Gradle
  daemon and caps the heap at 3 GB.
- There is no test source set, so compiling via `build` is the only automated check.
  Verify behavior in `runClient` (e.g. `/summon alexsmobs:<entity_id>`).
- `runData` is declared, but there are no `GatherDataEvent` providers. Every JSON under
  `src/main/resources` is hand-written, and `src/generated/resources` is empty.
- `build` produces `build/libs/alexsmobs-<version>.jar`. The version is duplicated in
  `build.gradle` (`version = ...`) and `src/main/resources/META-INF/mods.toml`; bump both.

## Toolchain gotchas

- This is not ForgeGradle: the build uses the NeoForged Gradle plugin 6 with
  `mappings channel: 'official'`. Code uses Mojang names (`level()`, `getX()`, `Mth`,
  `RandomSource`), not MCP names (`world`, `posX`, `MathHelper`).
- Citadel (`com.github.alexthe666.citadel`, runtime >= 2.6.0) is a required library mod,
  but its source is not in this repo. Animation and model bases come from Citadel:
  `IAnimatedEntity`, `Animation.create(ticks)`,
  `AnimationHandler.INSTANCE.updateAnimations(this)`, `AdvancedEntityModel`,
  `AdvancedModelBox`.
- `build.gradle` wires `citadel.mixins.json` / `citadel.refmap.json` for Citadel's mixins,
  but this repo has no `@Mixin` classes or mixin config of its own. Do not add mixins
  expecting that config/refmap to include them; use the access transformer instead:
  `src/main/resources/META-INF/accesstransformer.cfg` (entries use SRG `f_*`/`m_*` names
  even with official dev mappings).

## Wiring

- `AlexsMobs.java` is the entrypoint. It registers the network channel, config
  (`ConfigHolder.COMMON_SPEC`, with `AMConfig.bake` on config load), events, and every
  `DeferredRegister`.
- Client code is split through `DistExecutor` (`ClientProxy` vs `CommonProxy`). Keep
  client-only imports out of common classes: `ClientProxy.clientInit()` registers every
  entity renderer imperatively with `EntityRenderers.register(...)`. There is no
  `EntityRenderersEvent.RegisterRenderers` usage; `AMModelLayers` only handles armor/player
  layer definitions.
- `AMEntityRegistry` holds entity types, attributes (`initializeAttributes` →
  `event.put`), and spawn placements. Other registries are the `AM*Registry` classes in
  their feature packages.
- Mob spawning is not configured per-mob in JSON. A mob needs a `Pair` in
  `config/BiomeConfig`, a `SpawnBiomeData` in `config/DefaultBiomes`, weight/rolls fields in
  `AMConfig` (default field, `bake()` assignment, and `CommonConfig` spec), plus a branch in
  `world/AMWorldRegistry.addBiomeSpawns` (or `modifyStructure` for structure spawns).
  Sparse-spawn gating belongs in the entity's `checkSpawnRules`, which returns
  `AMEntityRegistry.rollSpawn(AMConfig.<mob>SpawnRolls, ...)`.

## Adding a mob

`AMEntityRegistry` (type + spawn placement + attributes) → entity class and AI
(`entity/ai`) → model (`client/model`) + renderer (`client/render`) → renderer registration
in `ClientProxy.clientInit` → spawn egg in `AMItemRegistry` → sounds in `AMSoundRegistry`,
`assets/alexsmobs/sounds.json`, and `.ogg` files → spawn config (above) → loot table at
`data/alexsmobs/loot_tables/entities/<id>.json` → `assets/alexsmobs/lang/en_us.json`
(entity/item names, sound subtitles, advancements) → advancement JSON if applicable
(the creative tab auto-collects every item in `AMItemRegistry`).

## Assets and data

- Runtime content is under `src/main/resources/assets/alexsmobs` and
  `src/main/resources/data/alexsmobs`; `data/forge` and `data/minecraft` hold tag and loot
  overrides.
- Runtime translations are `assets/alexsmobs/lang/*.json`. Root `zh_cn.json` and
  `zh_tw.json` are partial out-of-src translation copies with fewer keys; do not edit them
  for runtime text.
