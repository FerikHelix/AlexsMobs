# entity-attributes Specification

## Purpose

Guarantees that every modded LivingEntity exposes the full set of attributes its AI goals and vanilla superclass code paths read, so no mob can crash the server with a "Can't find attribute" error while ticking.

## Requirements

### Requirement: Tempt-goal mobs expose tempt range
Every mob whose AI includes a vanilla tempt goal — directly, or via a subclass that inherits the vanilla goal-selection logic — SHALL expose the `minecraft:tempt_range` attribute (vanilla default 10.0 unless explicitly tuned for that species).

#### Scenario: Tempt goal evaluates without crashing
- **WHEN** a mob with a vanilla tempt goal ticks in a loaded world (including natural spawn during world creation)
- **THEN** goal selection completes without throwing "Can't find attribute minecraft:tempt_range", and a nearby player holding the mob's tempt item can attract it within the configured range

#### Scenario: Animal-hierarchy mobs expose tempt range
- **WHEN** any animal, tamable animal, or tempt-capable water animal mob is inspected (e.g. via the `/attribute` command)
- **THEN** it exposes `minecraft:tempt_range`, even if its current tempt behaviour uses a custom goal implementation

### Requirement: Melee mobs keep attack damage
Every mob that deals melee damage through vanilla or modded melee code SHALL expose `minecraft:attack_damage` with the base value configured for that species; correcting the attribute supplier basis SHALL NOT drop, reset, or change any species' configured attack damage.

#### Scenario: Melee hit uses configured damage
- **WHEN** a melee-capable mob successfully hits a target
- **THEN** the hit applies damage derived from its configured `minecraft:attack_damage` value, without throwing "Can't find attribute minecraft:attack_damage"

### Requirement: Flying-control mobs expose flying speed
Every mob whose movement is driven by vanilla flying movement control SHALL expose `minecraft:flying_speed` with a configured base value.

#### Scenario: Flying movement ticks without crashing
- **WHEN** a mob using vanilla flying movement control receives a movement target and ticks
- **THEN** movement completes without throwing "Can't find attribute minecraft:flying_speed"

### Requirement: Every LivingEntity type has a registered supplier
Every registered `LivingEntity` mob type SHALL have an attribute supplier registered at startup; non-living types such as projectiles and part entities are exempt.

#### Scenario: Summoning any living mob type
- **WHEN** any LivingEntity mob type (excluding part entities) is summoned in a fresh world
- **THEN** it spawns and ticks without throwing any "Can't find attribute" error for base attributes such as `minecraft:max_health` or `minecraft:movement_speed`

### Requirement: Verification fails on incomplete suppliers
The project's attribute audit and GameTest suite SHALL detect an incomplete supplier: each check MUST fail (non-zero exit / failed test naming the mob type and missing attribute) when a required attribute is absent, and MUST pass when all suppliers are complete.

#### Scenario: Audit catches a missing attribute
- **WHEN** the attribute audit runs against a mob whose supplier lacks an attribute its goals require
- **THEN** the audit exits non-zero and reports the mob type and the missing attribute

#### Scenario: GameTests pass on complete suppliers
- **WHEN** the GameTest suite runs against the corrected suppliers
- **THEN** all summon-and-tick tests pass, and a deliberately broken supplier (test-only proof) makes the corresponding test fail
