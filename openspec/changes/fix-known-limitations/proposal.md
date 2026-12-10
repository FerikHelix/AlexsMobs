# Proposal

## Why

The archived 26.4 port shipped as first stable with documented runtime debts
(`README.md` Known limitations, archived `port-status.md`): villager and
wandering-trader offers were deleted with the removed trade events, dispenser
and composter behaviours are an empty stub, Mungus biome transformation
(type 2) is a no-op server-side, the lava-vision fluid renderer is never
registered, and some spawn eggs show the missing-texture checkerboard because
26.4 removed `item/template_spawn_egg`. One Citadel removal also causes
Alex's Mobs-visible loss: eight advancement icons lost their
`custom_render_display`. This change closes those gaps at 1.20 parity.

## What Changes

- Restore villager Fisherman level-2 ambergris trade and the nine generic +
  three rare wandering-trader offers as 26.4 datapack trade data with 1.20
  prices, max uses, and XP, honouring the existing `wanderingTraderOffers`
  and mob spawn-weight config gates at offer-generation time.
- Restore dispenser behaviours for the five thrown/projectile items and the
  fifteen fish buckets, and composter rates for banana, banana peel, acacia
  blossom, and gongylidia, using 26.4 data components / datapack registers.
- Restore Mungus chunk-biome transformation (server-side, persistent,
  revertible) for transformation type 2.
- Register the lava-vision fluid renderer so lava is transparent at the
  configured opacity only while the local player has the lava-vision effect.
- Fix all spawn-egg rendering: every `alexsmobs:spawn_egg_*` item renders
  coloured (no checkerboard) with its 1.20 base/spot colours and still spawns
  the correct mob.
- Citadel (sibling checkout): restore the `citadel:custom_render_display`
  item display so the eight advancement icons render as in 1.21.1.
- Update `README.md` / `AGENTS.md` known-limitations wording and the parity
  audit's documented exceptions for the new data paths; bump both mods'
  versions per repo convention.

Non-goals: the remaining visual approximations (armor glint, Farseer/Tiger
alpha, rainbow layer on vanilla states, Underminer crack overlay, baby
scale, ghostly pickaxe) stay deferred; Citadel features Alex's Mobs does not
use (patreon capes/renderers, Tetris, post-effects, splash hook, video and
colour-mapped textures, server day-time tick scaling, Tabula book rendering)
stay accepted removals. Tabula specifically has no Alex's Mobs-visible loss:
all 91 animal-dictionary pages carry empty `tabula_renders` (also true in
1.20.1) and illustrate via working `entity_renders`.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `content-parity`: adds explicit requirements for trade offers and their
  config gating, dispenser/composter behaviours, Mungus biome persistence,
  lava-vision fluid rendering, and spawn-egg appearance — all behaviours the
  existing gameplay/configuration parity requirements already promise but
  which shipped as debts.
- `citadel-integration`: adds a requirement that the
  `custom_render_display` item display is available again, extending the
  existing port-coverage requirement.

## Impact

- Alex's Mobs code: `item/AMItemRegistry` (item properties for dispenser /
  composter components; `initDispenser` stub removed), a new villager-offer
  filtering mixin, `entity/EntityMungus` biome writing (access transformer),
  client fluid-renderer registration, spawn-egg assets
  (`assets/alexsmobs/items/spawn_egg_*.json`,
  `assets/alexsmobs/models/item/spawn_egg_*.json`, one template model).
- Alex's Mobs data: new datapack files under `data/alexsmobs/` (villager
  trades/trade sets, dispense behaviours, one context-int provider) and
  possibly tag entries under `data/minecraft/` if trade-set inclusion is
  tag-additive.
- Citadel sibling repo (`../Citadel`, branch `neoforge-26.4`): restored
  `custom_render_display` data component, `citadel:fancy_item`, and special
  item renderer with its registration; Citadel version bump. Build order
  unchanged (Citadel first).
- Verification surface gains datapack parse checks for the new registries;
  the parity audit must pass with only documented exceptions updated.
