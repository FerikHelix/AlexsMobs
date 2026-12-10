# Design

## Context

See proposal.md for motivation. Verified 26.4 facts this design builds on
(vanilla sources in `mc264-src`):

- Villager/trader offers are datapack `villager_trade` entries sampled from
  tag-based `trade_set`s (`data/minecraft/trade_set/fisherman/level_2.json`
  is `{"amount":2,"trades":"#minecraft:fisherman/level_2"}`); entry codec is
  `VillagerTrade.CODEC` (`wants`, `gives`, `max_uses`, `xp`,
  `reputation_discount`, optional `merchant_predicate`).
- Dispenser behaviours are item data components: `Item.Properties.dispensed(ResourceKey<List<DispenseBehavior>>)`
  resolves a holder from the datapack `dispense_behavior` registry whose
  entries are behaviour lists dispatched by `DISPENSE_BEHAVIOR_TYPE`
  MapCodecs. Vanilla types include parameterised `shoot_projectile`
  (requires the item to be a `ProjectileItem`) and `empty_bucket`
  (any `DispensibleContainerItem`).
- Compostable chance is an item component
  `Item.Properties.compostable(providerKey)`; vanilla providers are
  `number_dispatcher` JSON (match composter level 0 → 1, else weighted
  list 65/35 for `compostable/medium`; plain `1` for `always_add_one`).
- `LevelChunkSection.biomes` is private, but AM's access transformer already
  widens that exact field (`accesstransformer.cfg` line: `f_187995_ # biomes`).
- Lava fluid rendering is customisable per fluid through NeoForge
  `FluidModel.Unbaked(..., CustomFluidRenderer)` registered on
  `RegisterFluidModelsEvent`; vanilla instantiates `FluidRenderer` per
  section compile and delegates to the custom renderer when present.
- 26.4 deleted `item/template_spawn_egg` and the generic egg textures;
  vanilla eggs are per-mob PNGs. The 1.21.1 template (parent
  `item/generated`, layer0/layer1 textures) and AM's 1.20 egg colours
  (`ForgeSpawnEggItem(type, base, spots)` constructor args) are recoverable.
- Citadel has a `DeferredRegister.DataComponents` (`Citadel.java:71`) and
  AM has a working `SpecialModelRenderer` pattern (`AMItemstackRenderer` +
  `am_itemstack_model` item-model type) to mirror for `fancy_item`.

## Goals / Non-Goals

**Goals:** Restore the proposal's behaviours at exact 1.20.1 terms
(trade prices/max-uses/XP, compost chances, egg colours), preserving
config-gate semantics at offer-generation time, in both repos, with the
existing build/verify gates (build, audits, GameTest, server smoke).

**Non-Goals:** Visual approximations; other Citadel removals (see proposal);
changing item classes beyond what behaviour registration requires; making
datapack trade/dispense entries overridable beyond vanilla tag/registry
semantics.

## Decisions

### D1: Trades as datapack entries + tag additions; gating by mixin filter

Add `data/alexsmobs/villager_trade/fisherman/2/ambergris.json` and
`wandering_trader/{common,rare}/*.json` entries (names chosen to mirror
vanilla layout), plus `data/minecraft/tags/villager_trade/{fisherman/level_2,wandering_trader/common,wandering_trader/uncommon}.json`
appending the AM entries (tags merge across packs, so no vanilla
`trade_set` override or conflict). Values come from the 1.20 handlers:
ambergris wants 20 emeralds → gives 1 ambergris, max_uses 3, xp 4;
wandering trades per the 1.20 list (emerald price, count given, max uses,
xp), all `reputation_discount: 0.05`.

Config gating cannot live in datapack JSON (`merchant_predicate` loot
conditions cannot read AMConfig), and NeoForge 26.4 has no offer-setup
event. Filter at offer generation with a mixin: locate the shared
offer-assembly path in `WanderingTrader`/`Villager`
(`addOffersFromTradeSet` and the villager equivalent) and drop sampled
trade holders whose registry key is in the `alexsmobs:` namespace when
the corresponding gate is off (`wanderingTraderOffers` master gate;
`cockroachSpawnWeight`/`blobfishSpawnWeight`/`crocodileSpawnWeight` > 0
per item). Gating reads config at generation time, matching 1.20 event
semantics (already-generated offers unchanged).

Alternatives considered: unconditional datapack offers (rejected by user
decision to preserve gating); `merchant_predicate` (cannot express config);
rewriting trade sets per config reload (datapack reload does not re-read
config, and generated offers would still need filtering).

Note: 1.20 wandering-trader code used *weighted list addition* to generic
and rare pools with every trade eligible each spawn subject to
`amount` sampling in 26.4 sets (common amount 5, uncommon amount 2) — the
26.4 set sampling is the platform-equivalent behaviour; exact pool-size
parity is not achievable and not required by the spec (prices/terms are).

### D2: Dispenser via item `dispensed(...)` components; one custom behaviour type

- Fish buckets (15, the 1.20 list): `MobBucketItem` is a
  `DispensibleContainerItem`, so `.dispensed(DispenseBehaviorIds.FILLED_BUCKET)`
  reuses vanilla `[empty_bucket, drop_item]` unchanged. Triops bucket is
  deliberately excluded (not in the 1.20 list) for parity.
- Shark tooth arrow: `ItemModArrow extends ArrowItem` (a `ProjectileItem`),
  so `.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)` reuses vanilla
  `shoot_projectile` with default offset/power/uncertainty.
- Ancient dart, cockroach ootheca, emu egg, enderiophage rocket: register
  one custom behaviour type `alexsmobs:shoot_entity` in
  `DISPENSE_BEHAVIOR_TYPE` (DeferredRegister on that registry key, mirroring
  AM's client-registry registrations). Its MapCodec carries `entity`
  (entity-type codec) and optional `dart` flag. `AMProjectileDispenseBehavior`
  is adapted to implement `codec()` and `execute()`: resolve dispense
  position/direction via `DispenserBlock.getDispensePosition`, create the
  projectile, shoot it with vanilla defaults (power 1.1, uncertainty 6.0),
  set `EntityTossedItem.setDart(true)` when flagged, shrink the stack and
  return `Success`. Datapack entries under
  `data/alexsmobs/dispense_behavior/{ancient_dart,cockroach_ootheca,emu_egg,enderiophage_rocket}.json`
  (a one-element list) are referenced from the item properties.
- Remove the empty `initDispenser()` stub and its `enqueueWork` call.

Alternatives considered: making the four item classes implement
`ProjectileItem` (works with vanilla `shoot_projectile`, but changes class
hierarchy of shared item classes such as `ItemAnimalEgg` for all its eggs;
kept as fallback if type registration proves impossible — see Risks);
hardcoding behaviours in `DispenserBlock.registerBehavior` (API gone).

### D3: Composter via provider keys; custom provider for gongylidia

`.compostable(...)` on the four items: banana and acacia blossom →
`minecraft:compostable/medium` (65%), banana peel →
`minecraft:compostable/always_add_one` (100%), gongylidia → new datapack
provider `alexsmobs:compostable/gongylidia` copying the vanilla
`number_dispatcher` structure with weights 90/10 (no vanilla 90% step).
This reproduces 1.20 chances exactly, including the level-0
always-adds-one vanilla case semantics.

Alternative considered: gongylidia at vanilla 85% (rejected: exact parity
is cheap here).

### D4: Mungus through the already-widened AT field

Implement `setChunkBiomes` by assigning the recreated
`PalettedContainer` to the section's `biomes` field (already `public` via
`accesstransformer.cfg`), preserving the existing single-Y-section-row
scope of `transformBiome` (transform and revert both go through it).
Mark the chunk unsaved through the chunk-access API so the mutation
persists. Send `MessageMungusBiomeChange` on the revert path too (currently
commented out) so clients observe reverts; the transform path already
sends it and the client handler applies the same way.

Alternatives considered: a new accessor mixin (AT already widened — repo
preference is AT when a mixin is avoidable); regenerating chunk biomes via
generator APIs (no runtime mutation API exists).

### D5: Lava vision via CustomFluidRenderer, effect-gated

On `RegisterFluidModelsEvent` (client mod bus in `ClientProxy`), register
lava (`Fluids.LAVA`, `Fluids.FLOWING_LAVA` as vanilla does) with a
`FluidModel.Unbaked` using vanilla lava still/flowing materials and a
`CustomFluidRenderer` that: returns `false` (vanilla rendering) unless the
client player has `LAVA_VISION`; otherwise wraps the `Output` to rewrite
tint alpha to `AMConfig.lavaOpacity` (existing logic from
`LavaVisionFluidRenderer.tesselate`) and delegates to the passed vanilla
`FluidRenderer`, returning `true`. The standalone
`LavaVisionFluidRenderer extends FluidRenderer` class is replaced by this
registration (its constructor requires a `FluidStateModelSet` that nothing
constructs in 26.4). Fog colour handling already exists gated on the
effect (`ClientEvents`).

Alternative considered: swapping the section compiler's renderer per tick
as 1.20 did (no such mutable field in 26.4; the per-fluid custom renderer
is the supported hook).

### D6: Spawn eggs via owned template + constant tints

Ship `assets/alexsmobs/textures/item/spawn_egg.png` and
`spawn_egg_overlay.png` (copied from the vanilla 1.21.1 client jar — the
textures 1.20 AM eggs rendered with), one template model
`assets/alexsmobs/models/item/template_spawn_egg.json` (parent
`item/generated`, layer0/layer1 → the copied textures, mirroring 1.21.1),
point all 89 `models/item/spawn_egg_*.json` at it, and add two constant
tints (`minecraft:constant`, signed ARGB) to each
`items/spawn_egg_*.json` model block: tint 0 = 1.20 base colour, tint 1 =
1.20 spot colour. Colours are extracted by script from the 1.20
`ForgeSpawnEggItem` registrations and cross-checked against the 89 current
registrations before writing.

Alternatives considered: 89 generated PNG textures in 26.4 vanilla style
(rejected: more assets, and compositing needs the same source textures;
tints reproduce the 1.20 rendering exactly).

### D7: Citadel custom_render_display via SpecialModelRenderer (mirror AM)

In Citadel (`../Citadel`):

- Restore `CustomRenderDisplay` as a component record holding an
  `ItemStackTemplate` (26.4 codec-friendly; 1.21.1 advancement JSON
  `item: {id}` parses unchanged) plus `shake/bob/spin/zoom/scale` flags,
  CODEC mirroring the 1.21 version.
- Register `citadel:custom_render_display` on the existing
  `DATA_COMPONENTS` DeferredRegister (persistent; network-synchronised via
  `ItemStackTemplate` stream codec if the builder requires it).
- Restore `citadel:fancy_item` (stacks to 1) and its item model:
  `assets/citadel/items/fancy_item.json` → custom model type
  `citadel:custom_render_display` (registered in
  `ClientRegistries.ITEM_MODEL_TYPE` like AM's `am_itemstack_model`),
  backed by a `SpecialModelRenderer` that reads the component from the
  stack and submits the inner stack's `ItemStackRenderState` with the
  1.21 transform logic ported from `CitadelItemstackRenderer`
  (spin by elapsed time when `spin`, sine bob when `bob`, random shake
  jitter when `shake`, `scale`/`zoom` sizing), falling back to rendering
  the stack itself when no component is present.
- Bump Citadel version (both version spots) so AM consumes the new jar;
  AM's mods.toml range `[2.7.1,)` already admits it.

In Alex's Mobs: restore the eight advancement icons from the
`neoforge-1.21.1` branch verbatim in `display.icon` only (`id:
citadel:fancy_item` + `citadel:custom_render_display` component), keeping
all 26.4 criteria/parent formats. Bump AM version (both spots).

Alternatives considered: implementing the display inside AM's existing
`AMItemstackRenderer` (wrong home — the component and `fancy_item` are
Citadel API other mods may use; also the user chose restoration via
Citadel); rendering advancement icons with static item models (does not
restore the behaviour).

### D8: Verification gates

Build Citadel first, then AM (`gradlew build`, which runs the attribute
audit via `check`), then: parity audit (new data paths — trade/dispense/
provider files and egg template/textures are additive; document as
exceptions or additive counts following the existing pattern in
`scripts/parity_audit.py` if the audit flags them), `runGameTestServer`,
dedicated-server smoke (Done, zero datapack parse errors in the new
registries), and targeted runtime checks: dispenser/composter behaviour
via placed blocks over RCON commands, trade offers via summoned
villager/wandering trader NBT inspection, Mungus persistence across
restart. Spawn-egg colours and advancement icons are client-visual:
verified in an interactive `runClient` session (or launcher install)
against the spec scenarios; `runClient` menu-load only proves no
missing-model fatals.

## Risks / Trade-offs

- [Custom `DISPENSE_BEHAVIOR_TYPE` registration rejected by a frozen
  registry] → Fallback: implement `ProjectileItem` on the four item
  classes and reuse vanilla `shoot_projectile` datapack entries. Decide by
  compile/runtime spike in the first implementation task; either path
  satisfies the spec.
- [Trade-offer mixin injection point drifts from this design] → Pin the
  exact method by reading 26.4 `Villager`/`WanderingTrader` sources during
  implementation; fallback injection at offer-list finalisation
  (`Merchant` offers list) filtering by tooltip-irrelevant holder keys is
  not possible post-hoc, so the generation-time methods are the target.
- [AT field `f_187995_` is not the section biomes field in 26.4 builds] →
  Compile error or wrong-field assignment is caught immediately by the
  build + Mungus persistence check; correct the SRG name from the mapped
  sources (`mc264-src` field order) if needed.
- [Spawn-egg tint layer mapping differs from 1.21] → Visual check in the
  client session; if layers swap, swap tint order (one-line data fix).
- [Two-repo change drift] → Citadel tasks land and build first; AM tasks
  that consume new Citadel symbols are ordered after. Commit messages per
  repo at the end (no attribution trailers, no history rewrite).
- [Datapack trade tags in the `minecraft:` namespace could collide with a
  future vanilla/NeoForge file of the same path] → Tag merging is additive
  by design; vanilla does not ship AM-path files.

## Migration Plan

No world-data migration: trade/dispense/compost behaviours attach via item
definition components and datapack registries, so existing items and
worlds gain the behaviours on load; already-generated trader offers are
unchanged (by design). Rollback is reverting the AM and Citadel commits;
the parity-audit exception updates revert with them.
