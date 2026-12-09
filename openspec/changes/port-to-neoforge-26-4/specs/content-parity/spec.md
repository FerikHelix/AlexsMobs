# Spec Delta

## Purpose

Guarantees that the Minecraft 26.4 build preserves the complete player-visible and data-driven content set of the 1.20.1 release.

## ADDED Requirements

### Requirement: Registry parity

Every entity, block, item, sound event, particle, effect, menu, and block-entity identifier present in the 1.20.1 release SHALL exist with the same identifier in the 26.4 build.

#### Scenario: Identifier comparison

- **WHEN** the registry identifiers of the 1.20.1 and 26.4 builds are compared
- **THEN** every 1.20.1 identifier has an exact 26.4 match

#### Scenario: New identifiers are additive

- **WHEN** the 26.4 build introduces identifiers not present in 1.20.1
- **THEN** those identifiers are limited to platform-required additions and do not replace existing ones

### Requirement: Asset parity

All textures, models, blockstates, sounds, particle definitions, and language files from the 1.20.1 release SHALL remain available in the 26.4 build.

#### Scenario: Asset inventory comparison

- **WHEN** the asset file inventory of the 1.20.1 and 26.4 builds is compared
- **THEN** no 1.20.1 asset path is missing and unchanged-format assets are byte-equivalent

#### Scenario: Language keys are preserved

- **WHEN** the English language keys of the 1.20.1 and 26.4 builds are compared
- **THEN** every 1.20.1 key is present and additional keys are additive

### Requirement: Data parity

Advancements, loot tables, recipes, tags, worldgen, enchantments, jukebox songs, banner patterns, paintings, and spawn modifiers SHALL be present in their 26.4 data formats.

#### Scenario: Data inventory comparison

- **WHEN** the data-file inventory is normalized for 26.4 directory names and compared with 1.20.1
- **THEN** no gameplay data category is missing

#### Scenario: Spawn modifiers apply

- **WHEN** a world is generated or loaded
- **THEN** biome and structure spawn modifiers can add the same modded mobs as the 1.20.1 release

#### Scenario: Loot modifiers apply

- **WHEN** loot is generated for a vanilla block or entity targeted by a modded loot modifier
- **THEN** the configured extra drops can appear

### Requirement: Configuration parity

Every configuration option and biome-spawn default exposed by the 1.20.1 release SHALL remain available with the same meaning in the 26.4 build.

#### Scenario: Config inventory comparison

- **WHEN** the configuration keys and defaults are compared between releases
- **THEN** every 1.20.1 key exists and controls the same behavior

### Requirement: Gameplay parity

Mobs, items, blocks, sounds, advancements, rendering, and supported optional integrations SHALL behave equivalently to the 1.20.1 release.

#### Scenario: Representative mobs work

- **WHEN** a player summons and interacts with representative mobs from different categories
- **THEN** their rendering, sounds, AI, drops, and spawn eggs behave as in 1.20.1

#### Scenario: Optional integration tags load

- **WHEN** the game loads tags for optional integrations
- **THEN** the mod's tag files are accepted without errors
