# citadel-integration Specification

## Purpose

Defines how the Citadel library is forked, ported to Minecraft 26.4, built, declared, and consumed by Alex's Mobs.

## Requirements

### Requirement: Locally buildable Citadel fork
The Citadel source SHALL be available in a documented sibling checkout, ported to Minecraft 26.4 / NeoForge 26.4.0.0-beta / Java 25, and SHALL build a compatible jar.

#### Scenario: Citadel builds for 26.4
- **WHEN** the Citadel fork is built with Java 25 and the pinned NeoForge 26.4 beta
- **THEN** it produces a Citadel jar without build errors

#### Scenario: Citadel location is documented
- **WHEN** a developer reads the project build documentation
- **THEN** the expected Citadel checkout location, build order, and pinned version are stated

### Requirement: Required runtime dependency
Alex's Mobs SHALL declare Citadel as a required dependency so that loading without Citadel fails visibly instead of producing partial or broken behavior.

#### Scenario: Missing Citadel blocks loading
- **WHEN** Alex's Mobs is installed without Citadel
- **THEN** NeoForge reports the missing required dependency

#### Scenario: Present Citadel allows loading
- **WHEN** the verified Citadel jar is present
- **THEN** Alex's Mobs loads normally

### Requirement: API compatibility
Alex's Mobs SHALL compile and run against the ported Citadel API, including animation, model, book, pathfinding, and biome-spawn helpers used by the mod.

#### Scenario: Compile against ported Citadel
- **WHEN** Alex's Mobs compiles against the Citadel 26.4 jar
- **THEN** no required Citadel API symbol is missing or incompatible

#### Scenario: Citadel-backed behavior works
- **WHEN** a mob with a Citadel animation or model is rendered and ticked
- **THEN** the animation/model behaves as in the 1.20.1 release

### Requirement: Reproducible dependency resolution
The build SHALL resolve Citadel from a declared local path or repository rather than an undeclared machine-specific absolute path.

#### Scenario: Clean checkout instructions are followed
- **WHEN** a developer follows the documented setup on a fresh machine
- **THEN** the build resolves the same Citadel version without editing source files

#### Scenario: Version mismatch is visible
- **WHEN** the available Citadel jar does not match the pinned version
- **THEN** the build or runtime fails with a clear version error

### Requirement: Citadel port coverage
The Citadel fork SHALL retain the library features Alex's Mobs relies on rather than removing them to simplify the 26.4 compile.

#### Scenario: Required library features remain
- **WHEN** the ported Citadel public API is compared with the 1.21.1 version
- **THEN** every feature used by Alex's Mobs remains available or has an equivalent replacement
