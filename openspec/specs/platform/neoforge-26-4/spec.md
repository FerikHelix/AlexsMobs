# platform/neoforge-26-4 Specification

## Purpose

Defines the build and runtime contract for running Alex's Mobs on Minecraft 26.4 with NeoForge 26.4.0.0-beta and Java 25.

## Requirements

### Requirement: Build target
The project SHALL compile against Minecraft 26.4, NeoForge 26.4.0.0-beta, and Java 25 using the repository's Gradle 9.x wrapper.

#### Scenario: Clean build succeeds
- **WHEN** a developer runs the Gradle build task on a clean checkout with Java 25
- **THEN** all production sources compile and a distributable jar is produced

#### Scenario: Wrong Java version is rejected
- **WHEN** the build runs with a Java version below 25
- **THEN** the build fails with a toolchain error instead of producing a jar

### Requirement: Client startup
The modded client SHALL reach the main menu with Alex's Mobs and Citadel loaded and without missing-registry, mixin-application, or render-state errors.

#### Scenario: Client reaches main menu
- **WHEN** the NeoForge 26.4 client is launched from the project
- **THEN** the game reaches the main menu and the log contains no fatal mod-loading errors

#### Scenario: Missing Citadel is reported
- **WHEN** the client is started without the Citadel dependency
- **THEN** NeoForge reports Citadel as a missing required dependency and does not silently load Alex's Mobs

### Requirement: Dedicated server startup
The modded dedicated server SHALL start with Alex's Mobs loaded and SHALL not require client-only classes during startup.

#### Scenario: Server starts headlessly
- **WHEN** the NeoForge 26.4 server is launched with the EULA accepted
- **THEN** the server reaches the "Done" state and the log contains no client-class loading errors

### Requirement: NeoForge-only runtime
The mod SHALL use NeoForge 26.4 APIs and SHALL NOT require Forge-specific or pre-26.x NeoForge runtime classes.

#### Scenario: Load on NeoForge only
- **WHEN** the mod is installed on a NeoForge 26.4 instance without Forge
- **THEN** the mod loads and reaches the same startup state as the verified development environment

### Requirement: Metadata declares the platform
The built jar SHALL declare Minecraft 26.4, NeoForge 26.4.0.0-beta, and Citadel as required dependencies in its NeoForge metadata.

#### Scenario: Metadata inspection
- **WHEN** the produced jar metadata is inspected
- **THEN** it names NeoForge 26.4, the 26.4 Minecraft range, and Citadel with compatible version bounds

### Requirement: Pinned beta build
The build SHALL pin the exact NeoForge 26.4 beta build used for verification and SHALL fail visibly if the dependency is changed without re-verification.

#### Scenario: Beta build is recorded
- **WHEN** the build configuration is inspected
- **THEN** the NeoForge 26.4 beta build number and the Citadel port version are explicit
