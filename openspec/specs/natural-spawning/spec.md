# natural-spawning Specification

## Purpose

Guarantees that Alex's Mobs biome spawn pools resolve against tags that exist in Minecraft 26.4, that installs carrying pre-fix generated configs are migrated without losing customisations, and that newly loaded areas are populated with natural packs on first load.

## Requirements

### Requirement: Spawn-pool tag references resolve

Every biome tag referenced by a mob's default spawn pool SHALL resolve to a tag that exists in the loaded 26.4 environment (core, NeoForge common tags, or Alex's Mobs' own biome tags), for both required and negated entries.

#### Scenario: Dead tag reference is detected

- **WHEN** a default spawn pool references a tag that does not exist in 26.4
- **THEN** the biome-spawn audit fails non-zero and names the mob pool and the unresolved tag

#### Scenario: Negated entry excludes as intended

- **WHEN** a pool negates a resolved tag (for example flying fish negating cold/hot ocean tags)
- **THEN** biomes carrying that tag do not match the pool, and biomes without it still can

### Requirement: Previously dead biomes and species regain spawn pools

Biomes and species whose pools were dead under the pre-fix tag references SHALL match their intended 1.20.1 pools again, without any species losing a biome it matched before the fix.

#### Scenario: Plains, desert and swamp regain creature pools

- **WHEN** the effective biome spawn settings for plains, desert, swamp, snowy plains or mushroom fields are inspected
- **THEN** each contains the Alex's Mobs creature entries its 1.20.1 pools intend (for example plains: bison, crow, raccoon; desert: roadrunner, rattlesnake, tarantula hawk; swamp: crocodile, alligator snapping turtle, shoebill, anaconda)

#### Scenario: Dead-at-zero species can spawn in vanilla biomes

- **WHEN** a species whose pool matched no vanilla biome before the fix (for example orca, hammerhead shark, moose, guster, mungus) is checked against vanilla biomes
- **THEN** it matches at least the vanilla biome(s) its 1.20.1 pool intends

#### Scenario: No unintended widening remains

- **WHEN** effective pools are compared before and after the fix for a negated-tag species (for example platypus, flying fish, cave mobs)
- **THEN** biomes the 1.20.1 pool excludes (frozen river, cold/hot oceans, mushroom fields) no longer match solely because a negated tag was missing

### Requirement: Generated biome-spawn configs are migrated

Existing `config/alexsmobs/*_spawns.json` files containing pre-fix dead tag values SHALL be rewritten to the corrected values on startup before they are read, preserving every other entry the user customised.

#### Scenario: Stale config is migrated on upgrade

- **WHEN** the game starts with an existing biome-spawn config containing a `forge:` tag value
- **THEN** the file is rewritten with the corrected tag value and all other pools, entries and negations are unchanged

#### Scenario: Customised config survives migration

- **WHEN** a user has added, removed or negated biome entries in an existing config file
- **THEN** migration keeps those customisations and only replaces known dead tag values

#### Scenario: Fresh install generates corrected configs

- **WHEN** no biome-spawn config file exists
- **THEN** the generated file contains only tag references that resolve in 26.4

### Requirement: First-load areas are populated with natural packs

When a chunk is loaded for the first time in a world, the area SHALL be offered pack spawns drawn from its effective biome spawn settings — species weight, group size and category — subject to each species' spawn-placement and check-spawn rules.

#### Scenario: Fresh plains chunk shows a pack at first view

- **WHEN** a player first enters a newly generated plains chunk within natural-spawn distance
- **THEN** pack(s) from the plains pool are present or spawnable there without waiting for the slow natural fill cycle, instead of the chunk starting empty

#### Scenario: Seeding respects placement rules

- **WHEN** first-load seeding attempts a species in a position
- **THEN** a water species is never placed on dry land, a land species is never placed in water, and a species whose check-spawn rules fail at that position is not placed there

#### Scenario: Seeding can be disabled by config

- **WHEN** the pack-seeding toggle is turned off in config
- **THEN** no first-load seeding occurs and natural spawning behaves as before this change

### Requirement: Seeding is bounded and not repeated

First-load seeding SHALL be bounded per chunk by a configurable budget, SHALL respect category population limits already present in the area, and SHALL NOT seed a chunk again when it is saved and reloaded.

#### Scenario: Reloaded chunk is not re-seeded

- **WHEN** a previously populated chunk is saved, unloaded and loaded again
- **THEN** no additional seeded packs appear in that chunk

#### Scenario: Seeding budget caps attempts

- **WHEN** a chunk loads in a species-rich biome (for example jungle or mangrove swamp)
- **THEN** seeding stops at the configured per-chunk budget instead of spawning the whole biome pool, and world generation/load shows no measurable stall attributable to seeding

### Requirement: Verification detects dead spawn pools

The project SHALL have an automated biome-spawn audit that compares default spawn-pool tag references against the tags available in 26.4 and fails when any reference is unresolved.

#### Scenario: Audit passes on corrected pools

- **WHEN** the biome-spawn audit runs against the corrected defaults
- **THEN** it exits zero and reports every referenced tag as resolved

#### Scenario: Audit catches a reintroduced dead tag

- **WHEN** a default pool is changed to reference a non-existent tag (test-only proof)
- **THEN** the audit exits non-zero and names the pool and tag
