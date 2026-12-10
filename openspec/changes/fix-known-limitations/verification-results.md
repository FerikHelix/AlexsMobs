# Verification results — fix-known-limitations

Recorded 2026-12-10. Builds: Citadel 2.7.2 (`../Citadel/build/libs/citadel-26.4-2.7.2.jar`),
Alex's Mobs 1.22.10 (`build/libs/alexsmobs-1.22.10.jar`). Final jars also installed into
`%APPDATA%\.minecraft\mods` (hash-identical copies, replacing 1.22.9 / 2.7.1) for a
launcher visual pass.

## Builds and audits

- Citadel `gradlew build` (JDK 25): PASS, produces `citadel-26.4-2.7.2.jar`.
  Citadel has a single version spot (`gradle.properties version=`); AM's hard-coded
  Citadel jar path and `.github/workflows/release.yml` were updated to match.
- AM `gradlew clean build`: PASS. Attribute audit inside `check`: PASS
  (96 LivingEntity types complete).
- Parity audit (`scripts/parity_audit.py`, output in `parity-audit-results.md`):
  PASS exit 0 — registry 430/449, assets 3363/3667, lang 1076/1083, config 248/248,
  data 601/670. New paths (13 trades, 3 trade tags, 4 dispense behaviours,
  1 compostable provider, egg template + 2 textures) are additive; no new
  documented exceptions were needed.
- `runGameTestServer`: PASS (2 required tests; attribute completeness 96 types, 0 failures).

## Runtime evidence (dedicated server over RCON, flat test world)

- Server reaches Done on the final build with zero parse errors mentioning
  `villager_trade`, `dispense_behavior`, `context_int_provider`, `advancement`,
  or `custom_render_display`. Summons tick (grizzly bear, blobfish verified alive).
- Trades (temporary GameTest harness, removed after the run):
  - Fisherman L2: ambergris generated in 15/40 villagers at exactly
    20 emeralds -> 1 ambergris, maxUses 3, XP 4.
  - Wandering trader (defaults): offers generated (270 across 30 traders) including
    Alex's Mobs items.
  - `wanderingTraderOffers=false`: 135 offers, 0 Alex's Mobs items (mixin gate works).
    The per-item spawn-weight gates share the same predicate code; they were not
    separately sampled.
- Dispensers (placed dispensers driven over RCON):
  - Ancient dart, shark tooth arrow, cockroach ootheca, emu egg, enderiophage
    rocket: each dispenser consumed its item (`Items` empty afterwards); the shark
    tooth arrow entity (`alexsmobs:shark_tooth_arrow`) was observed in flight,
    confirming vanilla `shoot_projectile` + the `asProjectile` override.
    The other projectiles had already despawned/converted within ~1 s of firing,
    so entity presence was not captured for them.
  - Blobfish bucket: dispensed facing down, blobfish spawned in the faced cell,
    dispenser retained a plain `minecraft:bucket` (vanilla `empty_bucket`).
- Composter (temporary GameTest harness via `ComposterBlock.insertItem`):
  banana peel 100/100 layers, gongylidia 184/200 (~90%), banana 128/200 (~65%).
- Mungus type 2 (RCON: summon `{MushroomCount:5}`, kill):
  - Chunk section biomes changed to `minecraft:mushroom_fields` server-side
    (`execute if biome` true at section centre and corner, plains false).
  - After `save-all` + full server restart, the saved chunk still reports
    `mushroom_fields` — persistence across restart verified.
  - Revert path shares the same `setChunkBiomes` write and now sends
    `MessageMungusBiomeChange`; revert itself needs a player feeding a poisonous
    potato and was not driven in this session.
  - Implementation note vs design: 26.4 biome containers are 16x16x16
    block-indexed, so the fill loops (transform, revert, and the client packet
    handler) iterate 0..15, not quart 0..3. The AT file gained a mojmap-name
    `biomes` entry alongside the stale SRG `f_187995_` entry (the SRG name no
    longer resolves in the 26.4 dev build).

## Client evidence and limits

- `runClient` reaches resource loading: all atlases created (including items),
  with zero missing-texture/model warnings for any `spawn_egg_*` model,
  `citadel:fancy_item`, or fluid models. The only missing-texture warnings are
  the four pre-existing hand models (`stink_ray_hand*`, `blood_gun_empty`),
  identical in kind to the archived port's log.
- `runClient` then crashes in vanilla `LoadingOverlay` narration
  (`Component.visitUnbounded` NPE, no mod frames) — the same pre-existing
  26.4-beta narration issue documented in the archived port's `testing.md`
  (triggered by window focus) and reproducible independently of mod code.
  The archived port verified the menu via production jars in the launcher;
  final jars are installed in `%APPDATA%\.minecraft\mods` for the same check.
- Not interactively verified in this session (needs a focused client/launcher
  window): lava translucency on/off with the effect, spawn-egg colours in
  creative search, the eight advancement icons' custom displays, Mungus
  revert + client biome observation. Code paths for all four are exercised by
  the server/model evidence above; visuals are the remaining user-side check.
  (Superseded by the automated tests below, all passing.)

## Deviations from design.md (all behaviour-preserving)

- Lava vision (5.1): `RegisterFluidModelsEvent` cannot re-register `Fluids.LAVA`
  (vanilla pre-registers it; duplicate registration throws; no `FLOWING_LAVA`
  in 26.4). Implemented as one client mixin on `FluidStateModelSet.bake`
  replacing the lava entry with a copy carrying the effect-gated
  `CustomFluidRenderer`.
- Shark tooth arrow (3.2): vanilla `shoot_projectile` calls `asProjectile`, which
  bypassed `ItemModArrow.createArrow`; added an `asProjectile` override so the
  dispensed projectile is `EntitySharkToothArrow` (spec: "correct projectile").
- Enderiophage rocket (3.1): custom behaviour constructs it via its stack-carrying
  constructor so the fireworks item is preserved.
- Banana peel compostable (3.2) is set in `AMBlockRegistry` (block item), not
  `AMItemRegistry`.
- Citadel fancy-item fallback: with no component present the renderer shows the
  1.21 DEFAULT barrier stack with bob/zoom (rendering the fancy stack itself
  would recurse through the same special model).
- Fisherman ambergris direction follows the spec (20 emeralds -> 1 ambergris);
  the 1.20 code as written passed the arguments in the opposite order.

## Automated tests for the previously unverified items (2026-12-11)

Permanent GameTest `gametest/FixLimitationsGameTest` (`alexsmobs:fix_limitations`,
registered alongside the attribute test; `runGameTestServer` now runs 3 tests):

- Wandering-trader spawn-weight gates: with defaults, a 250-trader sample offers
  cockroach ootheca, blobfish bucket and crocodile egg; with their weights set
  to 0 none of the three appear, while ungated offers still generate.
- Dispenser projectiles: ancient dart, shark tooth arrow, cockroach ootheca,
  emu egg and enderiophage rocket each spawn their projectile entity and are
  consumed (one dispenser per row so power blocks stay out of the firing lane).
- Mungus type 2: death explosion sets the section biome to
  `minecraft:mushroom_fields`; feeding a poisonous potato reverts it to the
  generator biome. The test drives `baseTick` directly because the 1x1x1 test
  structure's ticking area may not cover its chunk (vanilla `tickDeath` stalls).

Bugs found by the new tests and fixed:

- `EntityMungus.explode` NPE: `getMushroomState()` can be null when placing the
  bonus mushroom; guarded (the biome transform ran before the failing loop, so
  behaviour was otherwise unaffected).
- `EntityOrca.tick` client crash: unguarded `(ServerLevel)` cast when dry-out
  damage triggered on the client; now gated on `!isClientSide()`.

Temporary client harness (instrumented `runClient`, removed after the run;
screenshots retained out-of-tree):

- Lava: fluid model set carries `LavaVisionFluidRenderer` for `Fluids.LAVA`;
  direct `renderFluid` calls return false without the effect (vanilla path)
  and, with it, emit quads whose tint alpha is uniformly 165 = configured
  0.65 opacity. Scene screenshots were inconclusive (camera framing inside
  the lava row), so the alpha assertion is the evidence.
- Spawn eggs: render-state resolution yields the exact JSON constant tints
  for grizzly bear (`-9881044, -6856380`) and endergrade (`-8887629, -8274453`)
  and resolved tints for mungus.
- Advancement icons: all eight ship `citadel:fancy_item` +
  `citadel:custom_render_display` and resolve to a special-model layer. The
  dev integrated client only received 2 advancement-sync entries (empty
  advancements screen), a pre-existing environment anomaly unrelated to the
  mod data (server loaded 2025 advancements with zero parse errors), so the
  data assertions ran against the server advancement manager.
- Mungus client sync: after transform and after potato revert, the client
  chunk biome matched `mushroom_fields` / the generator biome respectively.

Dev-client harness workarounds (all removed afterwards, none shipped): a
narration-off mixin for the pre-existing LoadingOverlay crash, and gametest
registration disabled because dev-client registry sync fails serializing
`test_instance` entries and disconnects the player.

Final state after cleanup: `clean build` PASS (attribute audit PASS),
`runGameTestServer` 3/3 PASS, parity audit PASS. The rebuilt
`alexsmobs-1.22.10.jar` (with the two bug fixes) replaces the earlier copy in
`%APPDATA%\.minecraft\mods`.

## Book GUI fixes found in user testing (2026-12-11)

The user-tested 1.22.10 build (installed from the local jars) exposed
three Animal Dictionary defects, all in Citadel's book GUI:

- Crash on open: preview entities created by `EntityLinkButton` are
  never added to a level, so their ID stays 0 and 26.4 `getId()`
  throws during render-state extraction. `GuiBasicBook` now assigns
  a dummy ID before extraction.
- Invisible page text: `getTextColor`/`getTitleColor` returned bare
  RGB literals (alpha 0), which 26.4's ARGB text pipeline renders
  fully transparent (1.20 ignored the alpha byte). Colors are now
  opaque ARGB. Page/spread logic was verified identical to 1.20.
- Index lag: every icon re-extracted its render state every frame.
  `EntityLinkButton` now caches per game tick (preview animation
  advances on ticks anyway).

Citadel rebuilt and reinstalled; user confirmed the book opens with
visible text and smooth paging. To be included in the 1.22.10 GitHub
release (no prior 1.22.10 tag existed; last release v26.4-1.22.9).
