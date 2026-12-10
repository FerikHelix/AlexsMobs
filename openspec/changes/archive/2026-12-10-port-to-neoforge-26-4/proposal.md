# Proposal

## Why

The user wants Alex's Mobs on the latest Minecraft release: **Minecraft 26.4** with **NeoForge 26.4.0.0-beta** and **Java 25**. The repository is still on Forge 1.20.1, and neither Alex's Mobs nor Citadel has a 26.x release. The upstream 1.21.1 NeoForge branches are the newest working code and already build, so they are the correct base for the 26.4 migration. NeoForge 26.4 is still beta, so the port must pin an exact build and be re-verified when a stable 26.4 build appears.

## What Changes

- Create a `neoforge-26.4` branch from the upstream 1.21.1 NeoForge code; keep `1.20` and a 1.21.1 fallback branch intact.
- Fork Citadel 1.21.1 into a sibling checkout and port it to Minecraft 26.4 / NeoForge 26.4 first.
- Port Alex's Mobs from 1.21.1 to 26.4 against the ported Citadel, including the 1.21.2+ rendering changes, registry/data-component changes, and Java 25 requirements.
- Move the build to Gradle 9.x, ModDevGradle 2.0.150, Java 25, and NeoForge `26.4.0.0-beta`.
- Restore the four known parity gaps: the structure-spawn modifier JSON, the global loot-modifier index, the vanilla `minecraft:music_discs` tag, and the required Citadel dependency declaration.
- Preserve every 1.20.1 asset and behavior, and add a repeatable parity audit.
- Verify client and dedicated-server startup on 26.4, including representative mobs, spawning, rendering, sounds, drops, and Citadel-backed animations.
- Document the beta pin, the Citadel build order, and the process for moving to a stable 26.4 build later.

**Out of scope:** Minecraft 26.3, stable 26.4 (not published yet), new gameplay/content, and distribution-platform publishing. A stable 26.4 bump is a follow-up once NeoForge drops the `-beta` suffix.

## Capabilities

### New Capabilities

- `platform/neoforge-26-4`: The mod builds, loads, and runs on Minecraft 26.4 with NeoForge 26.4.0.0-beta and Java 25, including client and dedicated-server startup.
- `content-parity`: Every player-visible and data-driven feature of the 1.20.1 release remains available and equivalent after the 26.4 migration.
- `citadel-integration`: A locally buildable Citadel fork is ported to 26.4, pinned, and consumed by Alex's Mobs as a required runtime dependency.

### Modified Capabilities

None. This repository has no existing OpenSpec specs.

## Impact

- **Build:** Gradle 9.x, ModDevGradle 2.0.150, NeoForge `26.4.0.0-beta`, Java 25, `src/main/templates/META-INF/neoforge.mods.toml`.
- **Code:** 752 Alex's Mobs Java files plus 178 Citadel Java files; NeoForge 26.4 API changes, render-state changes, registry changes, and Java 25 language/toolchain changes.
- **Resources:** 3,364 asset files preserved; data directories and formats updated for 26.4.
- **Dependencies:** Citadel 26.4 from a sibling checkout; JEI remains optional and compile-only.
- **Verification:** `gradlew build`, client and dedicated-server startup, representative mob checks, and a normalized parity audit against 1.20.1.
- **Risks:** NeoForge 26.4 is beta with breaking changes allowed; Citadel has no 26.x upstream; Java 25 must be installed or provisioned; mixin/refmap and rendering changes may fail only at runtime.
