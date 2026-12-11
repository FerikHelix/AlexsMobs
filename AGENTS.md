# AGENTS.md

NeoForge 26.4 mod (Minecraft 26.4, Java 25) adding 80+ mobs. Single Gradle module;
Java lives under `src/main/java/com/github/alexthe666/alexsmobs`, resources under
`src/main/resources`, and the mod metadata template under `src/main/templates`
(expanded into `neoforge.mods.toml` at build time). No CI, lint, or formatter
configs exist; verification is compile plus the audits/GameTests below. The 26.4 port is tracked in
`openspec/changes/port-to-neoforge-26-4/` (`tasks.md`, `port-status.md`).

## Build and verify

- Toolchain: JDK 25, Gradle wrapper 9.9.3, ModDevGradle 2.0.150, NeoForge
  `26.4.0.4-beta` (`neo_version` in `gradle.properties`), official Mojang mappings
  (Parchment has no 26.4 build yet). The default shell `java` may be 21 — set
  `JAVA_HOME` to a JDK 25 install explicitly before any Gradle command.
- **Build order matters:** Citadel is a sibling checkout (`../Citadel`, branch
  `neoforge-26.4`) and this build depends on its jar directly:
  `implementation files('../Citadel/build/libs/citadel-26.4-2.7.2.jar')`. Build it
  first (`..\Citadel\gradlew.bat -p ..\Citadel build`), then this project. A stale
  or missing Citadel jar surfaces as confusing compile errors long after the fact.
- Windows: `gradlew.bat build`, `gradlew.bat runClient`, `gradlew.bat runServer`.
  Unix: `./gradlew ...`. First build downloads Minecraft/NeoForge artifacts; it
  needs network access and takes several minutes. `gradle.properties` disables the
  Gradle daemon and caps the heap at 3 GB.
- `build` produces `build/libs/alexsmobs-<version>.jar`. The version is duplicated
  in `build.gradle` (`version = ...`) and `gradle.properties` (`mod_version`);
  bump both. `neoforge.mods.toml` is generated from
  `src/main/templates/META-INF/neoforge.mods.toml` — do not edit a checked-in copy.
- There is no test source set, so `build` is the only automated compile check.
  Verify behavior in `runClient`/`runServer` (e.g. `/summon alexsmobs:<entity_id>`;
  the server smoke test during the port drove summons and loot rolls over RCON
  with `enable-rcon=true` in the gitignored `run/server.properties`).
- `runData` is declared, but there are no `GatherDataEvent` providers. Every JSON
  under `src/main/resources` is hand-written; `src/generated/resources` is empty.
- Parity audit: `python scripts/parity_audit.py` compares registry IDs, asset
  paths, language keys, config keys, and normalized data paths against the `1.20`
  ref and must PASS (documented exceptions only) after any data/registry change.
  Recorded results: `openspec/changes/archive/2026-12-10-port-to-neoforge-26-4/parity-audit-results.md`.
- Attribute audit: `python scripts/attribute_audit.py` checks every
  `LivingEntity` type's attribute supplier is complete (tempt range for
  animal/tempt mobs, explicit attack damage for melee readers, flying speed
  for `FlyingMoveControl` users, a registered supplier for all). Vanilla
  throws `Can't find attribute ...` at tick time when a supplier is
  incomplete, which `javac` cannot catch. The audit also runs as the
  `attributeAudit` Gradle task inside `check` (interpreter overridable via
  the `PYTHON` env var) and must PASS after any entity/AI change.
- Attribute GameTest: `gradlew.bat runGameTestServer` runs the summon-all
  test in `gametest/AttributeCompletenessTest` (registered via
  `RegisterGameTestsEvent`): it spawns every non-part `LivingEntity` type,
  asserts the same required attributes as the audit, then ticks them so real
  goal selectors exercise. A missing attribute fails the run naming the mob
  type and attribute. Run it after entity/AI attribute changes; like other
  runs it needs the Citadel jar built first.
- Biome spawn audit: `python scripts/biome_spawn_audit.py` checks every
  `BIOME_TAG` reference in `config/DefaultBiomes` resolves against the
  26.4 core/NeoForge common (`c:`) biome tags plus Alex's Mobs' own tags.
  It also runs as the `biomeSpawnAudit` Gradle task inside `check` and
  must PASS after any spawn-pool change; a dead tag silently makes pools
  match nothing (or, when negated, match everything).

## Toolchain gotchas (26.4)

- This is not ForgeGradle: the build uses ModDevGradle 2.0.150. Code uses Mojang
  names (`level()`, `getX()`, `Mth`, `RandomSource`), not MCP names.
- Every block/item `Properties` must carry an id (`Properties.setId(...)`), or
  registration throws at runtime. Items go through
  `AMItemRegistry.itemProps(name, props)` (and `withItemId` for constructors that
  build their own properties, e.g. `ItemModArmor`); blocks through
  `AMBlockRegistry.blockProps` / `withBlockId` (the ThreadLocal context the
  block constructors read). Do not call `.get()` on a `DeferredHolder` inside a
  registered object's constructor.
- `DeferredHolder.get()` throws `Trying to access unbound value` before registry
  binding. `ClientProxy.init()` runs during mod construction, so renderer/menu/
  particle registration must pass holders (or suppliers deferring `.get()`), never
  bound values — see the `registerRenderer`/`spriteParticle` helpers in
  `ClientProxy`. Handlers that need bound objects belong in lifecycle events.
  NeoForge 26.4.0.4-beta removed `DeferredClientRegister`; vanilla client
  registries are populated with plain `DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, …)`
  etc., which registers during the RegisterEvent phase while the client
  registries are temporarily unfrozen. (`ModifyClientRegistriesEvent` is only
  for newly created registries and fires while the vanilla ones are frozen.)
- Abstract event classes reject listeners: `RenderLevelStageEvent` →
  `AfterSky`/`AfterOpaqueBlocks`/... subclasses; `ClientTickEvent.Pre`/`Post`
  likewise. Register on the concrete subclass.
- Bidirectional payloads need both handlers:
  `playBidirectional(type, codec, serverHandler, clientHandler)`. The
  single-handler overload registers no client handler and fails client load
  validation. Side-agnostic message handlers (they operate on
  `context.player()`) can be passed for both directions.
- Custom entity-data serializers must be registered in
  `NeoForgeRegistries.ENTITY_DATA_SERIALIZERS` (`AMEntityDataSerializers` holds
  `OPTIONAL_UUID`/`COMPOUND_TAG`); do not hand out `EntityDataAccessor`s backed by
  unregistered serializers.
- Tag-backed ingredients must not resolve tags in static fields (registries are
  not ready during class init). Resolve lazily at first use; `AMIngredientUtil.of`
  falls back to `HolderSet.emptyNamed` for empty ingredients instead of throwing.
- Biome spawns: `MobSpawnSettingsBuilder.getSpawner(category)` returns `null`
  for absent categories. Use `addSpawn(type, category, weight, count)` (88 sites
  in `AMWorldRegistry`).
- Citadel (`com.github.alexthe666.citadel`, runtime >= 2.7.1) is a required
  library mod whose source is the sibling checkout, not this repo. Animation and
  model bases come from Citadel: `IAnimatedEntity`, `Animation.create(ticks)`,
  `AnimationHandler.INSTANCE.updateAnimations(this)`, `AdvancedEntityModel`,
  `AdvancedModelBox`. Citadel's entity tag (`CitadelEntityData`) is a syncable
  data attachment in 26.4, behind the unchanged `ICitadelDataEntity` API.
- This repo does have mixins now: `src/main/resources/alexsmobs.mixins.json`
  (`AbstractArrowAccessor`, `MixinAbstractVillager`, `MixinBlock`,
  `MixinBrewingStandBlockEntity`, plus client-only `MixinFluidStateModelSet`, declared
  from the mods.toml template). Prefer the access transformer
  (`src/main/resources/META-INF/accesstransformer.cfg`, SRG `f_*`/`m_*` names)
  when a mixin is avoidable. Citadel's mixins ship inside the Citadel jar.

## Wiring

- `AlexsMobs.java` is the entrypoint. It registers every `DeferredRegister` on the
  mod bus, the config (`ConfigHolder.COMMON_SPEC`, `AMConfig.bake` on config
  load), payload handlers (`registerPayloads` on `RegisterPayloadHandlersEvent`),
  and events.
- Client code is split through `unsafeRunForDist` (`ClientProxy` vs
  `CommonProxy`). Keep client-only imports out of common classes.
  `ClientProxy.init()` registers `DeferredRegister`s against the vanilla client
  registry keys (entity/block-entity
  renderers, menu screens, particle providers, special/item model renderers) and
  client listeners; `ClientProxy.clientInit()` puts `ClientEvents` on the game
  bus. There is no `EntityRenderersEvent.RegisterRenderers` usage;
  `AMModelLayers` only handles armor/player layer definitions.
- `AMEntityRegistry` is an `@EventBusSubscriber` holding entity types, attributes
  (`initializeAttributes` → `event.put`), and spawn placements
  (`registerSpawnPlacements`). Other registries are the `AM*Registry` classes in
  their feature packages.
- Mob spawning is not configured per-mob in JSON. A mob needs a `Pair` in
  `config/BiomeConfig`, a `SpawnBiomeData` in `config/DefaultBiomes`, weight/rolls
  fields in `AMConfig` (default field, `bake()` assignment, and `CommonConfig`
  spec), plus a branch in `world/AMWorldRegistry.addBiomeSpawns` (or
  `modifyStructure` for structure spawns). Structure spawns are activated by the
  datapack file `data/alexsmobs/neoforge/structure_modifier/am_mob_spawns.json`
  (`alexsmobs:am_structure_spawns`). Sparse-spawn gating belongs in the entity's
  `checkSpawnRules`, which returns
  `AMEntityRegistry.rollSpawn(AMConfig.<mob>SpawnRolls, ...)`. Generated
  biome-spawn configs in `config/alexsmobs/*.json` are auto-migrated on
  config load (`BiomeConfig.migrateBiomeConfigFile`: legacy 1.20 `forge:`
  tags rewritten to 26.4 `c:` values before Citadel reads them; delete the
  JSONs to regenerate defaults). `world/AMNaturalPackSeeder` additionally
  seeds packs into newly generated chunks on `ChunkEvent.Load(isNewChunk)`,
  gated by `naturalPackSeedingEnabled`/`naturalPackSeedBudget`.
- Loot modifiers are folder-scanned by 26.4's `LootModifierManager` from
  `data/alexsmobs/loot_modifiers/*.json` — no index file. Condition objects use
  the `"type"` discriminator (e.g. `neoforge:loot_table_id`).

## Multi-agent orchestration

- Orchestrator responsibilities: read the complete OpenSpec change; analyze
  task dependencies and shared-file conflicts; build the execution plan/waves;
  classify each task (sequential, parallel implementation, parallel research,
  parallel review, parallel testing); dispatch subagents with clearly scoped
  responsibilities; track progress and results; verify acceptance criteria;
  run integration checks at milestones; update `tasks.md` only after successful
  verification; report failures and request intervention when necessary.
- Classification: sequential is the default. Dependencies must be verified
  complete before dependents start. Parallel implementation only when
  `files:` ownership is isolated and there are no dependency conflicts.
  Hub files (registries, lang files, build files) and `tasks.md`
  (orchestrator-only) run sequentially. Unknown/uncertain ownership =>
  sequential.
- Plan first: `python scripts/orchestration_audit.py <change-name>` computes
  waves and fails on cycles/unknown dependencies/same-wave shared files.
  Unannotated legacy changes plan as the existing sequential order; the
  orchestrator may serialize further, never parallelize beyond the audit.
- Patch-return lifecycle: subagents return patches/reports only — no shared-tree
  edits, merge, integration, or `tasks.md` touches. Before a wave, snapshot
  `git status --porcelain` (the tree may carry large pre-existing unrelated
  changes — never revert or attribute them). Apply patches one by one; reject
  hunks outside declared `files:`; re-run integration checks; tick only after
  verification passes, confirming with `openspec instructions apply`.
- Testing boundary: Gradle/server runs are orchestrator-only and serialized
  (Citadel-first build order, daemon off, shared `run/`). Only read-only python
  audits may truly run in parallel.
- Parallel research/review: independent topics/concerns may run in parallel;
  the orchestrator consolidates and reconciles findings before any architectural
  decision or milestone declaration.
- Failure handling: subagent failure/timeout/out-of-scope patch, verification
  failure, or audit-detected cycle => task stays unchecked, dependents blocked,
  report with options; retry sequentially or escalate. Never silently
  skip/narrow/tick.
- Durable home: this policy lives beside this section in
  `openspec/config.yaml` (`operations.apply.guidance` + `rules.tasks`).
  `.agents/skills/**` are CLI-managed — do not edit them for this policy.

## Adding a mob

`AMEntityRegistry` (type + spawn placement + attributes) → entity class and AI
(`entity/ai`) → model (`client/model`) + renderer (`client/render`) → renderer
registration via `ClientProxy.registerRenderer(holder, ...)` in
`registerClientRenderers` → spawn egg in `AMItemRegistry` (through `itemProps`)
→ sounds in `AMSoundRegistry`, `assets/alexsmobs/sounds.json`, and `.ogg` files →
spawn config (above) → loot table at
`data/alexsmobs/loot_table/entities/<id>.json` (26.4 singular layout) →
`assets/alexsmobs/lang/en_us.json` (entity/item names, sound subtitles,
advancements) → advancement JSON if applicable. For items with custom models also
add `assets/alexsmobs/items/<id>.json` (26.4 item-model definition next to
`models/item/<id>.json`). The creative tab auto-collects every item in
`AMItemRegistry`.

## Assets and data (26.4 layout)

- Runtime content is under `src/main/resources/assets/alexsmobs` and
  `src/main/resources/data/alexsmobs`. Datapack dirs are singular in 26.4:
  `loot_table/`, `recipe/`, `advancement/`, `tags/`, `worldgen/feature/`, plus
  `neoforge/` (structure modifiers) and `loot_modifiers/`. Recipes use string
  ingredients (`"mod:item"`, `"#mod:tag"`); advancement entity conditions are
  `minecraft:entity_properties` loot conditions with `minecraft:`-prefixed
  predicate keys (`minecraft:entity_type`, `minecraft:flags`, ...).
- `data/c`, `data/minecraft`, and `data/domesticationinnovation` hold common-tag,
  vanilla-override, and integration data.
- Runtime translations are `assets/alexsmobs/lang/*.json`. Root `zh_cn.json` and
  `zh_tw.json` are partial out-of-src translation copies with fewer keys; do not
  edit them for runtime text.

## Known port debts

Documented in `openspec/changes/archive/2026-12-10-port-to-neoforge-26-4/port-status.md`; the ones
that affect day-to-day work:

- Visual approximations: armor glint, Farseer/Tiger alpha, rainbow nameplate
  layer on vanilla states, Underminer mining-crack overlay, baby-scale handling.
- Removed Citadel features: patreon/Tetris rendering, post-effects, and server
  day-time tick-rate scaling (26.4 clock redesign). Tabula book rendering is
  also removed with no Alex's Mobs-visible loss: all 91 animal-dictionary pages
  carry empty `tabula_renders` (also true in 1.20.1) and illustrate via the
  working `entity_renders`.
- Leafcutter ant hive return can crash the server: `AMValueIO.writeBlockPos`
  casts an `IntArrayTag` to `CompoundTag` when `EntityLeafcutterAnt` saves
  NBT inside `TileEntityLeafcutterAnthill.tryEnterHive` (observed
  2026-12-11 in a forceloaded desert anthill; see
  `openspec/changes/archive/2026-12-11-fix-natural-spawn-density/verification-results.md`).
- Citadel pathfinding workers log `Pathfinding Exception` NPE warnings
  while mod packs tick; a config-unload exception is logged at every
  dedicated-server stop (`AMConfig.bake` reading config values during
  `ConfigTracker.unloadConfigs`). Both pre-existing.
