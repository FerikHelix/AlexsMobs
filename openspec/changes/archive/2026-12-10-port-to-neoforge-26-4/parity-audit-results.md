# Parity audit

- baseline ref: `1.20`
- current: working tree

### Registry IDs (code + datapack registries)

- baseline: 430
- current: 448
- missing (FAIL): 0
- documented exceptions: 0
- added (informational): 18
  - `am_itemstack`
  - `am_itemstack_model`
  - `bald_eagle_challenge`
  - `compound_tag`
  - `daze`
  - `elephant_swag`
  - `emu_dodge`
  - `laviathan_four_passengers`
  - `mosquito_sick`
  - `optional_uuid`
  - `seagull_steal`
  - `stomp_leafcutter_anthill`
  - `thime`
  - `transmute_1000_items`
  - `undermine_underminer`
  - `void_worm_kill`
  - `void_worm_split`
  - `void_worm_summon`

### Asset paths

- baseline: 3363
- current: 3664
- missing (FAIL): 0
- documented exceptions: 0
- added (informational): 301

26.4 item definitions (`assets/alexsmobs/items/*.json`): 301; without a matching `models/item/*.json`: 0


### Language keys (en_us)

- baseline: 1076
- current: 1083
- missing (FAIL): 0
- documented exceptions: 0
- added (informational): 7
  - `alexsmobs.sound.subtitle.banana_slug_slime_expand_2`
  - `alexsmobs.sound.subtitle.endergrade_idle`
  - `alexsmobs.sound.subtitle.skreecher_detect`
  - `alexsmobs.sound.subtitle.sunbird_hurt`
  - `alexsmobs.sound.subtitle.triops_hurt`
  - `jukebox_song.alexsmobs.daze`
  - `jukebox_song.alexsmobs.thime`

### Config keys (CommonConfig)

- baseline: 248
- current: 248
- missing (FAIL): 0
- documented exceptions: 0
- added (informational): 0

### Data paths (normalized)

- baseline: 601
- current: 649
- missing (FAIL): 0
- documented exceptions: 2
  - `src/main/resources/data/c/loot_modifiers/global_loot_modifiers.json` - 26.4 LootModifierManager folder-scans data/alexsmobs/loot_modifiers/*.json; no index file needed (task 8.2).
  - `src/main/resources/data/minecraft/tags/items/music_discs.json` - Moved to the common c:music_discs tag in data/c/tags/item/music_discs.json (task 8.3).
- added (informational): 50
  - `src/main/resources/data/alexsmobs/banner_pattern/australia_0.json`
  - `src/main/resources/data/alexsmobs/banner_pattern/australia_1.json`
  - `src/main/resources/data/alexsmobs/banner_pattern/bear.json`
  - `src/main/resources/data/alexsmobs/banner_pattern/brazil.json`
  - `src/main/resources/data/alexsmobs/banner_pattern/new_mexico.json`
  - `src/main/resources/data/alexsmobs/enchantment/board_return.json`
  - `src/main/resources/data/alexsmobs/enchantment/lavawax.json`
  - `src/main/resources/data/alexsmobs/enchantment/serpentfriend.json`
  - `src/main/resources/data/alexsmobs/enchantment/straddle_jump.json`
  - `src/main/resources/data/alexsmobs/jukebox_song/daze.json`
  - `src/main/resources/data/alexsmobs/jukebox_song/thime.json`
  - `src/main/resources/data/alexsmobs/loot_modifiers/ancient_dart_dispenser.json`
  - `src/main/resources/data/alexsmobs/painting_variant/dog_poker.json`
  - `src/main/resources/data/alexsmobs/painting_variant/nft.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/bug_pheromones.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/clinging.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/knockback_resistance_from_strength.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/lava_vision_from_lava_bottle_and_bone_serpent_tooth.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_bug_pheromones.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_clinging.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_knockback_resistance.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_lava_vision.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_poison_resistance.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/long_soulsteal.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/poison_bottle_from_komodo_spit_and_centipede_leg.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/poison_bottle_from_komodo_spit_and_rattle.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/poison_bottle_from_poison_and_rattle.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/poison_resistance_from_poison_bottle_and_centipede_leg.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/soulsteal.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/speed_iii_from_strong_swiftness_and_gazelle_horn.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/strong_knockback_resistance.json`
  - `src/main/resources/data/alexsmobs/recipes/brewing/strong_soulsteal.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_centipede_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_crocodile_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_emu_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_fedora_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_flying_fish_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_froststalker_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_kimono_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_moose_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_novelty_hat_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_raccoon_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_roadrunner_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_rocky_roller_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_sombrero_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_spiked_turtle_shell_armor.json`
  - `src/main/resources/data/alexsmobs/tags/items/repairs_tarantula_hawk_elytra_armor.json`
  - `src/main/resources/data/c/tags/items/music_discs.json`
  - `src/main/resources/data/minecraft/tags/entity_types/immune_to_poison.json`
  - `src/main/resources/data/minecraft/tags/entity_types/immune_to_wither.json`

## Result

PASS - no non-exception baseline content is missing.
