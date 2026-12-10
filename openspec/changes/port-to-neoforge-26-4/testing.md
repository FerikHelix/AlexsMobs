# Testing record — port-to-neoforge-26-4

All dates 2026-12-10. Environment: JDK 25.0.5.1 (`C:\Users\Ferik\.jdks\jdk-25.0.5.1+2`),
Gradle 9.9.3, ModDevGradle 2.0.150. Test harness scripts used during the session
lived outside the repo (`%LOCALAPPDATA%\Temp\opencode\`); the parity audit is
committed (`scripts/parity_audit.py`).

## Builds

- Citadel: `gradlew build` clean, produces `citadel-26.4-2.7.1.jar` (sibling checkout).
- Alex's Mobs: `compileJava` 0 errors; `clean build` produces
  `build/libs/alexsmobs-1.22.9.jar` (~26.5 MB). Deprecation warnings only.
- Both rebuilt clean against NeoForge 26.4.0.0-beta and 26.4.0.4-beta (see below).

## Parity audit (task 9.1/9.2)

`python scripts/parity_audit.py` vs the `1.20` ref, working-tree mode.
Final PASS (exit 0): registry IDs 430/448, assets 3363/3664, en_us keys
1076/1083, config keys 248/248, normalized data paths 601/649, 2 documented
exceptions. Full output recorded in `parity-audit-results.md`. Also verified
against the `neoforge-1.21.1` ref (runs; sole failure was the then-missing
structure-modifier JSON of task 8.1).

## Dedicated server smoke test (tasks 2.5, 10.1, 10.4)

Method: `gradlew runServer` with RCON enabled in the gitignored
`run/server.properties` (`enable-rcon=true`, `pause-when-empty-seconds=3600`),
driven by a Python RCON client (strict one-command-at-a-time, request-id
matching — early versions desynced on timeouts and pipelining).

Verified on both 26.4.0.0-beta and 26.4.0.4-beta:

- Server reaches `Done` with Citadel loaded; final log: 0 datapack parse
  errors (recipes, loot tables, advancements, loot modifiers, structure
  modifier, armor-repair tags all load), 0 FATALs.
- 8/8 representative summons succeed and tick: grizzly_bear, crow, orca,
  skelewag, mimicube, mungus, centipede_head, leafcutter_ant
  (`BEAR_FOUND` selector check in a force-loaded chunk).
- Skelewag bug found and fixed: `finalizeSpawn` added its drowned passenger to
  the world, so the caller's add failed with "duplicate UUIDs". After removing
  the inner add, 6/6 skelewag summons succeed.
- Banana loot modifier (10.4): with test-only `bananaChance=1` in the
  gitignored `run/config/alexsmobs.toml`, 400 jungle-leaves rolls produced
  `Dropped 1 [Banana]` responses and a `BANANA_FOUND` item-entity check;
  pig loot-table control roll also behaved (`Dropped 3 [Raw Porkchop]`).
- Structure-spawn modifier datapack (`am_mob_spawns.json`, task 8.1) loads and
  applies at server start with no parse errors.
- Rewritten `AMWorldData.getWaterHeight` exercised live (`[AlexsMobs] Found
  Pupfish chunk …` in log).
- Awkward log noise classified as non-fatal: `@OnlyIn` warnings (NeoForge
  strips `@OnlyIn` handling differently in 26.4) and DevUtil
  `has no attributes` lines (validation runs before
  `EntityAttributeCreationEvent`; attributes are registered via
  `@SubscribeEvent initializeAttributes`, and summoned mobs tick for minutes).

## Dev client smoke test (task 10.2)

`gradlew runClient` initially crashed at mod construction. Fixed iteratively,
each fix verified by re-running to the next failure:

1. Citadel + Alex's Mobs registered listeners on abstract
   `RenderLevelStageEvent` → switched to `AfterOpaqueBlocks` / `AfterSky`.
2. `ClientProxy.init()` called `DeferredHolder.get()` during mod construction
   (unbound) → renderer/particle registration converted to holder-based
   `DeferredClientRegister` calls (116 entity + 8 block-entity sites).
3. Citadel lectern renderer used manual `Registry.register` at
   `InitializeClientRegistriesEvent` (registries already frozen) → moved to
   `DeferredClientRegister`.
4. Bidirectional payloads had no client handler (load validation failure:
   hurt_multipart, interact_multipart, mosquito_dismount, sync_entity_pos,
   citadel:properties) → registered the same side-agnostic handler for both
   directions (`playBidirectional` 4-arg overload).

Result: client reaches main-menu indicators (Setting user, LWJGL backend,
Sound engine started), 0 FATAL lines. (Log indicators only — see next section
for why that was not sufficient.)

## Launcher install test — black-screen bug (production jar)

Installed both jars into the vanilla launcher's `.minecraft\mods`
(NeoForge 26.4.0.0-beta profile). User launched: window opened but stayed
pure black; closed after ~90 s.

Log analysis of `.minecraft\logs\latest.log` + `launcher_log.txt`:

- No crash, no FATAL, no hs_err file; launcher logged
  `Process ended with exit code 0` — a clean close, not a crash.
- Log stopped after atlas creation + sound init ("Loaded 0 entity
  animations"). A thread dump (jstack) of the still-running game at that
  point showed the render thread in the normal frame loop
  (`Minecraft.renderFrame → FramerateLimiter`), i.e. frames were being
  produced but presented black.

Visual verification method: `PrintWindow` capture of the game window with
pixel statistics (mean/std/non-black %). Validated with a Citadel-only
control launch: 92% non-black pixels, menu screenshot readable. This works
without stealing focus (an earlier focus-steal attempt triggered an unrelated
narration NPE crash in the title screen).

Bisect (production jars, PrintWindow pixel check after each):

1. No mods / Citadel only → menu renders.
2. Alex's Mobs + Citadel → black.
3. Alex's Mobs with `ClientEvents` registration disabled → still black.
4. Entity/block-entity renderer registration disabled → renders.
5. Registers populated but not activated on the bus → renders.
6. Entity renderers activated → black. Binary search over the 116 entries:
   first 1 renders, first 58 black, first 29 render, first 43 black,
   first 36 black, first 32 black, first 30 render, first 31 (through
   cockroach) black.
7. Cockroach entry removed (everything else on) → renders.
   Cockroach entry on, its render layer not added → renders.
   ⇒ Poison is in `LayerCockroachMaracas` construction: it baked the sombrero
   layer and created a maraca `ItemStack` in its constructor, but entity
   renderers are instantiated during dispatcher creation at startup, before
   baked layers/item components exist (log: “Failed to create model for
   alexsmobs:cockroach … Components not bound yet”). The caught failure
   corrupted renderer dispatch; every frame presented black.

Fix: lazy-init both the sombrero model and the maraca stack on first render
(commit `dcacd938`). Re-verified with the production jar: menu renders
(screenshot + pixel check), cockroach bake failures gone from the log.

Note: other renderers/layers also call `bakeLayer` in constructors
(kangaroo/mimicube layers, mosquito spit, sand shot, underminer,
`CustomArmorRenderProperties` static init) — with cockroach fixed, the full
registration renders and the server/client logs are clean, so those paths are
unaffected in practice; worth re-checking if similar symptoms reappear.

## NeoForge 26.4.0.4-beta port

User fresh-installed NeoForge 26.4.0.4-beta and launched: Citadel failed with
`NoClassDefFoundError: DeferredClientRegister$BlockEntityRenderers`
(removed upstream in 0.4).

Investigation via `javap` on the 0.4 universal jar:

- `ModifyClientRegistriesEvent` is posted from
  `ClientRegistryManager.postNewRegistryEvent` — for newly created registries;
  the vanilla client registries are already frozen then (registering into
  them throws “Registry is already frozen”).
- Vanilla client registries are populated in `postRegisterEvents`:
  unfreeze → `RegisterEvent` per registry → freeze. So plain
  `DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, …)` (etc.) is
  the supported replacement for `DeferredClientRegister`.

Port: bumped `neo_version`/`neoforge_version` to 26.4.0.4-beta in both repos;
Citadel lectern and all Alex's Mobs client registers (entity/block-entity
renderers, menu screen, particle providers, special/item model types) switched
to `DeferredRegister` on the vanilla client registry keys. One compile error
(menu-screen constructor inference) fixed with an explicit cast.

Re-verified on 0.4: both jars build clean; production-jar client reaches the
main menu (screenshot + pixel check, 0 FATAL, 0 cockroach failures); dedicated
server reaches Done with 8/8 summons. Commits: AM `231efac2`, Citadel `36e2861`.

Fixed 0.4 jars are installed in `%APPDATA%\.minecraft\mods` (hash-verified
copies of the build outputs); the launcher profile must select
`neoforge-26.4.0.4-beta` (mods require `[26.4.0.4-beta,)`).

## Not yet tested (task 10.3 remainder)

In-world visual pass needs an interactive client session (cannot be automated
headlessly): mob rendering and Citadel animations in-world, sounds, spawn
eggs in Creative, perspective/first-person item rendering. Server-side
summons, ticks, drops, and main-menu rendering are verified (above).

## Incidents during testing worth remembering

- Server auto-pause (`pause-when-empty-seconds=60`) silently froze ticking
  mid-test; raised to 3600 in the gitignored run config (restored to 60 after).
- RCON clients that pipeline commands or break on the first response packet
  desync; strict request-id matching with idle-drain works.
- `loot spawn` success text is `Dropped 1 [Banana]`, not `Dropped 1 items` —
  regex accordingly.
- Focusing the game window programmatically can trigger a vanilla narration
  NPE in the title screen (26.4.0.0-beta); prefer `PrintWindow` captures.
