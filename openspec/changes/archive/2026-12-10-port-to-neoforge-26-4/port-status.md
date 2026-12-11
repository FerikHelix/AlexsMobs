# 26.4 Port Status

Snapshot taken 2026-12-09 while applying this change. This file records the
verified state so the port can resume without re-discovery.

## Pinned versions

| Component | Version / location |
|---|---|
| JDK | Temurin 25.0.5.1+2 at `C:\Users\Ferik\.jdks\jdk-25.0.5.1+2` |
| Gradle wrapper | 9.9.3 (both Alex's Mobs and Citadel) |
| ModDevGradle | 2.0.150 |
| NeoForge | 26.4.0.0-beta (only 26.4 build published) |
| Minecraft | 26.4 |
| Alex's Mobs base | `upstream/1.21` = `d5ec3a16` |
| Citadel base | `1.21` = `badebf6505f56650fd770887329d82b1a88f3f79` (2.7.1) |
| Citadel checkout | `D:\Development\outside_work\game\minecraft\Citadel` |
| Parchment | **unavailable for 26.4**; parchment blocks removed from both builds |

Build command used for every compile check:

```powershell
$env:JAVA_HOME='C:\Users\Ferik\.jdks\jdk-25.0.5.1+2'
..\Citadel\gradlew.bat -p ..\Citadel compileJava --no-daemon --console=plain
```

## Completed

- `neoforge-1.21.1` (fallback) and `neoforge-26.4` branches created from
  `upstream/1.21`; `1.20` untouched.
- Gradle 9.9.3 wrapper regenerated for Alex's Mobs; `gradlew --version` reports
  JVM 25.
- Citadel build migrated to MC 26.4 / NeoForge 26.4.0.0-beta / Java 25 /
  ModDevGradle 2.0.150. `gradlew help` succeeds.
- Citadel **server, item, animation and common code now compile with zero
  errors**. Ported in this pass:
  - `ResourceLocation` → `Identifier` (190 refs).
  - `Mth.clamp` → `Math.clamp`; `Level.isClientSide` field → `isClientSide()`;
    `level.random` → `getRandom()`.
  - `BlockPos` copy/double constructors → `BlockPos.containing(...)`; `ChunkPos`
    record accessors and `ChunkPos.pack`; `LevelHeightAccessor#getMinY/getMaxY`.
  - `WeightedRandomList` → `WeightedList`; dropped `Tuple` in favour of
    `com.mojang.datafixers.util.Pair`.
  - `BlockEntityType.Builder` → public constructor; `EventBusSubscriber#bus`
    removed; `FMLEnvironment#getDist()`.
  - NBT getters now return `Optional`; block-entity save/load moved to
    `ValueInput`/`ValueOutput`.
  - `SavedData` is codec/`SavedDataType` based; `DimensionDataStorage` →
    `SavedDataStorage`.
  - `Block#onRemove` → `affectNeighborsAfterRemoval(BlockState, ServerLevel,
    BlockPos, boolean)`; analog signal and clone-item signatures updated.
  - `Tier` removed → `CustomToolMaterial` is now a data holder with
    `toToolMaterial()`.
  - `SurfaceRules` → `MaterialRule`/`MaterialRules`/`MaterialCondition`;
    `NoiseGeneratorSettings#materialRule` is wrapped by the mixin.
  - `ChunkGenerator#getMobsAt` now takes `Level` and returns `WeightedList`;
    biome spawn settings come from the `NATURAL_MOB_SPAWNS` environment
    attribute.
  - `BiomeModifier#modify` takes `RegistryAccess`; spawn probability is the
    `CREATURE_WORLD_GEN_SPAWN_PROBABILITY` environment attribute.
  - `LogicalSidedProvider` → `ServerLifecycleHooks.getCurrentServer()`;
    `PacketDistributor#sendToServer` → `ClientPacketDistributor`.
  - `CompoundTag` synched-data serializer → `ByteBufCodecs.COMPOUND_TAG`.
  - `PoseStack#mulPose(Quaternionf)` → `rotate(Quaternionfc)`.

## Current Citadel compile state

`compileJava` still fails with **1,340 errors**: 1,198 in `client`, 80 in
`client` mixins, 62 in client-root classes (`ClientProxy`,
`CitadelItemRenderProperties`, `CitadelItemstackRenderer`, `ClientEvents`).

Largest remaining files (from `citadel-compile9.log`):

| Errors | File |
|---|---|
| 238 | `client/render/pathfinding/WorldRenderMacros.java` |
| 110 | `client/render/pathfinding/UiRenderMacros.java` |
| 98 | `client/gui/GuiBasicBook.java` |
| 86 | `client/model/container/TabulaModelBlock.java` |
| 66 | `client/CitadelItemstackRenderer.java` |
| 44 | `client/game/Tetris.java` |
| 40 | `client/model/container/BakedTabulaModel.java` |
| 40 | `client/shader/PostEffectRegistry.java` |
| 36 | `client/shader/CitadelShaderRenderTypes.java` |
| 34 | `client/texture/ColorMappedTexture.java` |
| 34 | `client/gui/GuiCitadelCapesConfig.java` |
| 34 | `client/gui/LinkButton.java` |
| 30 | `client/texture/VideoFrameTexture.java` |
| 30 | `client/gui/BookBlit.java` |

## Verified 26.4 API facts for the client rewrite

- `GuiGraphics` → `net.minecraft.client.gui.GuiGraphicsExtractor`.
  - `render*` → `extract*`; screens implement
    `extractRenderState(GuiGraphicsExtractor)`.
  - `drawString` → `text`, `drawCenteredString` → `centeredText`,
    `renderItem` → `item`, `renderTooltip` → `setTooltipForNextFrame`,
    `hLine/vLine` → `horizontalLine/verticalLine`, `renderOutline` → `outline`.
  - `pose()` is a `Matrix3x2fStack`, not `PoseStack`; blits take `GuiPipeline`.
  - Mouse and partial tick come from `graphics.mouseX()`, `mouseY()`,
    `partialTicks()`.
- Entity rendering is extract/submit:
  - `EntityRenderer#render` → `submit(S state, PoseStack, SubmitNodeCollector,
    CameraRenderState)`.
  - override `createRenderState()` and `extractRenderState(T, S, float)`.
  - `MultiBufferSource` is gone; custom geometry goes through
    `SubmitNodeCollector#submitCustomGeometry(PoseStack, RenderType,
    CustomGeometryRenderer)`.
- `RenderType` moved to `net.minecraft.client.renderer.rendertype.RenderType`;
  constants live in `RenderTypes` (`LINES`, `LINES_DEPTH_BIAS`,
  `DEBUG_FILLED_BOX`, ...). Width/glint line variants no longer exist.
- `BakedModel` is gone; models are `UnbakedModel`/`BlockStateModel`; item special
  rendering is `SpecialModelRenderer` + `BuiltInClientRegistries`.
- `AbstractTexture` is gone; use `TextureProvider`/`TextureHandle`.
  `ShaderInstance` is gone; use `RenderPipeline`/`ShaderManager`.
- Entity renderers, block-entity renderers, menu screens, particles and item
  model types now register through `BuiltInClientRegistries` (see the 26.4
  primer).
- `Level#isClientSide` is a method; `EntityRenderDispatcher` camera state is a
  `CameraRenderState`.
- `ItemTransform(s)` → `net.minecraft.client.resources.model.cuboid.*`;
  `BlockElement` → `CuboidModelElement`; `BlockElementFace` renamed/moved.
- `FastColor` → `net.minecraft.util.ARGB`; `PlayerSkin` →
  `net.minecraft.world.entity.player.PlayerSkin`.
- `@EventBusSubscriber` has only `value` (Dist[]) and `modid`; mod-bus events
  use the event bus passed to the `@Mod` constructor.
- `EntityDataSerializers` has no `COMPOUND_TAG`; use
  `EntityDataSerializer.forValueType(ByteBufCodecs.COMPOUND_TAG)`.

Reference sources are extracted at:

- Minecraft 26.4: `C:\Users\Ferik\AppData\Local\Temp\opencode\mc264-src`
- NeoForge 26.4: `C:\Users\Ferik\AppData\Local\Temp\opencode\nf264-src`
- 26.4 primer: `https://docs.neoforged.net/primer/docs/26.4/` (26.1–26.3 primers
  document the rendering rewrite).

## Next steps (in order)

1. Citadel client: port `WorldRenderMacros`/`UiRenderMacros` or replace the
   pathfinding debug path with `SubmitNodeCollector#submitCustomGeometry`.
2. Citadel GUI: port `GuiBasicBook`, buttons, `BookBlit`, config screens to
   `GuiGraphicsExtractor` + `GuiPipeline`.
3. Citadel models: port `TabulaModelBlock`/`BakedTabulaModel`/handler to the
   `UnbakedModel`/`BlockStateModel` system; port item renderer to
   `SpecialModelRenderer`.
4. Citadel shaders/textures: `PostEffectRegistry`, `CitadelShaderRenderTypes`,
   `VideoFrameTexture`, `ColorMappedTexture`, `CitadelTextureManager` to
   `RenderPipeline`/`TextureProvider`.
5. Citadel entity/TESR renderers and client mixins to render states.
6. Then section 3 of `tasks.md`: Alex's Mobs build/Citadel wiring, compile
   spike, and the 752-file subsystem port (100 files use
   `MultiBufferSource`/`RenderType`, 148 reference `EntityRenderer`, 165
   renderers, 135 models).
7. Data parity (section 8), audit (section 9), runtime verification (section 10),
   docs (section 11), final build/commit (section 12).

## Accepted platform differences so far

- Parchment mappings are unavailable for 26.4.
- `RenderType` width/glint debug line variants no longer exist; debug rendering
  must use the available `RenderTypes` pipelines.
- Tool materials are no longer `Tier` instances; they are data components.
- `CitadelItemRenderProperties#initializeClient` no longer exists; item client
  extensions must be registered through the client registry event.

## Update: Citadel client port complete

Citadel now compiles with **zero errors** (`compileJava`) and `build` produces
`../Citadel/build/libs/citadel-26.4-2.7.1.jar`.

Client work done in this pass:

- Pathfinding debug rendering moved to the 26.4 `Gizmos` API.
- Book GUI (`GuiBasicBook`, `BookBlit`, page/link/entity-link buttons) ported to
  `GuiGraphicsExtractor` + `GuiPipeline`; recipes resolve through
  `RecipeDisplay` displays (singleplayer only).
- Lectern block entity renderer ported to `createRenderState` /
  `extractRenderState` / `submit` + `submitCustomGeometry`.
- Entity outline color and star brightness events moved to
  `EntityRenderer#extractRenderState` and `SkyRenderer#extractRenderState`.
- Hand-pose event posted from `HumanoidModel#setupAnim`.
- Base models updated for the 26.4 `Model<S>`/`EntityRenderState` API; custom
  Citadel models render through `renderToBufferCustom`.

Accepted Citadel differences (not used by Alex's Mobs):

- Removed patreon followers/capes, April-Fools Tetris, splash-text hook,
  post-effect shaders, video/colour-mapped textures, custom item special
  renderer, and Tabula JSON block-model loading. The `itabula` model data
  records remain, but book pages no longer render Tabula models.
- Removed the `ItemCustomRender` items (now plain items) and the
  `custom_render_display` data component.

## Update: Alex's Mobs build wired, compile spike complete

- `gradle.properties`: Minecraft 26.4, NeoForge 26.4.0.0-beta, ranges updated,
  Parchment and JEI removed (no 26.4 builds).
- `build.gradle`: ModDevGradle 2.0.150, Java 25, Citadel dependency points at
  `../Citadel/build/libs/citadel-26.4-2.7.1.jar`.
- `neoforge.mods.toml`: Citadel declared as a required dependency
  (`[2.7.1,)`).
- Mechanical renames applied across Alex's Mobs: `ResourceLocation` →
  `Identifier`, `MobSpawnType` → `EntitySpawnReason`,
  `ItemInteractionResult` → `InteractionResult`, `Mth.clamp` → `Math.clamp`,
  `isClientSide` field → method, NBT Optional getters, `ValueInput`/`ValueOutput`
  casts still pending, UUID helpers, package moves, `renderType` paths,
  `PoseStack#rotate`, and more.

Current `compileJava` state: **11,340 errors**. Top categories:

| Count | Category |
|---|---|
| 6,078 | cannot find symbol (mostly moved classes and model/render generics) |
| 796 | override mismatches (old entity/model/renderer signatures) |
| 240 | type inference (NBT/text/display helpers) |
| 232 | `EntityRenderers.register` (client registry) |
| 204 | wrong type argument count (models/render states) |
| 184 | `MobSpawnSettings.SpawnerData` constructor |
| 184 / 176 | `CompoundTag` → `ValueOutput` / `ValueInput` |
| 110 | `void` used as boolean |
| 102 | `EntityType#create(ServerLevel)` |
| 86 | `RenderStateShard` |
| 80 | `isInvulnerableTo` signature |
| 70 | `Ingredient.of(TagKey<Item>)` |
| 62 / 62 | `spawnAtLocation(Item/ItemStack)` |
| 60 | `EntityType#create(Level)` |
| 58 | wrong type argument count (2) |
| 52 | `RenderType` package |
| 48 | `ArmorItem` |
| 38 | `Level` → `ServerLevel` |
| 38 | `knockback` signature |
| 38 | `doHurtTarget` signature |
| 38 | `ItemParticleOption` constructor |
| 36 | `ParticleProvider` interface |
| 34 | remaining `mulPose(Quaternionf)` |

### Next AM steps

1. Port model hierarchy: make each `*Model` use a render-state type and drop
   overrides of removed `setupAnim(Entity, ...)`/`renderToBuffer` methods
   (mechanical but touches ~135 files).
2. Port entity renderers to `createRenderState`/`extractRenderState`/`submit`
   (~165 files) and register them through `BuiltInClientRegistries`.
3. Replace `SoundType` with `BlockSoundSet` in block properties.
4. Port block/item APIs: `ArmorItem`, `DirectionProperty` (done), `FluidType`,
   `spawnAtLocation(ServerLevel, ...)`, `knockback`, `doHurtTarget`,
   `isInvulnerableTo`, `InteractionResultHolder`.
5. Port `EntityType` spawn helpers and `MobSpawnSettings.SpawnerData`.
6. Port NBT save/load to `ValueInput`/`ValueOutput` and fix Optional getters.
7. Then data parity, audit, runtime verification, docs and final build.

Reference mappings and the unchanged environment pins are in the sections above.

## Update: second Alex's Mobs pass

Applied after the first checkpoint commit:

- Spawn eggs: `DeferredSpawnEggItem` → `SpawnEggItem` with
  `Item.Properties#spawns(EntityType)`.
- Fluids: `canDrownInFluidType(FluidType)` → `canBreatheUnderFluid(Fluid)`;
  removed NeoForge `FluidType` imports.
- Items: `InteractionResultHolder` → `InteractionResult` across item classes.
- UUID NBT helpers now use `CompoundTag#getIntArray`/`putIntArray` +
  `UUIDUtil`.
- Additional package moves (`GameRules`, fish/villager/arrow entities,
  `CriteriaTriggers`, `TryFindLiquidGoal`) and `isInWaterOrBubble` →
  `isInWater`.

Compiler errors: **11,006** (down from 11,340). The remaining set is still
dominated by the entity/model/renderer render-state rewrite and block
`SoundType`/`ArmorItem`/fluid API changes listed above.

## Update: third Alex's Mobs pass

- Blocks now use BlockSoundSets resource keys instead of SoundType; block hit sounds come from BlockState#getSounds.- spawnAtLocation, isInvulnerableTo and doHurtTarget now pass ServerLevel; Entity#moveTo calls became snapTo.- Compiler errors: **10,638** (down from 11,006). The render-state rewrite remains the dominant block.


## Update: fourth Alex's Mobs pass

- hasImpulse -> 
eedsSync; displayClientMessage -> sendSystemMessage; EntityType#create calls gained EntitySpawnReason.MOB_SUMMONED; item particles use ItemStackTemplate.fromNonEmptyStack.- Compiler errors: **10,398**. The remaining bulk is still the renderer/model render-state rewrite.


## Update: fifth Alex's Mobs pass

- Entity damage overrides moved to hurtServer(ServerLevel, DamageSource, float).- Structure/biome spawns use SpawnerData(type, IntProvider) plus the builder weight and UniformInt.- Single-argument ChunkPos construction uses ChunkPos.containing.- Compiler errors: **10,014**.


## Update: sixth Alex's Mobs pass

- Entity and block-entity save/load overrides now use ValueOutput/ValueInput.- Entity renderer registration goes through BuiltInClientRegistries.ENTITY_RENDERER with a helper in ClientProxy.- Compiler errors: **9,592** (from 10,014). Remaining method-reference errors are downstream of the renderer generic rewrite.


## Update: seventh Alex's Mobs pass

- Removed the deleted FlyingAnimal interface, fixed Bucketable's package, updated knockback calls for the new damage-source signature, and added spawn reasons to more EntityType#create calls.- Compiler errors: **9,392** (from 9,592).


## Update: eighth Alex's Mobs pass

- Added AMIngredientUtil to resolve tag-backed ingredients through BuiltInRegistries.ITEM.getTags(), replacing the removed Ingredient.of(TagKey).- Compiler errors: **9,324** (from 9,392).


## Update: ninth Alex's Mobs pass

- Armor materials are plain ArmorMaterial records consumed by Item.Properties#humanoidArmor; ArmorItem.Type became ArmorType; armor items now extend Item.- Compiler errors: **9,184** (from 9,324).


## Update: tenth Alex's Mobs pass

- Particle classes moved to SingleQuadParticle/SingleQuadParticle.Layer with a no-sprite AMSingleQuadParticle bridge and RandomSource provider arguments.- Potions carry their registration name; entity save/saveAsPassenger/saveWithoutId overrides use ValueOutput.- Compiler errors: **8,634** (from 9,184).


## Update: eleventh Alex's Mobs pass

- Remaining mulPose calls became otate; InteractionResult.sidedSuccess became SUCCESS; fluid-height checks use getFluidHeight(Fluids...).- Compiler errors: **8,558** (from 8,634).


## Update: twelfth Alex's Mobs pass

- Custom advancement criteria use the 26.4 SimpleCriterionTrigger + LootItemCondition player predicate; nested compounds use getCompoundOrEmpty; models use EntityRenderState generics.- Compiler errors: **8,432** (from 8,558).


## Update: thirteenth Alex's Mobs pass

- Rewrote AMRenderTypes as thin RenderTypes delegates; custom glints/statics/textures now use stock emissive/energy/crumbling/end-portal types.- Added the 26.4 submit bridge: AMRenderState, AMBufferSource, AMSubmitBufferSource, AMRecordingVertexConsumer, AMMobRenderer, AMLivingEntityRenderer, AMEntityRenderer, AMRenderLayer, AMBlockEntityRenderer.- Migrated 93 mob renderers, 67 layers, 4 living renderers, 20 projectile renderers and 8 block entity renderers onto the bridge; models now extend AdvancedEntityModel<AMRenderState> with state-based setupAnim.- Held-item layers resolve ItemStackRenderState and submit through the collector; Citadel gained a legacy young flag.- Compiler errors: **5,016** (from 8,432).


## Update: fourteenth Alex's Mobs pass

- Removed the JEI integration (no 26.4 JEI build) and rewrote ClientEvents against the 26.4 render/name-tag/hand/fog events, dropping the legacy Tesselator static overlay, shader flip, lava-vision fluid swap, Rocky chestplate rolling for remote players and the wandering-trader model swap.- ClientProxy now registers entity renderers, block entity renderers, menu screens and particle providers through NeoForge DeferredClientRegister; colour handlers and item properties are pending the data-driven tint/model port.- Compiler errors: **4,610** (from 5,016).


## Update: fifteenth Alex's Mobs pass

- Migrated 26.4 package moves for entity, item, renderer and event classes (35 imports resolved automatically, plus manual repair).- Compiler errors: **4,086** (from 4,610).


## Update: sixteenth Alex's Mobs pass

- Ported the item API changes: ArmorType package, FoodProperties + Consumable effects, usingConvertsTo on item properties, data-driven tool items, colour collections (Items.CARPET.pick(...)) and banner patterns.- Converted the three custom-render particles to atlas sprite particles; added sprite definitions for skulk_boom, static_spark and ear_freddy.- Compiler errors: **3,758** (from 4,086).


## Update: seventeenth Alex's Mobs pass

- Migrated target-selection goals (Predicate to TargetingConditions.Selector), nearest-player lookups, hurt to hurtServer, equipment/drop/leash helpers, spawn reasons, entity create, and compound-tag optional getters.- Compiler errors: **3,452** (from 3,758).


## Update: eighteenth Alex's Mobs pass

- Bridged compound-tag bucket/swallowed-entity data through `TagValueInput`/`TagValueOutput` (AMValueIO).- Rewrote block `updateShape` overrides for the scheduled-tick signature, chunk-pos accessors, swing/awardKillScore, widget visibility and target goals.- Compiler errors: **3,250** (from 3,728).


## Update: nineteenth Alex's Mobs pass

- Entity save/load overrides now round-trip a plain `CompoundTag` through `AMValueIO` so the 1.20.1 bodies keep working.- Compiler errors: **3,072** (from 3,250).


## Update: twentieth Alex's Mobs pass

- Rebuilt the optional-UUID entity serializer, flattened tag ingredients into holder sets, and moved home/restriction, game-rule and item-parsing call sites to 26.4 APIs.- Compiler errors: **2,790** (from 3,072).


## Update: twenty-first Alex's Mobs pass

- Item remainder, UUID tags, difficulty lookups, render shapes, camera rotation and block-entity builders moved to 26.4 APIs.- Villager trade events removed (26.4 trades are datapack-driven) - tracked as debt.- Compiler errors: **2,512** (from 2,790).


## Update: twenty-second Alex's Mobs pass

- Collision, day-time, owner, loot and path-navigation helpers moved to 26.4; dropped villager trade handlers.- Compiler errors: **2,462** (from 2,512).


## Remaining compile clusters (after twenty-second pass, 2,462 errors)

- Block `codec()` overrides and `simpleCodec`/`propertiesCodec` helpers: `Block` no longer has block codecs; delete CODEC fields and `codec()` overrides in custom blocks (also `AMBlockRegistry` inner classes).
- `Entity.is(TagKey<EntityType<?>>)`: use `getType().builtInRegistryHolder().is(tag)` for the remaining entity receivers.
- Item item-side rendering: `getItemRenderer()`, `ItemRenderer`, `BakedModel`, `AMItemstackRenderer`/BEWLR, plus `GhostlyPickaxeBakedModel` (already accepted debt) need the 26.4 `ItemModel`/`ItemStackRenderState` path.
- `ArmorItem`/`ShovelItem`: finish data-driven equipment/tool items (`DataComponents.EQUIPPABLE`, tool components).
- `GuiGraphics`: 26.4 GUI is render-state driven (`GuiGraphicsExtractor`); the transmutation table screen, `ButtonTransmute` and HUD overlays need a dedicated pass.
- `IItemHandler`/`ItemHandlerHelper`: port crow/capsid insert logic to `ResourceHandler<ItemResource>` + `ResourceHandlerUtil.insertStacking`.
- `AMRenderState` import gaps in about a dozen models (add `import ...client.render.AMRenderState;`).
- `CompoundTag.getUUID`: remaining call sites must go through `AMValueIO.getUuid`.
- `RULE_DOMOBLOOT`/`GameRules` constants renamed; `ItemStack.save/saveOptional(RegistryAccess)` replaced by codecs; `Entity.interact`, `Player`->`ServerPlayer`, `Feature<...>` type parameters, `ModelFarseer#setupAnim` and `ModelAnaconda` generics still need fixes.
- Villager trades are datapack-driven in 26.4 - needs trade JSON.

## Update: twenty-third Alex's Mobs pass

- Removed block `codec()`/`CODEC` fields (26.4 has no block codecs), replaced game rule constants, entity type tag checks and UUID tag reads.- Compiler errors: **2,342** (from 2,462).


## Update: twenty-fourth Alex's Mobs pass

- Mob effect hooks now take a `ServerLevel` (`applyEffectTick`, `onMobRemoved`, `onMobHurt`).- Compiler errors: **2,256** (from 2,342).


## Update: twenty-fifth pass

- Mob effect constants renamed (NAUSEA/SPEED/SLOWNESS/STRENGTH/HASTE/MINING_FATIGUE/JUMP_BOOST/RESISTANCE); shield checks collapse to `LivingEntity#isBlocking`.- Compiler errors: **2,202** (from 2,220).


## Update: twenty-sixth pass

- ServerEvents imports for the moved animal packages plus `Triple`/`AddReloadListenerEvent`.- Compiler errors: **2,190** (from 2,202).


## Update: twenty-seventh pass

- Remaining `hurt` calls routed through `hurtServer` and grief/destroy hooks given a `ServerLevel`.- Compiler errors: **2,164** (from 2,190).


## Update: twenty-eighth pass

- Block break/place/hit sounds now come from `BlockSoundCollection` entries via `AMSoundUtil`.- Compiler errors: **2,136** (from 2,164).


## Update: twenty-ninth pass

- Entity identity checks (`entity.is(other)`) replaced with reference comparisons inside the entity package only - block classes use `state.is(this)` and must not be rewritten.- Compiler errors: **2,120** (from 2,136).

## Update: thirtieth pass (worldgen cluster)

- `Feature` is now a non-generic interface in 26.4: `FeatureLeafcutterAnthill` implements `Feature` with a `MapCodec.unit` codec and `place(WorldGenLevel, ChunkGenerator, RandomSource, BlockPos)`; `AMFeatureRegistry` registers the codec under `Registries.FEATURE_TYPE`.
- The configured-feature JSON moved from `worldgen/configured_feature/` to `worldgen/feature/` and dropped the `config` object (26.4 `Registries.FEATURE` entries are the feature instances themselves).
- Biome/structure modifier `modify` overrides gained the `RegistryAccess` parameter.
- `AMWorldData` is now a codec-based `SavedDataType` (`SavedDataStorage.computeIfAbsent(TYPE)`); `ResourceKey#location()` became `identifier()`, and the missing `EntityTypes` import in `BeachedCachalotWhaleSpawner` was restored.
- Compiler errors: **2,071** (from 2,120). The `world` package itself is error-free.

## Update: thirty-first pass (client item pipeline)

- `AMItemstackRenderer` is now a `SpecialModelRenderer<Args>` plus a custom `AMItemModel` item model (`alexsmobs:am_itemstack_model`, registered under `ClientRegistries.ITEM_MODEL_TYPE`) that forwards the display context/level/seed; both types are registered through `DeferredClientRegister` in `ClientProxy`.
- Sub-items render through `ItemModelResolver` + `ItemStackRenderState#submit`; the tab-icon entity renders through `EntityRenderDispatcher#extractEntity/#submit` (no more `MultiBufferSource`/`ItemRenderer`).
- Removed the BEWLR plumbing: `AMItemRenderProperties`, `getISTERProperties()`, and the ten `initializeClient` overrides. Custom armor models register through `RegisterClientExtensionsEvent` in `ClientProxy.init`.
- `GhostlyPickaxeBakedModel` deleted (accepted debt: the pickaxe renders as a plain handheld item).
- Generated `assets/alexsmobs/items/*.json` definitions for all 301 `models/item` entries; the twelve custom-rendered items use `am_itemstack_model`, the rest use `minecraft:model`.
- `AMRenderLayer#renderItemStack` helper replaces `ItemRenderer#renderStatic` in the kangaroo armor and mimicube held-item layers.

## Update: thirty-second pass (armor and tool items)

- `ArmorItem` checks became `AMItemUtil.isArmorForSlot` (data-driven `EQUIPPABLE` component); legacy armor texture paths derive from the equippable asset id.
- `ShovelItem` instanceof checks became `ItemTags.SHOVELS` checks; the tendon whip joined the swords tag.
- `ItemTarantulaHawkElytra` gained the `GLIDER` component and uses `LivingEntity.canGlideUsing`.
- `AMArmorMaterial` repair tags are per-material `alexsmobs:repairs_<name>_armor` tag keys (tag JSON is a data-parity follow-up).
- Compiler errors: **1,892** (from 2,071).

## Update: thirty-third pass (GUI render states)

- `GUITransmutationTable` now uses the 5-arg container-screen constructor and overrides `extractBackground`/`extractRenderState`/`extractLabels` with `GuiGraphicsExtractor` + `GuiPipeline.TEXTURED` blits.
- `ButtonTransmute` implements `extractContents(GuiGraphicsExtractor)` and `onPress(InputWithModifiers)`; widget visibility uses `setVisible`.
- `GUIAnimalDictionary` wraps Citadel's `GuiBasicBook#extractRenderState` (the book flags are set around extraction).
- `ClientEvents`: swing state/help via `LivingEntity#getCurrentSwing`/`getSwingAnimation`, name-tag event uses `net.minecraft.util.TriState`.
- `ClientProxy`: screens open via `Minecraft.gui.setScreen`, camera via `GameRenderer.mainCamera().position()`, dead render-buffer handler removed.
- Compiler errors: **1,843** (from 1,892).

## Update: thirty-fourth pass (transfer API)

- Crow/capsid item inserts ported from `IItemHandler`/`ItemHandlerHelper` to `ResourceHandler<ItemResource>` (`Capabilities.Item.BLOCK`) with `ResourceHandlerUtil.insertStacking` inside transactions via `AMItemUtil.insertIntoHandler` (simulate = rolled-back transaction).
- Login book gifts use `Inventory.placeItemBackInInventory(stack, Prediction.SERVER_ONLY)`.
- Compiler errors: **1,806** (from 1,843).

## Update: thirty-fifth pass (override signatures, entities and items)

- `isInvulnerableTo(DamageSource)` overrides (31 files) moved to `isInvulnerableTo(ServerLevel, DamageSource)`; multipart parents approximate the client-side check with the invulnerable flag.
- Part-entity `interact(Player, Hand)` overrides gained the `Vec3` location parameter and forward it.
- `awardKillScore` dropped the score parameter; stale `@Override` on custom `isFlying()` methods removed.
- Item API: `releaseUsing` now returns boolean, `inventoryTick` takes `(ServerLevel, EquipmentSlot)`, `appendHoverText` takes `TooltipDisplay` + `Consumer`, `hurtEnemy` is void, `damageItem` consumer is `Consumer<ItemStack>`, removed `isValidRepairItem`/`isEnchantable`/`getDescriptionId`/`canPerformAction` shield overrides, cooldowns take the stack, swing uses `SwingAnimation.DEFAULT`, respawn via `ServerPlayer.RespawnConfig`, fish bucket casts to `EntityType<? extends Mob>`.
- `ItemStack.save/saveOptional` call sites use the new `AMValueIO.saveItem` codec helper.
- Compiler errors: **1,618** (from 1,806).

## Update: thirty-sixth pass (renderer bridge, goals and entity APIs)

- Conditional loot tables converted to `dropFromLootTable(ServerLevel, DamageSource, boolean)` overrides (9 entities); `setOwnerUUID` became `setOwnerReference(EntityReference.of(...))` and `CompoundTag.putUUID` uses `UUIDUtil.uuidToIntArray`.
- Renderer bridge: deleted copied vanilla 1.20 `LivingEntityRenderer.render` bodies; specials moved to `getModelTint`/`getRenderType(AMRenderState, ...)`/`extractRenderState` plus extra passes in the legacy `render(entity, ...)` hook. `AMRenderState` extends `HumanoidRenderState`, `AMRenderLayer` stashes the live `renderState`, the layer loop runs inside the model pose transform, and `EyesLayer` subclasses now override `submit`.
- Legacy adapters in `AMMobRenderer`/`AMLivingEntityRenderer`: 26.4 `scale(state, poseStack)` and `getRenderType(state, ...)` delegate to the old entity-based hooks.
- `ServerEvents` `Triple` replaced by a `TeleportRequest(Player, ServerLevel, BlockPos)` record; NeoForge `FluidType` entity hooks deleted (own `FollowBoatGoal` instead); `RegisterBrewingRecipesEvent` listener and villager-trade registration deleted (datapack-driven in 26.4).
- Stateles custom recipes are singletons with `MapCodec.unit`/`StreamCodec.unit` serializers; loot modifiers restructured onto the NeoForge `LootModifier` base (`codecStart`).
- NeutralMob anger bridged through `get/setPersistentAngerEndTime(long)` and `EntityReference<LivingEntity>` targets; `AMNearestAttackableTargetGoal` takes `Predicate<? super T>` and adapts it to the 26.4 `Selector`.
- `Entity.isAlliedTo` is final in 26.4: all overrides renamed to `considersEntityAsAlly` (~22 files). `LivingEntity.canBeAffected` is final/tag-based: poison/wither `canBeAffected` overrides deleted in favour of `immune_to_poison`/`immune_to_wither` entity-type tags. Final `LivingEntity.getScale()` overrides deleted (baby-scale behaviour is debt).
- `hurtServer` stubs added to 13 direct-`Entity` classes; block `playerDestroy(ServerLevel, ServerPlayer, ...)` and `TypedEntityData` stack data on the egg/anthill blocks; navigators dropped `DebugPackets`; `CapsidRecipeManager` is now a `SimplePreparableReloadListener` scanning `capsid_recipes` with Gson; dispenser behaviour implements the 26.4 `DispenseBehavior`.
- Compiler errors: **280** (from 1,618; script-counted, javac duplicates each error).

## Update: thirty-seventh pass (final cluster-6 sites, datapack JSON, green build)

- Fixed the remaining `am-c18` sites (108 script-counted): `AdvancedAdvancedEntityModel` typo sweep, `PushReaction.DESTROY` -> `POPPED`, `BlockRainbowGlass` predicate signatures, `getUpdateTag(HolderGetter.Provider)`, stale `@Override` removals (`getLeashOffset` on parts, `isFlying`, projectile `getTextureLocation`), `CentipedeBody.is()` deletion, particle `getLightCoords` made public, `renderToBufferCustom` -> `renderToBuffer`, crafting remainders via `Item#getCraftingRemainder()` templates, `EntitySpawnReason.SPAWN_ITEM_USE`, `VoidWormMetadataSection` field order, `walkAnimation.position()` for the removed `walkDist`, `ArrowRenderer#createRenderState`, local-player vehicle checks, `isWithinHome`, `getEntitiesOfClass` for jostle goals, `PathNavigation#moveTo`, chunk `addTicketWithRadius`, boat planks derived from the boat entity-type id, fluid-tag checks via `builtInRegistryHolder()`, and `Math.clamp` (26.4 removed `Mth.clamp`).
- Datapack JSON: the four NeoForge loot modifiers now use the singular `"condition"` field (`ancient_dart` split into two files, one per loot table); the 18 brewing recipes re-expressed as `minecraft:brewing` JSON under `data/alexsmobs/recipe/brewing/`.
- Compiler errors: **0**. `gradlew build` succeeds and produces `build/libs/alexsmobs-1.22.9.jar`.
- Remaining runtime debts (no server/client smoke test yet): villager/wandering-trader offers and dispenser/composter behaviours need datapack/data-component data; Underminer mining-crack overlay, armor glint on kangaroo/mimicube/toucan layers, Farseer/Tiger alpha approximations, rainbow layer on vanilla render states, baby-scale from deleted `getScale()` overrides, Mungus biome transformation no-op, and `LavaVisionFluidRenderer` is still unregistered.

## Update: natural spawn density repair (2026-12-11, fix-natural-spawn-density)

- Dead 1.20 `forge:is_*` biome tags in `DefaultBiomes` silently zeroed spawn pools in 26.4 (plains/desert/swamp/snowy plains/mushroom): mapped to `c:is_*` (with `c:is_tree/coniferous`, `c:is_dense_vegetation/overworld`, MEADOWS→`minecraft:meadow`, and the SKREECHER negated-entry special cases), guarded by new `scripts/biome_spawn_audit.py` wired into `check` as `biomeSpawnAudit`.
- Generated `config/alexsmobs/*.json` biome configs are auto-migrated on config load (`BiomeConfig.migrateBiomeConfigFile`, before Citadel reads them); delete them to regenerate from defaults.
- Newly generated chunks are pre-populated with packs from their effective biome spawn settings (`world/AMNaturalPackSeeder` on `ChunkEvent.Load(isNewChunk)`, all categories, config toggle/budget `naturalPackSeedingEnabled`/`naturalPackSeedBudget`). Fresh-world A/B on a fixed seed measured 78 vs 17 counted Alex's Mobs animals (seeding on/off) across plains/savanna/desert/forest/swamp samples; details in `openspec/changes/archive/2026-12-11-fix-natural-spawn-density/verification-results.md`.
- Newly observed pre-existing debts (recorded in `AGENTS.md` Known port debts): leafcutter ant hive-return save crash (`AMValueIO.writeBlockPos` ClassCast), Citadel pathfinding NPE warnings while packs tick, and the config-unload exception on dedicated-server stop.

