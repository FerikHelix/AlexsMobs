package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import com.github.alexthe666.citadel.server.block.LecternBooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import com.github.alexthe666.alexsmobs.misc.AMProjectileDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AMItemRegistry {
    public static final AMArmorMaterial ROADRUNNER_ARMOR_MATERIAL = new AMArmorMaterial("roadrunner", 18, new int[]{3, 3, 3, 3}, 20, SoundEvents.ARMOR_EQUIP_TURTLE, 0);
    public static final AMArmorMaterial CROCODILE_ARMOR_MATERIAL = new AMArmorMaterial("crocodile", 22, new int[]{2, 5, 7, 3}, 25, SoundEvents.ARMOR_EQUIP_TURTLE, 1);
    public static final AMArmorMaterial CENTIPEDE_ARMOR_MATERIAL = new AMArmorMaterial("centipede", 20, new int[]{6, 6, 6, 6}, 22, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F);
    public static final AMArmorMaterial MOOSE_ARMOR_MATERIAL = new AMArmorMaterial("moose", 19, new int[]{3, 3, 3, 3}, 21, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F);
    public static final AMArmorMaterial RACCOON_ARMOR_MATERIAL = new AMArmorMaterial("raccoon", 17, new int[]{3, 3, 3, 3}, 21, SoundEvents.ARMOR_EQUIP_LEATHER, 2.5F);
    public static final AMArmorMaterial SOMBRERO_ARMOR_MATERIAL = new AMArmorMaterial("sombrero", 14, new int[]{2, 2, 2, 2}, 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final AMArmorMaterial SPIKED_TURTLE_SHELL_ARMOR_MATERIAL = new AMArmorMaterial("spiked_turtle_shell", 35, new int[]{3, 3, 3, 3}, 30, SoundEvents.ARMOR_EQUIP_TURTLE, 1F, 0.2F);
    public static final AMArmorMaterial FEDORA_ARMOR_MATERIAL = new AMArmorMaterial("fedora", 10, new int[]{2, 2, 2, 2}, 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final AMArmorMaterial EMU_ARMOR_MATERIAL = new AMArmorMaterial("emu", 9, new int[]{4, 4, 4, 4}, 20, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final AMArmorMaterial TARANTULA_HAWK_ELYTRA_MATERIAL = new AMArmorMaterial("tarantula_hawk_elytra", 9, new int[]{3, 3, 3, 3}, 5, SoundEvents.ARMOR_EQUIP_LEATHER, 0);
    public static final AMArmorMaterial FROSTSTALKER_ARMOR_MATERIAL = new AMArmorMaterial("froststalker", 9, new int[]{3, 3, 3, 3}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final AMArmorMaterial ROCKY_ARMOR_MATERIAL = new AMArmorMaterial("rocky_roller", 20, new int[]{2, 5, 7, 3}, 10, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F);
    public static final AMArmorMaterial FLYING_FISH_MATERIAL = new AMArmorMaterial("flying_fish", 9, new int[]{1, 1, 1, 1}, 8, SoundEvents.ARMOR_EQUIP_LEATHER, 0F);
    public static final AMArmorMaterial NOVELTY_HAT_MATERIAL = new AMArmorMaterial("novelty_hat", 10, new int[]{2, 2, 2, 2}, 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0F);
    public static final AMArmorMaterial KIMONO_MATERIAL = new AMArmorMaterial("kimono", 8, new int[]{3, 3, 3, 3}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0F);

    public static final DeferredRegister<Item> DEF_REG = DeferredRegister.create(Registries.ITEM, AlexsMobs.MODID);

    static{
        initSpawnEggs();
    }

    public static final DeferredHolder<Item, Item> TAB_ICON = DEF_REG.register("tab_icon", () -> new ItemTabIcon(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANIMAL_DICTIONARY = DEF_REG.register("animal_dictionary", () -> new ItemAnimalDictionary(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BEAR_FUR = DEF_REG.register("bear_fur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BEAR_DUST = DEF_REG.register("bear_dust", () -> new ItemBearDust(new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> ROADRUNNER_FEATHER = DEF_REG.register("roadrunner_feather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ROADDRUNNER_BOOTS = DEF_REG.register("roadrunner_boots", () -> new ItemModArmor(ROADRUNNER_ARMOR_MATERIAL, ArmorItem.Type.BOOTS));
    public static final DeferredHolder<Item, Item> LAVA_BOTTLE = DEF_REG.register("lava_bottle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BONE_SERPENT_TOOTH = DEF_REG.register("bone_serpent_tooth", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> GAZELLE_HORN = DEF_REG.register("gazelle_horn", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> CROCODILE_SCUTE = DEF_REG.register("crocodile_scute", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CROCODILE_CHESTPLATE = DEF_REG.register("crocodile_chestplate", () -> new ItemModArmor(CROCODILE_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE));
    public static final DeferredHolder<Item, Item> MAGGOT = DEF_REG.register("maggot", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> BANANA = DEF_REG.register("banana", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build())));
    public static final DeferredHolder<Item, Item> ANCIENT_DART = DEF_REG.register("ancient_dart", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> HALO = DEF_REG.register("halo", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLOOD_SAC = DEF_REG.register("blood_sac", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> MOSQUITO_PROBOSCIS = DEF_REG.register("mosquito_proboscis", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLOOD_SPRAYER = DEF_REG.register("blood_sprayer", () -> new ItemBloodSprayer(new Item.Properties().durability(100)));
    public static final DeferredHolder<Item, Item> RATTLESNAKE_RATTLE = DEF_REG.register("rattlesnake_rattle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHORUS_ON_A_STICK = DEF_REG.register("chorus_on_a_stick", () -> new ItemChorusOnAStick(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SHARK_TOOTH = DEF_REG.register("shark_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHARK_TOOTH_ARROW = DEF_REG.register("shark_tooth_arrow", () -> new ItemModArrow(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOBSTER_TAIL = DEF_REG.register("lobster_tail", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build())));
    public static final DeferredHolder<Item, Item> COOKED_LOBSTER_TAIL = DEF_REG.register("cooked_lobster_tail", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.65F).build())));
    public static final DeferredHolder<Item, Item> LOBSTER_BUCKET = DEF_REG.register("lobster_bucket", () -> new ItemModFishBucket(AMEntityRegistry.LOBSTER, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> KOMODO_SPIT = DEF_REG.register("komodo_spit", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KOMODO_SPIT_BOTTLE = DEF_REG.register("komodo_spit_bottle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> POISON_BOTTLE = DEF_REG.register("poison_bottle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SOPA_DE_MACACO = DEF_REG.register("sopa_de_macaco", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).usingConvertsTo(Items.BOWL).build()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> CENTIPEDE_LEG = DEF_REG.register("centipede_leg", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CENTIPEDE_LEGGINGS = DEF_REG.register("centipede_leggings", () -> new ItemModArmor(CENTIPEDE_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS));
    public static final DeferredHolder<Item, Item> MOSQUITO_LARVA = DEF_REG.register("mosquito_larva", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOOSE_ANTLER = DEF_REG.register("moose_antler", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOOSE_HEADGEAR = DEF_REG.register("moose_headgear", () -> new ItemModArmor(MOOSE_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> MOOSE_RIBS = DEF_REG.register("moose_ribs", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build())));
    public static final DeferredHolder<Item, Item> COOKED_MOOSE_RIBS = DEF_REG.register("cooked_moose_ribs", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.85F).build())));
    public static final DeferredHolder<Item, Item> MIMICREAM = DEF_REG.register("mimicream", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RACCOON_TAIL = DEF_REG.register("raccoon_tail", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FRONTIER_CAP = DEF_REG.register("frontier_cap", () -> new ItemModArmor(RACCOON_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> BLOBFISH = DEF_REG.register("blobfish", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).effect(new MobEffectInstance(MobEffects.POISON, 120, 0), 1F).build())));
    public static final DeferredHolder<Item, Item> BLOBFISH_BUCKET = DEF_REG.register("blobfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.BLOBFISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FISH_OIL = DEF_REG.register("fish_oil", () -> new ItemFishOil(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> MARACA = DEF_REG.register("maraca", () -> new ItemMaraca(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SOMBRERO = DEF_REG.register("sombrero", () -> new ItemModArmor(SOMBRERO_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> COCKROACH_WING_FRAGMENT = DEF_REG.register("cockroach_wing_fragment", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COCKROACH_WING = DEF_REG.register("cockroach_wing", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COCKROACH_OOTHECA = DEF_REG.register("cockroach_ootheca", () -> new ItemAnimalEgg(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ACACIA_BLOSSOM = DEF_REG.register("acacia_blossom", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SOUL_HEART = DEF_REG.register("soul_heart", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPIKED_SCUTE = DEF_REG.register("spiked_scute", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPIKED_TURTLE_SHELL = DEF_REG.register("spiked_turtle_shell", () -> new ItemModArmor(SPIKED_TURTLE_SHELL_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> SHRIMP_FRIED_RICE = DEF_REG.register("shrimp_fried_rice", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> GUSTER_EYE = DEF_REG.register("guster_eye", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> POCKET_SAND = DEF_REG.register("pocket_sand", () -> new ItemPocketSand(new Item.Properties().durability(220)));
    public static final DeferredHolder<Item, Item> WARPED_MUSCLE = DEF_REG.register("warped_muscle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HEMOLYMPH_SAC = DEF_REG.register("hemolymph_sac", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HEMOLYMPH_BLASTER = DEF_REG.register("hemolymph_blaster", () -> new ItemHemolymphBlaster(new Item.Properties().durability(150)));
    public static final DeferredHolder<Item, Item> WARPED_MIXTURE = DEF_REG.register("warped_mixture", () -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredHolder<Item, Item> STRADDLITE = DEF_REG.register("straddlite", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> STRADPOLE_BUCKET = DEF_REG.register("stradpole_bucket", () -> new ItemModFishBucket(AMEntityRegistry.STRADPOLE, Fluids.LAVA, new Item.Properties()));
    public static final DeferredHolder<Item, Item> STRADDLEBOARD = DEF_REG.register("straddleboard", () -> new ItemStraddleboard(new Item.Properties().fireResistant().durability(220)));
    public static final DeferredHolder<Item, Item> EMU_EGG = DEF_REG.register("emu_egg", () -> new ItemAnimalEgg(new Item.Properties().stacksTo(8)));
    public static final DeferredHolder<Item, Item> BOILED_EMU_EGG = DEF_REG.register("boiled_emu_egg", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> EMU_FEATHER = DEF_REG.register("emu_feather", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> EMU_LEGGINGS = DEF_REG.register("emu_leggings", () -> new ItemModArmor(EMU_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS));
    public static final DeferredHolder<Item, Item> PLATYPUS_BUCKET = DEF_REG.register("platypus_bucket", () -> new ItemModFishBucket(AMEntityRegistry.PLATYPUS, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FEDORA = DEF_REG.register("fedora", () -> new ItemModArmor(FEDORA_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> DROPBEAR_CLAW = DEF_REG.register("dropbear_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KANGAROO_MEAT = DEF_REG.register("kangaroo_meat", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).build())));
    public static final DeferredHolder<Item, Item> COOKED_KANGAROO_MEAT = DEF_REG.register("cooked_kangaroo_meat", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.85F).build())));
    public static final DeferredHolder<Item, Item> KANGAROO_HIDE = DEF_REG.register("kangaroo_hide", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KANGAROO_BURGER = DEF_REG.register("kangaroo_burger", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> AMBERGRIS = DEF_REG.register("ambergris", () -> new ItemFuel(new Item.Properties(), 12800));
    public static final DeferredHolder<Item, Item> CACHALOT_WHALE_TOOTH = DEF_REG.register("cachalot_whale_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ECHOLOCATOR = DEF_REG.register("echolocator", () -> new ItemEcholocator(new Item.Properties().durability(100), ItemEcholocator.EchoType.ECHOLOCATION));
    public static final DeferredHolder<Item, Item> ENDOLOCATOR = DEF_REG.register("endolocator", () -> new ItemEcholocator(new Item.Properties().durability(25), ItemEcholocator.EchoType.ENDER));
    public static final DeferredHolder<Item, Item> GONGYLIDIA = DEF_REG.register("gongylidia", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(1.2F).build())));
    public static final DeferredHolder<Item, Item> LEAFCUTTER_ANT_PUPA = DEF_REG.register("leafcutter_ant_pupa", () -> new ItemLeafcutterPupa(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ENDERIOPHAGE_ROCKET = DEF_REG.register("enderiophage_rocket", () -> new ItemEnderiophageRocket(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE_INVENTORY = DEF_REG.register("falconry_glove_inventory", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE_HAND = DEF_REG.register("falconry_glove_hand", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE = DEF_REG.register("falconry_glove", () -> new ItemFalconryGlove(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> FALCONRY_HOOD = DEF_REG.register("falconry_hood", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_WING_FRAGMENT = DEF_REG.register("tarantula_hawk_wing_fragment", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_WING = DEF_REG.register("tarantula_hawk_wing", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_ELYTRA = DEF_REG.register("tarantula_hawk_elytra", () -> new ItemTarantulaHawkElytra(new Item.Properties().durability(800).rarity(Rarity.UNCOMMON), TARANTULA_HAWK_ELYTRA_MATERIAL.getHolder()));
    public static final DeferredHolder<Item, Item> MYSTERIOUS_WORM = DEF_REG.register("mysterious_worm", () -> new ItemMysteriousWorm(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> VOID_WORM_MANDIBLE = DEF_REG.register("void_worm_mandible", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VOID_WORM_EYE = DEF_REG.register("void_worm_eye", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> DIMENSIONAL_CARVER = DEF_REG.register("dimensional_carver", () -> new ItemDimensionalCarver(new Item.Properties().durability(20).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> SHATTERED_DIMENSIONAL_CARVER = DEF_REG.register("shattered_dimensional_carver", () -> new ItemShatteredDimensionalCarver(new Item.Properties().durability(4).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SERRATED_SHARK_TOOTH = DEF_REG.register("serrated_shark_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FRILLED_SHARK_BUCKET = DEF_REG.register("frilled_shark_bucket", () -> new ItemModFishBucket(AMEntityRegistry.FRILLED_SHARK, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHIELD_OF_THE_DEEP = DEF_REG.register("shield_of_the_deep", () -> new ItemShieldOfTheDeep(new Item.Properties().durability(400).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> MIMIC_OCTOPUS_BUCKET = DEF_REG.register("mimic_octopus_bucket", () -> new ItemModFishBucket(AMEntityRegistry.MIMIC_OCTOPUS, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FROSTSTALKER_HORN = DEF_REG.register("froststalker_horn", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FROSTSTALKER_HELMET = DEF_REG.register("froststalker_helmet", () -> new ItemModArmor(FROSTSTALKER_ARMOR_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> PIGSHOES = DEF_REG.register("pigshoes", () -> new ItemPigshoes(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> STRADDLE_HELMET = DEF_REG.register("straddle_helmet", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> STRADDLE_SADDLE = DEF_REG.register("straddle_saddle", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredHolder<Item, Item> COSMIC_COD = DEF_REG.register("cosmic_cod", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.3F).effect(new MobEffectInstance(AMEffectRegistry.ENDER_FLU, 12000), 0.15F).build())));
    public static final DeferredHolder<Item, Item> SHED_SNAKE_SKIN = DEF_REG.register("shed_snake_skin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VINE_LASSO_INVENTORY = DEF_REG.register("vine_lasso_inventory", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VINE_LASSO_HAND = DEF_REG.register("vine_lasso_hand", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VINE_LASSO = DEF_REG.register("vine_lasso", () -> new ItemVineLasso(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ROCKY_SHELL = DEF_REG.register("rocky_shell", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ROCKY_CHESTPLATE = DEF_REG.register("rocky_chestplate", () -> new ItemModArmor(ROCKY_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE));
    public static final DeferredHolder<Item, Item> POTTED_FLUTTER = DEF_REG.register("potted_flutter", () -> new ItemFlutterPot(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TERRAPIN_BUCKET = DEF_REG.register("terrapin_bucket", () -> new ItemModFishBucket(AMEntityRegistry.TERRAPIN, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> COMB_JELLY_BUCKET = DEF_REG.register("comb_jelly_bucket", () -> new ItemModFishBucket(AMEntityRegistry.COMB_JELLY, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RAINBOW_JELLY = DEF_REG.register("rainbow_jelly", () -> new ItemRainbowJelly(new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> COSMIC_COD_BUCKET = DEF_REG.register("cosmic_cod_bucket", () -> new ItemCosmicCodBucket(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MUNGAL_SPORES = DEF_REG.register("mungal_spores", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BISON_FUR = DEF_REG.register("bison_fur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOST_TENTACLE = DEF_REG.register("lost_tentacle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SQUID_GRAPPLE = DEF_REG.register("squid_grapple", () -> new ItemSquidGrapple(new Item.Properties().durability(450)));
    public static final DeferredHolder<Item, Item> DEVILS_HOLE_PUPFISH_BUCKET = DEF_REG.register("devils_hole_pupfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.DEVILS_HOLE_PUPFISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PUPFISH_LOCATOR = DEF_REG.register("pupfish_locator", () -> new ItemEcholocator(new Item.Properties().durability(200), ItemEcholocator.EchoType.PUPFISH));
    public static final DeferredHolder<Item, Item> SMALL_CATFISH_BUCKET = DEF_REG.register("small_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEDIUM_CATFISH_BUCKET = DEF_REG.register("medium_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LARGE_CATFISH_BUCKET = DEF_REG.register("large_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RAW_CATFISH = DEF_REG.register("raw_catfish", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
    public static final DeferredHolder<Item, Item> COOKED_CATFISH = DEF_REG.register("cooked_catfish", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build())));
    public static final DeferredHolder<Item, Item> FLYING_FISH = DEF_REG.register("flying_fish", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build())));
    public static final DeferredHolder<Item, Item> FLYING_FISH_BOOTS = DEF_REG.register("flying_fish_boots", () -> new ItemModArmor(FLYING_FISH_MATERIAL, ArmorItem.Type.BOOTS));
    public static final DeferredHolder<Item, Item> FLYING_FISH_BUCKET = DEF_REG.register("flying_fish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.FLYING_FISH, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FISH_BONES = DEF_REG.register("fish_bones", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD_INVENTORY = DEF_REG.register("skelewag_sword_inventory", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD_HAND = DEF_REG.register("skelewag_sword_hand", () -> new ItemInventoryOnly(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD = DEF_REG.register("skelewag_sword", () -> new ItemSkelewagSword(new Item.Properties().stacksTo(1).durability(430)));
    public static final DeferredHolder<Item, Item> NOVELTY_HAT = DEF_REG.register("novelty_hat", () -> new ItemModArmor(NOVELTY_HAT_MATERIAL, ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> MUDSKIPPER_BUCKET = DEF_REG.register("mudskipper_bucket", () -> new ItemModFishBucket(AMEntityRegistry.MUDSKIPPER, Fluids.WATER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FARSEER_ARM = DEF_REG.register("farseer_arm", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SKREECHER_SOUL = DEF_REG.register("skreecher_soul", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> GHOSTLY_PICKAXE = DEF_REG.register("ghostly_pickaxe", () -> new ItemGhostlyPickaxe(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ELASTIC_TENDON = DEF_REG.register("elastic_tendon", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDON_WHIP = DEF_REG.register("tendon_whip", () -> new ItemTendonWhip(new Item.Properties()));
    public static final DeferredHolder<Item, Item> UNSETTLING_KIMONO = DEF_REG.register("unsettling_kimono", () -> new ItemModArmor(KIMONO_MATERIAL, ArmorItem.Type.CHESTPLATE));
    public static final DeferredHolder<Item, Item> STINK_BOTTLE = DEF_REG.register("stink_bottle", () -> new ItemStinkBottle(AMBlockRegistry.SKUNK_SPRAY, new Item.Properties().stacksTo(16)));

    public static final DeferredHolder<Item, Item> STINK_RAY_HAND = DEF_REG.register("stink_ray_hand", () -> new ItemInventoryOnly(new Item.Properties()));

    public static final DeferredHolder<Item, Item> STINK_RAY_INVENTORY = DEF_REG.register("stink_ray_inventory", () -> new ItemInventoryOnly(new Item.Properties()));

    public static final DeferredHolder<Item, Item> STINK_RAY_EMPTY_HAND = DEF_REG.register("stink_ray_empty_hand", () -> new ItemInventoryOnly(new Item.Properties()));

    public static final DeferredHolder<Item, Item> STINK_RAY_EMPTY_INVENTORY = DEF_REG.register("stink_ray_empty_inventory", () -> new ItemInventoryOnly(new Item.Properties()));

    public static final DeferredHolder<Item, Item> STINK_RAY = DEF_REG.register("stink_ray", () -> new ItemStinkRay(new Item.Properties().durability(5)));
    public static final DeferredHolder<Item, Item> BANANA_SLUG_SLIME = DEF_REG.register("banana_slug_slime", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOSQUITO_REPELLENT_STEW = DEF_REG.register("mosquito_repellent_stew", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).alwaysEdible().saturationModifier(0.3F).effect(() -> new MobEffectInstance(AMEffectRegistry.MOSQUITO_REPELLENT, 24000), 1.0F).usingConvertsTo(Items.BOWL).build()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRIOPS_BUCKET = DEF_REG.register("triops_bucket", () -> new ItemModFishBucket(AMEntityRegistry.TRIOPS, Fluids.WATER, new Item.Properties()));

    // Music discs - in 1.21+, use jukeboxPlayable component in item properties
    // The jukebox songs are data-driven and defined in data/alexsmobs/jukebox_song/
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_THIME = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("alexsmobs", "thime"));
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_DAZE = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("alexsmobs", "daze"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_THIME = DEF_REG.register("music_disc_thime", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(JUKEBOX_SONG_THIME)));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_DAZE = DEF_REG.register("music_disc_daze", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(JUKEBOX_SONG_DAZE)));

    public static void initSpawnEggs() {
        DEF_REG.register("spawn_egg_grizzly_bear", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GRIZZLY_BEAR.get())));
        DEF_REG.register("spawn_egg_roadrunner", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ROADRUNNER.get())));
        DEF_REG.register("spawn_egg_bone_serpent", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BONE_SERPENT.get())));
        DEF_REG.register("spawn_egg_gazelle", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GAZELLE.get())));
        DEF_REG.register("spawn_egg_crocodile", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CROCODILE.get())));
        DEF_REG.register("spawn_egg_fly", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FLY.get())));
        DEF_REG.register("spawn_egg_hummingbird", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.HUMMINGBIRD.get())));
        DEF_REG.register("spawn_egg_orca", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ORCA.get())));
        DEF_REG.register("spawn_egg_sunbird", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SUNBIRD.get())));
        DEF_REG.register("spawn_egg_gorilla", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GORILLA.get())));
        DEF_REG.register("spawn_egg_crimson_mosquito", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CRIMSON_MOSQUITO.get())));
        DEF_REG.register("spawn_egg_rattlesnake", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.RATTLESNAKE.get())));
        DEF_REG.register("spawn_egg_endergrade", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ENDERGRADE.get())));
        DEF_REG.register("spawn_egg_hammerhead_shark", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.HAMMERHEAD_SHARK.get())));
        DEF_REG.register("spawn_egg_lobster", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.LOBSTER.get())));
        DEF_REG.register("spawn_egg_komodo_dragon", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.KOMODO_DRAGON.get())));
        DEF_REG.register("spawn_egg_capuchin_monkey", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CAPUCHIN_MONKEY.get())));
        DEF_REG.register("spawn_egg_centipede", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CENTIPEDE_HEAD.get())));
        DEF_REG.register("spawn_egg_warped_toad", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.WARPED_TOAD.get())));
        DEF_REG.register("spawn_egg_moose", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MOOSE.get())));
        DEF_REG.register("spawn_egg_mimicube", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MIMICUBE.get())));
        DEF_REG.register("spawn_egg_raccoon", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.RACCOON.get())));
        DEF_REG.register("spawn_egg_blobfish", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BLOBFISH.get())));
        DEF_REG.register("spawn_egg_seal", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SEAL.get())));
        DEF_REG.register("spawn_egg_cockroach", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.COCKROACH.get())));
        DEF_REG.register("spawn_egg_shoebill", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SHOEBILL.get())));
        DEF_REG.register("spawn_egg_elephant", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ELEPHANT.get())));
        DEF_REG.register("spawn_egg_soul_vulture", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SOUL_VULTURE.get())));
        DEF_REG.register("spawn_egg_snow_leopard", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SNOW_LEOPARD.get())));
        DEF_REG.register("spawn_egg_spectre", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SPECTRE.get())));
        DEF_REG.register("spawn_egg_crow", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CROW.get())));
        DEF_REG.register("spawn_egg_alligator_snapping_turtle", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ALLIGATOR_SNAPPING_TURTLE.get())));
        DEF_REG.register("spawn_egg_mungus", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MUNGUS.get())));
        DEF_REG.register("spawn_egg_mantis_shrimp", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MANTIS_SHRIMP.get())));
        DEF_REG.register("spawn_egg_guster", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GUSTER.get())));
        DEF_REG.register("spawn_egg_warped_mosco", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.WARPED_MOSCO.get())));
        DEF_REG.register("spawn_egg_straddler", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.STRADDLER.get())));
        DEF_REG.register("spawn_egg_stradpole", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.STRADPOLE.get())));
        DEF_REG.register("spawn_egg_emu", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.EMU.get())));
        DEF_REG.register("spawn_egg_platypus", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.PLATYPUS.get())));
        DEF_REG.register("spawn_egg_dropbear", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.DROPBEAR.get())));
        DEF_REG.register("spawn_egg_tasmanian_devil", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TASMANIAN_DEVIL.get())));
        DEF_REG.register("spawn_egg_kangaroo", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.KANGAROO.get())));
        DEF_REG.register("spawn_egg_cachalot_whale", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CACHALOT_WHALE.get())));
        DEF_REG.register("spawn_egg_leafcutter_ant", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.LEAFCUTTER_ANT.get())));
        DEF_REG.register("spawn_egg_enderiophage", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ENDERIOPHAGE.get())));
        DEF_REG.register("spawn_egg_bald_eagle", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BALD_EAGLE.get())));
        DEF_REG.register("spawn_egg_tiger", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TIGER.get())));
        DEF_REG.register("spawn_egg_tarantula_hawk", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TARANTULA_HAWK.get())));
        DEF_REG.register("spawn_egg_void_worm", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.VOID_WORM.get())));
        DEF_REG.register("spawn_egg_frilled_shark", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FRILLED_SHARK.get())));
        DEF_REG.register("spawn_egg_mimic_octopus", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MIMIC_OCTOPUS.get())));
        DEF_REG.register("spawn_egg_seagull", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SEAGULL.get())));
        DEF_REG.register("spawn_egg_froststalker", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FROSTSTALKER.get())));
        DEF_REG.register("spawn_egg_tusklin", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TUSKLIN.get())));
        DEF_REG.register("spawn_egg_laviathan", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.LAVIATHAN.get())));
        DEF_REG.register("spawn_egg_cosmaw", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.COSMAW.get())));
        DEF_REG.register("spawn_egg_toucan", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TOUCAN.get())));
        DEF_REG.register("spawn_egg_maned_wolf", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MANED_WOLF.get())));
        DEF_REG.register("spawn_egg_anaconda", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ANACONDA.get())));
        DEF_REG.register("spawn_egg_anteater", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ANTEATER.get())));
        DEF_REG.register("spawn_egg_rocky_roller", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.ROCKY_ROLLER.get())));
        DEF_REG.register("spawn_egg_flutter", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FLUTTER.get())));
        DEF_REG.register("spawn_egg_gelada_monkey", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GELADA_MONKEY.get())));
        DEF_REG.register("spawn_egg_jerboa", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.JERBOA.get())));
        DEF_REG.register("spawn_egg_terrapin", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TERRAPIN.get())));
        DEF_REG.register("spawn_egg_comb_jelly", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.COMB_JELLY.get())));
        DEF_REG.register("spawn_egg_cosmic_cod", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.COSMIC_COD.get())));
        DEF_REG.register("spawn_egg_bunfungus", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BUNFUNGUS.get())));
        DEF_REG.register("spawn_egg_bison", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BISON.get())));
        DEF_REG.register("spawn_egg_giant_squid", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.GIANT_SQUID.get())));
        DEF_REG.register("spawn_egg_devils_hole_pupfish", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.DEVILS_HOLE_PUPFISH.get())));
        DEF_REG.register("spawn_egg_catfish", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CATFISH.get())));
        DEF_REG.register("spawn_egg_flying_fish", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FLYING_FISH.get())));
        DEF_REG.register("spawn_egg_skelewag", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SKELEWAG.get())));
        DEF_REG.register("spawn_egg_rain_frog", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.RAIN_FROG.get())));
        DEF_REG.register("spawn_egg_potoo", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.POTOO.get())));
        DEF_REG.register("spawn_egg_mudskipper", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MUDSKIPPER.get())));
        DEF_REG.register("spawn_egg_rhinoceros", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.RHINOCEROS.get())));
        DEF_REG.register("spawn_egg_sugar_glider", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SUGAR_GLIDER.get())));
        DEF_REG.register("spawn_egg_farseer", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.FARSEER.get())));
        DEF_REG.register("spawn_egg_skreecher", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SKREECHER.get())));
        DEF_REG.register("spawn_egg_underminer", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.UNDERMINER.get())));
        DEF_REG.register("spawn_egg_murmur", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.MURMUR.get())));
        DEF_REG.register("spawn_egg_skunk", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.SKUNK.get())));
        DEF_REG.register("spawn_egg_banana_slug", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BANANA_SLUG.get())));
        DEF_REG.register("spawn_egg_blue_jay", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.BLUE_JAY.get())));
        DEF_REG.register("spawn_egg_caiman", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.CAIMAN.get())));
        DEF_REG.register("spawn_egg_triops", () -> new SpawnEggItem(new Item.Properties().spawns(AMEntityRegistry.TRIOPS.get())));
        registerPatternItem("bear");
        registerPatternItem("australia_0");
        registerPatternItem("australia_1");
        registerPatternItem("new_mexico");
        registerPatternItem("brazil");
        for(int i = 0; i <= 10; i++){
            DEF_REG.register("dimensional_carver_shard_" + i, () -> new ItemInventoryOnly(new Item.Properties()));
        }
    }

    private static void registerPatternItem(String name) {
        TagKey<BannerPattern> bannerPatternTagKey = TagKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "pattern_for_" + name));
        DEF_REG.register("banner_pattern_" + name, () -> new BannerPatternItem(bannerPatternTagKey, (new Item.Properties()).stacksTo(1)));
    }

    public static void init() {
        CROCODILE_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(CROCODILE_SCUTE.get()));
        ROADRUNNER_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(ROADRUNNER_FEATHER.get()));
        CENTIPEDE_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(CENTIPEDE_LEG.get()));
        MOOSE_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(MOOSE_ANTLER.get()));
        RACCOON_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(RACCOON_TAIL.get()));
        SOMBRERO_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(Items.HAY_BLOCK));
        SPIKED_TURTLE_SHELL_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(SPIKED_SCUTE.get()));
        FEDORA_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(Items.LEATHER));
        EMU_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(EMU_FEATHER.get()));
        ROCKY_ARMOR_MATERIAL.setRepairMaterial(Ingredient.of(ROCKY_SHELL.get()));
        FLYING_FISH_MATERIAL.setRepairMaterial(Ingredient.of(FLYING_FISH.get()));
        NOVELTY_HAT_MATERIAL.setRepairMaterial(Ingredient.of(Items.BONE));
        KIMONO_MATERIAL.setRepairMaterial(Ingredient.of(ItemTags.WOOL));
        LecternBooks.BOOKS.put(ANIMAL_DICTIONARY.getId(), new LecternBooks.BookData(0X606B26, 0XFDF8ED));
    }

    public static void initDispenser(){
        DispenserBlock.registerBehavior(SHARK_TOOTH_ARROW.get(), new AMProjectileDispenseBehavior() {
            /**
             * Return the projectile entity spawned by this dispense behavior.
             */
            protected Projectile getProjectile(Level worldIn, Position position, ItemStack stackIn) {
                EntitySharkToothArrow entityarrow = new EntitySharkToothArrow(AMEntityRegistry.SHARK_TOOTH_ARROW.get(), position.x(), position.y(), position.z(), worldIn);
                entityarrow.pickup = EntitySharkToothArrow.Pickup.ALLOWED;
                return entityarrow;
            }
        });
        DispenserBlock.registerBehavior(ANCIENT_DART.get(), new AMProjectileDispenseBehavior() {
            protected Projectile getProjectile(Level worldIn, Position position, ItemStack stackIn) {
                EntityTossedItem tossedItem = new EntityTossedItem(worldIn, position.x(), position.y(), position.z());
                tossedItem.setDart(true);
                return tossedItem;
            }
        });
        DispenserBlock.registerBehavior(COCKROACH_OOTHECA.get(), new AMProjectileDispenseBehavior() {
            protected Projectile getProjectile(Level worldIn, Position position, ItemStack stackIn) {
                EntityCockroachEgg entityarrow = new EntityCockroachEgg(worldIn, position.x(), position.y(), position.z());
                return entityarrow;
            }
        });
        DispenserBlock.registerBehavior(EMU_EGG.get(), new AMProjectileDispenseBehavior() {
            protected Projectile getProjectile(Level worldIn, Position position, ItemStack stackIn) {
                EntityEmuEgg entityarrow = new EntityEmuEgg(worldIn, position.x(), position.y(), position.z());
                return entityarrow;
            }
        });
        DispenserBlock.registerBehavior(ENDERIOPHAGE_ROCKET.get(), new AMProjectileDispenseBehavior() {
            protected Projectile getProjectile(Level worldIn, Position position, ItemStack stackIn) {
                EntityEnderiophageRocket entityarrow = new EntityEnderiophageRocket(worldIn, position.x(), position.y(), position.z(), stackIn);
                return entityarrow;
            }
        });
        DispenseItemBehavior bucketDispenseBehavior = new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

            public ItemStack execute(BlockSource blockSource, ItemStack stack) {
                DispensibleContainerItem dispensiblecontaineritem = (DispensibleContainerItem)stack.getItem();
                BlockPos blockpos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                Level level = blockSource.level();
                if (dispensiblecontaineritem.emptyContents((Player)null, level, blockpos, (BlockHitResult)null)) {
                    dispensiblecontaineritem.checkExtraContent((Player)null, level, stack, blockpos);
                    return new ItemStack(Items.BUCKET);
                } else {
                    return this.defaultDispenseItemBehavior.dispense(blockSource, stack);
                }
            }
        };
        DispenserBlock.registerBehavior(LOBSTER_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(BLOBFISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(STRADPOLE_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(PLATYPUS_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(FRILLED_SHARK_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(MIMIC_OCTOPUS_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(TERRAPIN_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(COMB_JELLY_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(COSMIC_COD_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(DEVILS_HOLE_PUPFISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(SMALL_CATFISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(MEDIUM_CATFISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(LARGE_CATFISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(FLYING_FISH_BUCKET.get(), bucketDispenseBehavior);
        DispenserBlock.registerBehavior(MUDSKIPPER_BUCKET.get(), bucketDispenseBehavior);
        ComposterBlock.COMPOSTABLES.put(BANANA.get(), 0.65F);
        ComposterBlock.COMPOSTABLES.put(AMBlockRegistry.BANANA_PEEL.get().asItem(), 1F);
        ComposterBlock.COMPOSTABLES.put(ACACIA_BLOSSOM.get(), 0.65F);
        ComposterBlock.COMPOSTABLES.put(GONGYLIDIA.get(), 0.9F);
    }

}

