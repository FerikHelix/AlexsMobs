# Design

## Context

Minecraft 26.4 released on December 8, 2026. NeoForge's matching line is `26.4.0.0-beta`, built with Java 25 and ModDevGradle 2.0.150; no stable 26.4 NeoForge build exists yet. Citadel has no 26.x release, but the upstream Alex's Mobs and Citadel `1.21` branches are working NeoForge 1.21.1 ports and were verified to build during recon. See `proposal.md` for motivation and scope.

## Goals / Non-Goals

**Goals:**

- Produce a buildable and runnable Minecraft 26.4 / NeoForge 26.4.0.0-beta artifact with full 1.20.1 content parity.
- Port Citadel to 26.4 first so Alex's Mobs has a real dependency to compile against.
- Keep the 1.20.1 and 1.21.1 branches available as reference and fallback.
- Pin the exact 26.4 beta build and document the move to a stable 26.4 build later.

**Non-Goals:**

- Targeting Minecraft 26.3 or any other intermediate release.
- Adding new gameplay, rebalancing content, or changing the mod's design.
- Publishing to a mod distribution platform.
- Replacing Citadel with an in-repo library.

## Decisions

### Base on the 1.21.1 NeoForge branches

Create the 26.4 work from the upstream `1.21` branches, not from the 1.20.1 Forge tree. Those branches already contain the 1.21 rendering, registry, data-component, and data-pack migrations, so the remaining work is the 1.21.1 → 26.4 delta rather than two migrations at once.

Alternative considered: porting directly from 1.20.1 to 26.4 (repeats a year of upstream work and multiplies conflicts).

### Port Citadel first, then Alex's Mobs

Citadel is smaller (178 Java files) and is a hard dependency of Alex's Mobs. Porting and building it first gives Alex's Mobs a stable compile target and isolates library API failures from mod failures.

Alternative considered: porting both in lockstep (faster on paper, but every Alex's Mobs compile error becomes ambiguous between mod and library changes).

### Pin NeoForge 26.4.0.0-beta and Java 25

Use the exact `26.4.0.0-beta` build, Gradle 9.x, ModDevGradle 2.0.150, and Java 25. Store the build number in `gradle.properties` so a CI or local build cannot silently float to a different beta. Re-run the full verification when a stable 26.4 build appears.

Alternative considered: waiting for a stable 26.4 NeoForge (unknown date; blocks all work) or using a 26.3 stable line (does not satisfy the latest-version requirement).

### Port in subsystem slices

Implement the 26.4 migration in this order: build/toolchain, Citadel API, registries and data components, items/blocks/menus, entities and AI, client rendering/models/particles, networking/events/worldgen/config, then resources. Compile after each slice so failures stay attributable.

Alternative considered: a single big-bang compile pass (the failure set is too large to triage reliably).

### Rewrite the client layer for the 26.x render-state architecture

The 1.21.1 → 26.4 gap is not a pure API delta. Minecraft replaced immediate-mode client rendering with extract/submit render states:

- `EntityRenderer#render(...)` became `submit(state, PoseStack, SubmitNodeCollector, CameraRenderState)`, paired with `createRenderState`/`extractRenderState`.
- `GuiGraphics` became `GuiGraphicsExtractor`; `render*` methods became `extract*`, and drawing is submitted to `GuiRenderState` through `GuiPipeline`s.
- `MultiBufferSource`, `RenderType`, `RenderStateShard`, `BakedModel`, `ItemTransform(s)`, `Tesselator`, and `BlockEntityWithoutLevelRenderer` were removed or relocated.
- `ResourceLocation` became `Identifier`; several registration APIs (client registries, `BlockEntityType` constructors, `EventBusSubscriber`) changed.

Therefore the client work is a rewrite, not a rename: Citadel's entity/renderer/model/book/shader code and Alex's Mobs' 165 renderer and 135 model classes must be re-expressed against render states and `SubmitNodeCollector`/`GuiGraphicsExtractor`. Server/common code (`Identifier`, Optional getters, `Math.clamp`, `isClientSide()`, registries, networking) is still a mechanical port and is done first to keep the client rewrite isolated.

Reference material: the decompiled 26.4 sources produced by ModDevGradle, the NeoForge 26.1–26.4 migration primers, and vanilla 26.4 renderers/GUIs.

### Restore the upstream 1.21.1 known gaps

Carry forward the structure-spawn modifier JSON, the global loot-modifier index, the vanilla `minecraft:music_discs` tag, and the required Citadel declaration. These are missing in the upstream 1.21.1 port and would otherwise silently reduce parity.

### Keep a 1.21.1 fallback branch

Keep the verified 1.21.1 NeoForge baseline as a fallback in case 26.4 beta proves unstable. It is not the deliverable, but it preserves a working NeoForge build and a comparison point.

### Measure parity and verify at runtime

Normalize 26.4 data paths and compare registry IDs, asset inventories, language keys, config keys, and data-file presence against 1.20.1. Then launch the dedicated server and client on 26.4 and exercise representative mobs, spawning, rendering, sounds, drops, and Citadel animations.

Alternative considered: build-only verification (misses render-state, mixin, and data-pack failures).

## Risks / Trade-offs

- **NeoForge 26.4 is beta and breaking changes are still allowed** → Pin the exact build, keep API changes isolated in slices, and re-verify on every bump.
- **Citadel has no upstream 26.4 port** → Port the library first; keep the 1.21.1 API surface used by Alex's Mobs; fall back to 1.21.1 if the library port blocks progress.
- **Java 25 is not installed in the current environment** → Install a JDK 25 or use the Gradle toolchain resolver, and verify the build fails clearly on older Java.
- **1.21.2+ render-state and item-model changes are large** → Treat the client layer as a rewrite: port server/common first, then rebuild entity renderers on extract/submit states, then GUI/book rendering on `GuiGraphicsExtractor`, and compare against 1.20.1 in the client.
- **Mixin/refmap behavior may differ on 26.4** → Exercise mixins at client and server startup; add or fix the annotation-processor/refmap setup if needed.
- **The 26.4 stable release date is unknown** → Treat stable adoption as a separate follow-up; do not block the beta port on it.
- **The 1.21.1 fallback can drift** → Do not merge 26.4-only fixes back unless they apply to both branches.

## Migration Plan

1. Create `neoforge-26.4` from the upstream 1.21.1 branch; keep `1.20` and the 1.21.1 fallback intact.
2. Install or provision JDK 25; update the wrapper to Gradle 9.x and ModDevGradle 2.0.150.
3. Create the sibling Citadel fork and port its build and sources to 26.4; build the Citadel jar.
4. Wire Alex's Mobs to the Citadel 26.4 jar and the pinned NeoForge 26.4.0.0-beta.
5. Port Alex's Mobs subsystem by subsystem, compiling after each slice.
6. Restore the four data/dependency gaps.
7. Run the normalized parity audit and fix failures.
8. Launch the dedicated server and client; verify representative mobs and Citadel-backed rendering.
9. Document the setup, beta pin, and stable-26.4 follow-up; commit the 26.4 branch.

Rollback: switch back to the 1.21.1 fallback branch or `1.20`. No existing branch is rewritten.

## Open Questions

None at planning time. The mod version stays `1.22.9`; the NeoForge 26.4 beta pin will be recorded in `gradle.properties` and updated only with a full re-verification.
