# Spec Delta

## ADDED Requirements

### Requirement: Villager and wandering trader offers
Level-2 Fisherman villagers SHALL offer 1 ambergris for 20 emeralds
(max 3 uses, 4 XP). Wandering traders SHALL offer, as common trades:
animal dictionary (4 emeralds), acacia blossom (3), cockroach ootheca (2),
blobfish bucket (4), crocodile egg (6), bear fur (1), crocodile scute (5),
roadrunner feather (1), mosquito larva (1); and as rare trades: sombrero
(20), banana peel (1), blood sac (5) — each with its 1.20.1 max-uses and XP
values and a price multiplier of 0.05.

#### Scenario: Fisherman ambergris trade
- **WHEN** a level-2 Fisherman villager's offers are generated
- **THEN** one offer sells 20 emeralds for 1 ambergris with max uses 3 and 4 XP

#### Scenario: Wandering trader offers appear
- **WHEN** a wandering trader spawns with default config
- **THEN** its offer pool can include the common and rare Alex's Mobs items listed above at the stated emerald prices

### Requirement: Trade config gating
The `wanderingTraderOffers` config option SHALL control whether Alex's Mobs
wandering-trader offers are generated, and a zero mob spawn weight SHALL
exclude that mob's gated offer (cockroach ootheca, blobfish bucket,
crocodile egg), matching 1.20.1 meanings. Gating applies when offers are
generated; offers already generated are unchanged.

#### Scenario: Trader offers disabled
- **WHEN** `wanderingTraderOffers` is false and a wandering trader spawns
- **THEN** no Alex's Mobs items are added to its offers

#### Scenario: Spawn weight gates its offer
- **WHEN** `cockroachSpawnWeight` is 0 and a wandering trader spawns with offers enabled
- **THEN** cockroach ootheca is not among its tradable items, while ungated offers remain possible

### Requirement: Dispenser behaviours
Dispensing SHALL launch the correct projectile for shark tooth arrow,
ancient dart, cockroach ootheca, emu egg, and enderiophage rocket items.
Dispensing any of the fifteen 1.20.1 fish-bucket items shall empty its
contents into the faced block (or fail without consuming the item when the
target cannot accept it) and return an empty bucket on success.

#### Scenario: Projectile items fire
- **WHEN** a dispenser facing open space dispenses an ancient dart (or another listed item)
- **THEN** the corresponding projectile entity is launched in the facing direction and one item is consumed

#### Scenario: Fish bucket empties
- **WHEN** a dispenser dispenses a blobfish bucket facing water-accepting space
- **THEN** the blobfish spawns in the faced cell and the dispenser retains an empty bucket

#### Scenario: Bucket dispensing fails harmlessly
- **WHEN** a dispenser dispenses a fish bucket facing a solid block
- **THEN** the bucket item is not consumed into a fish and remains in the dispenser

### Requirement: Composter behaviours
Banana SHALL add a composter layer with probability 0.65 per item; banana
peel SHALL add one with probability 1.0, acacia blossom with probability
0.65, and gongylidia with probability 0.9, matching the 1.20.1 chances.

#### Scenario: Compostable items fill layers
- **WHEN** banana or acacia blossom is used on an unfilled composter repeatedly
- **THEN** roughly 65 percent of uses add a layer, and banana peel always adds a layer

### Requirement: Mungus biome transformation persistence
With transformation type 2, a Mungus explosion SHALL change the server-side
biome of the affected chunk section row to the matched biome, the change
SHALL persist in saved chunks across restart, and reverting the Mungus
SHALL restore the naturally generated biomes. Clients SHALL observe the
same biome change as the server.

#### Scenario: Transformation persists
- **WHEN** a type-2 Mungus expands in a chunk and the world is saved and reloaded
- **THEN** the chunk section row still reports the transformed biome in game and in saved data

#### Scenario: Revert restores biomes
- **WHEN** a transformed Mungus reverts
- **THEN** the chunk section row reports the biome the chunk generator produces for those coordinates

### Requirement: Lava vision fluid rendering
While the local player has the lava-vision effect, lava SHALL render with
transparency equal to the configured lava-vision opacity. Without the
effect, lava SHALL render normally opaque.

#### Scenario: Effect makes lava transparent
- **WHEN** the player has lava vision and looks at lava
- **THEN** the lava surface is translucent at the configured opacity and the entity behind it is visible

#### Scenario: No effect, opaque lava
- **WHEN** the player does not have lava vision
- **THEN** lava renders with vanilla opacity and no Alex's Mobs tint change

### Requirement: Spawn egg appearance
Every `alexsmobs:spawn_egg_*` item SHALL render as a coloured spotted egg
using its 1.20.1 base and spot colours, with no missing-texture
checkerboard in creative inventory search, in hand, or in item frames.
Using the egg SHALL spawn the corresponding mob as in 1.20.1.

#### Scenario: Eggs render coloured everywhere
- **WHEN** the creative inventory search lists all Alex's Mobs spawn eggs
- **THEN** each egg renders with its 1.20.1 base/spot colours and none shows the purple-black checkerboard

#### Scenario: Egg spawns its mob
- **WHEN** a player uses spawn_egg_grizzly_bear on a block
- **THEN** a grizzly bear spawns and one egg is consumed in survival
