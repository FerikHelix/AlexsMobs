# Tasks

## 1. Citadel foundation (sibling checkout `../Citadel`, branch `neoforge-26.4`)

- [x] 1.1 Restore `CustomRenderDisplay` component record (ItemStackTemplate + shake/bob/spin/zoom/scale, 1.21 codec shape) and register `citadel:custom_render_display` on Citadel's existing `DATA_COMPONENTS` register; verify with Citadel `compileJava` (JDK 25) succeeding
- [x] 1.2 Restore `citadel:fancy_item`, its item-model type registration, and a `SpecialModelRenderer` porting the 1.21 transform logic (spin/bob/shake/scale/zoom, fallback to plain stack) with `assets/citadel/items/fancy_item.json`; verify Citadel `compileJava` succeeds and `runClient` reaches the main menu with no missing-model errors for `fancy_item`
- [x] 1.3 Bump the Citadel version in both version spots (`build.gradle`, `gradle.properties`); verify Citadel `gradlew build` produces the new jar at `../Citadel/build/libs/`

## 2. Villager and wandering-trader offers (Alex's Mobs)

- [x] 2.1 Add the 13 datapack trade entries (Fisherman L2 ambergris; 9 common + 3 rare wandering-trader offers) with exact 1.20 terms and the three `data/minecraft/tags/villager_trade/` additions; verify dedicated server reaches Done with zero datapack parse errors mentioning `villager_trade`
- [x] 2.2 Add the offer-generation config-gate mixin (`wanderingTraderOffers` master gate; cockroach/blobfish/crocodile spawn-weight gates) filtering `alexsmobs:` trade keys at generation time in the generation methods pinned from 26.4 `Villager`/`WanderingTrader` sources; verify on the dedicated server by summoning a level-2 Fisherman and a wandering trader and inspecting generated offers (NBT/data inspection) under default config and under `wanderingTraderOffers=false` / `cockroachSpawnWeight=0`

## 3. Dispenser and composter behaviours (Alex's Mobs)

- [x] 3.1 Spike and land the custom `alexsmobs:shoot_entity` dispense behaviour type (adapt `AMProjectileDispenseBehavior` with `codec()`/`execute()`; datapack entries for ancient dart, cockroach ootheca, emu egg, enderiophage rocket) — if type registration is rejected by a frozen registry, fall back to `ProjectileItem` on the four item classes with vanilla `shoot_projectile` entries; verify AM `compileJava` succeeds and the server reaches Done with zero `dispense_behavior` parse errors
- [x] 3.2 Set item properties: `.dispensed(FILLED_BUCKET)` on the 15 fish-bucket items, `.dispensed(DEFAULT_PROJECTILE)` on shark tooth arrow, `.dispensed(...)` custom keys on the four items from 3.1, `.compostable(...)` on banana/banana peel/acacia blossom plus the new gongylidia context-int-provider datapack file; delete the `initDispenser()` stub and its `enqueueWork` call; verify build succeeds and, on the dedicated server with placed dispenser/composter blocks driven over RCON, projectiles fire, a fish bucket empties and returns a bucket, and compostable items add layers

## 4. Mungus biome transformation (Alex's Mobs)

- [x] 4.1 Implement `setChunkBiomes` via the AT-widened `LevelChunkSection.biomes` field with chunk-unsaved marking, and send `MessageMungusBiomeChange` on the revert path as well as transform; verify on a dev server that a type-2 transformation changes the saved chunk's biomes (chunk data after save/restart still reports the transformed biome) and that reverting restores generator biomes, with clients observing both

## 5. Lava vision fluid rendering (Alex's Mobs)

- [x] 5.1 Register lava fluid models with an effect-gated `CustomFluidRenderer` on `RegisterFluidModelsEvent`, replacing the unregistered `LavaVisionFluidRenderer` class; verify client loads cleanly and, in an interactive client session, lava is translucent at the configured opacity only while the player has lava vision and fully opaque without it

## 6. Spawn egg appearance (Alex's Mobs)

- [x] 6.1 Script-extract the 89 base/spot colour pairs from the 1.20 `ForgeSpawnEggItem` registrations (cross-check count against current registrations), copy the vanilla 1.21.1 `spawn_egg`/`spawn_egg_overlay` textures into AM assets, add the owned `template_spawn_egg` model, point all 89 egg models at it, and add constant tints to all 89 egg item definitions; verify script counts match (89/89/89), the client log shows no missing-texture warnings for spawn eggs, and creative-inventory search in an interactive session shows coloured eggs spawning the correct mobs

## 7. Advancement icons (Alex's Mobs)

- [x] 7.1 Restore `display.icon` verbatim from `neoforge-1.21.1` (`citadel:fancy_item` + `citadel:custom_render_display`) in the eight advancement files, keeping 26.4 criteria and parents; verify server loads with zero advancement parse errors and the eight icons render their custom displays in the advancements screen in an interactive client session

## 8. Integration, versions, and docs

- [x] 8.1 Bump the Alex's Mobs version in both spots (`build.gradle`, `gradle.properties`); verify a clean Citadel-then-AM `gradlew build` produces both jars
- [x] 8.2 Run `python scripts/parity_audit.py` and update its documented exceptions/recorded results for the new additive data paths; verify the audit exits 0, the attribute audit in `check` passes, and `runGameTestServer` passes
- [x] 8.3 Re-run server smoke (Done, zero parse errors, representative summons tick) and client menu load with the final jars; record results in this change directory
- [x] 8.4 Update `README.md` Known limitations and `AGENTS.md` Known port debts to remove the fixed items (keeping the deferred visual approximations and accepted Citadel removals, with the Tabula no-loss rationale); verify the docs match the recorded verification results

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Deferred follow-ups (separate changes): the remaining visual approximations (armor glint, Farseer/Tiger alpha, rainbow layer on vanilla states, Underminer crack overlay, baby scale, ghostly pickaxe) and any Citadel restoration beyond `custom_render_display`.
