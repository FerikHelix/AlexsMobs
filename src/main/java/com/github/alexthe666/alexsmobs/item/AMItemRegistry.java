package com.github.alexthe666.alexsmobs.item;

import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import net.minecraft.world.item.equipment.ArmorType;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import com.github.alexthe666.citadel.server.block.LecternBooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import java.util.List;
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

    // 26.4: Item.Properties must carry the registry id before the Item is
    // constructed (Item.<init> resolves its description id from it).
    private static final ThreadLocal<Identifier> REGISTERING_ITEM_ID = new ThreadLocal<>();

    public static Item.Properties itemProps(String name, Item.Properties properties) {
        return properties.setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(AlexsMobs.MODID, name)));
    }

    public static Item.Properties itemProps(Item.Properties properties) {
        Identifier id = REGISTERING_ITEM_ID.get();
        if (id != null) {
            properties.setId(ResourceKey.create(Registries.ITEM, id));
        }
        return properties;
    }

    public static <T> T withItemId(String name, java.util.function.Supplier<T> supplier) {
        REGISTERING_ITEM_ID.set(Identifier.fromNamespaceAndPath(AlexsMobs.MODID, name));
        try {
            return supplier.get();
        } finally {
            REGISTERING_ITEM_ID.remove();
        }
    }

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

    public static final ResourceKey<List<DispenseBehavior>> DISPENSE_ANCIENT_DART = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "ancient_dart"));
    public static final ResourceKey<List<DispenseBehavior>> DISPENSE_COCKROACH_OOTHECA = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "cockroach_ootheca"));
    public static final ResourceKey<List<DispenseBehavior>> DISPENSE_EMU_EGG = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "emu_egg"));
    public static final ResourceKey<List<DispenseBehavior>> DISPENSE_ENDERIOPHAGE_ROCKET = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "enderiophage_rocket"));
    public static final ResourceKey<ContextIntProvider> COMPOSTABLE_GONGYLIDIA = ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "compostable/gongylidia"));

    static{
        initSpawnEggs();
    }

    public static final DeferredHolder<Item, Item> TAB_ICON = DEF_REG.register("tab_icon", () -> new ItemTabIcon(itemProps("tab_icon", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ANIMAL_DICTIONARY = DEF_REG.register("animal_dictionary", () -> new ItemAnimalDictionary(itemProps("animal_dictionary", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> BEAR_FUR = DEF_REG.register("bear_fur", () -> new Item(itemProps("bear_fur", new Item.Properties())));
    public static final DeferredHolder<Item, Item> BEAR_DUST = DEF_REG.register("bear_dust", () -> new ItemBearDust(itemProps("bear_dust", new Item.Properties()).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> ROADRUNNER_FEATHER = DEF_REG.register("roadrunner_feather", () -> new Item(itemProps("roadrunner_feather", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ROADDRUNNER_BOOTS = DEF_REG.register("roadrunner_boots", () -> withItemId("roadrunner_boots", () -> new ItemModArmor(ROADRUNNER_ARMOR_MATERIAL, ArmorType.BOOTS)));
    public static final DeferredHolder<Item, Item> LAVA_BOTTLE = DEF_REG.register("lava_bottle", () -> new Item(itemProps("lava_bottle", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> BONE_SERPENT_TOOTH = DEF_REG.register("bone_serpent_tooth", () -> new Item(itemProps("bone_serpent_tooth", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> GAZELLE_HORN = DEF_REG.register("gazelle_horn", () -> new Item(itemProps("gazelle_horn", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> CROCODILE_SCUTE = DEF_REG.register("crocodile_scute", () -> new Item(itemProps("crocodile_scute", new Item.Properties())));
    public static final DeferredHolder<Item, Item> CROCODILE_CHESTPLATE = DEF_REG.register("crocodile_chestplate", () -> withItemId("crocodile_chestplate", () -> new ItemModArmor(CROCODILE_ARMOR_MATERIAL, ArmorType.CHESTPLATE)));
    public static final DeferredHolder<Item, Item> MAGGOT = DEF_REG.register("maggot", () -> new Item(itemProps("maggot", new Item.Properties()).food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> BANANA = DEF_REG.register("banana", () -> new Item(itemProps("banana", new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)).food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build())));
    public static final DeferredHolder<Item, Item> ANCIENT_DART = DEF_REG.register("ancient_dart", () -> new Item(itemProps("ancient_dart", new Item.Properties().dispensed(DISPENSE_ANCIENT_DART)).stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> HALO = DEF_REG.register("halo", () -> new ItemInventoryOnly(itemProps("halo", new Item.Properties())));
    public static final DeferredHolder<Item, Item> BLOOD_SAC = DEF_REG.register("blood_sac", () -> new Item(itemProps("blood_sac", new Item.Properties())));

    public static final DeferredHolder<Item, Item> MOSQUITO_PROBOSCIS = DEF_REG.register("mosquito_proboscis", () -> new Item(itemProps("mosquito_proboscis", new Item.Properties())));
    public static final DeferredHolder<Item, Item> BLOOD_SPRAYER = DEF_REG.register("blood_sprayer", () -> new ItemBloodSprayer(itemProps("blood_sprayer", new Item.Properties()).durability(100)));
    public static final DeferredHolder<Item, Item> RATTLESNAKE_RATTLE = DEF_REG.register("rattlesnake_rattle", () -> new Item(itemProps("rattlesnake_rattle", new Item.Properties())));
    public static final DeferredHolder<Item, Item> CHORUS_ON_A_STICK = DEF_REG.register("chorus_on_a_stick", () -> new ItemChorusOnAStick(itemProps("chorus_on_a_stick", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> SHARK_TOOTH = DEF_REG.register("shark_tooth", () -> new Item(itemProps("shark_tooth", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SHARK_TOOTH_ARROW = DEF_REG.register("shark_tooth_arrow", () -> new ItemModArrow(itemProps("shark_tooth_arrow", new Item.Properties().dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE))));
    public static final DeferredHolder<Item, Item> LOBSTER_TAIL = DEF_REG.register("lobster_tail", () -> new Item(itemProps("lobster_tail", new Item.Properties()).food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build())));
    public static final DeferredHolder<Item, Item> COOKED_LOBSTER_TAIL = DEF_REG.register("cooked_lobster_tail", () -> new Item(itemProps("cooked_lobster_tail", new Item.Properties()).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.65F).build())));
    public static final DeferredHolder<Item, Item> LOBSTER_BUCKET = DEF_REG.register("lobster_bucket", () -> new ItemModFishBucket(AMEntityRegistry.LOBSTER, Fluids.WATER, itemProps("lobster_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> KOMODO_SPIT = DEF_REG.register("komodo_spit", () -> new Item(itemProps("komodo_spit", new Item.Properties())));
    public static final DeferredHolder<Item, Item> KOMODO_SPIT_BOTTLE = DEF_REG.register("komodo_spit_bottle", () -> new Item(itemProps("komodo_spit_bottle", new Item.Properties())));
    public static final DeferredHolder<Item, Item> POISON_BOTTLE = DEF_REG.register("poison_bottle", () -> new Item(itemProps("poison_bottle", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SOPA_DE_MACACO = DEF_REG.register("sopa_de_macaco", () -> new Item(itemProps("sopa_de_macaco", new Item.Properties()).food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).build()).usingConvertsTo(Items.BOWL).stacksTo(1)));
    public static final DeferredHolder<Item, Item> CENTIPEDE_LEG = DEF_REG.register("centipede_leg", () -> new Item(itemProps("centipede_leg", new Item.Properties())));
    public static final DeferredHolder<Item, Item> CENTIPEDE_LEGGINGS = DEF_REG.register("centipede_leggings", () -> withItemId("centipede_leggings", () -> new ItemModArmor(CENTIPEDE_ARMOR_MATERIAL, ArmorType.LEGGINGS)));
    public static final DeferredHolder<Item, Item> MOSQUITO_LARVA = DEF_REG.register("mosquito_larva", () -> new Item(itemProps("mosquito_larva", new Item.Properties())));
    public static final DeferredHolder<Item, Item> MOOSE_ANTLER = DEF_REG.register("moose_antler", () -> new Item(itemProps("moose_antler", new Item.Properties())));
    public static final DeferredHolder<Item, Item> MOOSE_HEADGEAR = DEF_REG.register("moose_headgear", () -> withItemId("moose_headgear", () -> new ItemModArmor(MOOSE_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> MOOSE_RIBS = DEF_REG.register("moose_ribs", () -> new Item(itemProps("moose_ribs", new Item.Properties()).food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build())));
    public static final DeferredHolder<Item, Item> COOKED_MOOSE_RIBS = DEF_REG.register("cooked_moose_ribs", () -> new Item(itemProps("cooked_moose_ribs", new Item.Properties()).food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.85F).build())));
    public static final DeferredHolder<Item, Item> MIMICREAM = DEF_REG.register("mimicream", () -> new Item(itemProps("mimicream", new Item.Properties())));
    public static final DeferredHolder<Item, Item> RACCOON_TAIL = DEF_REG.register("raccoon_tail", () -> new Item(itemProps("raccoon_tail", new Item.Properties())));
    public static final DeferredHolder<Item, Item> FRONTIER_CAP = DEF_REG.register("frontier_cap", () -> withItemId("frontier_cap", () -> new ItemModArmor(RACCOON_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> BLOBFISH = DEF_REG.register("blobfish", () -> new Item(itemProps("blobfish", new Item.Properties()).food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build(), Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 120, 0), 1F)).build())));
    public static final DeferredHolder<Item, Item> BLOBFISH_BUCKET = DEF_REG.register("blobfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.BLOBFISH, Fluids.WATER, itemProps("blobfish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> FISH_OIL = DEF_REG.register("fish_oil", () -> new ItemFishOil(itemProps("fish_oil", new Item.Properties()).craftRemainder(Items.GLASS_BOTTLE).food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> MARACA = DEF_REG.register("maraca", () -> new ItemMaraca(itemProps("maraca", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SOMBRERO = DEF_REG.register("sombrero", () -> withItemId("sombrero", () -> new ItemModArmor(SOMBRERO_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> COCKROACH_WING_FRAGMENT = DEF_REG.register("cockroach_wing_fragment", () -> new Item(itemProps("cockroach_wing_fragment", new Item.Properties())));
    public static final DeferredHolder<Item, Item> COCKROACH_WING = DEF_REG.register("cockroach_wing", () -> new Item(itemProps("cockroach_wing", new Item.Properties())));
    public static final DeferredHolder<Item, Item> COCKROACH_OOTHECA = DEF_REG.register("cockroach_ootheca", () -> new ItemAnimalEgg(itemProps("cockroach_ootheca", new Item.Properties().dispensed(DISPENSE_COCKROACH_OOTHECA))));
    public static final DeferredHolder<Item, Item> ACACIA_BLOSSOM = DEF_REG.register("acacia_blossom", () -> new Item(itemProps("acacia_blossom", new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))));
    public static final DeferredHolder<Item, Item> SOUL_HEART = DEF_REG.register("soul_heart", () -> new Item(itemProps("soul_heart", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SPIKED_SCUTE = DEF_REG.register("spiked_scute", () -> new Item(itemProps("spiked_scute", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SPIKED_TURTLE_SHELL = DEF_REG.register("spiked_turtle_shell", () -> withItemId("spiked_turtle_shell", () -> new ItemModArmor(SPIKED_TURTLE_SHELL_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> SHRIMP_FRIED_RICE = DEF_REG.register("shrimp_fried_rice", () -> new Item(itemProps("shrimp_fried_rice", new Item.Properties()).food(new FoodProperties.Builder().nutrition(12).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> GUSTER_EYE = DEF_REG.register("guster_eye", () -> new Item(itemProps("guster_eye", new Item.Properties())));
    public static final DeferredHolder<Item, Item> POCKET_SAND = DEF_REG.register("pocket_sand", () -> new ItemPocketSand(itemProps("pocket_sand", new Item.Properties()).durability(220)));
    public static final DeferredHolder<Item, Item> WARPED_MUSCLE = DEF_REG.register("warped_muscle", () -> new Item(itemProps("warped_muscle", new Item.Properties())));
    public static final DeferredHolder<Item, Item> HEMOLYMPH_SAC = DEF_REG.register("hemolymph_sac", () -> new Item(itemProps("hemolymph_sac", new Item.Properties())));
    public static final DeferredHolder<Item, Item> HEMOLYMPH_BLASTER = DEF_REG.register("hemolymph_blaster", () -> new ItemHemolymphBlaster(itemProps("hemolymph_blaster", new Item.Properties()).durability(150)));
    public static final DeferredHolder<Item, Item> WARPED_MIXTURE = DEF_REG.register("warped_mixture", () -> new Item(itemProps("warped_mixture", new Item.Properties()).rarity(Rarity.RARE).stacksTo(1).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredHolder<Item, Item> STRADDLITE = DEF_REG.register("straddlite", () -> new Item(itemProps("straddlite", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> STRADPOLE_BUCKET = DEF_REG.register("stradpole_bucket", () -> new ItemModFishBucket(AMEntityRegistry.STRADPOLE, Fluids.LAVA, itemProps("stradpole_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> STRADDLEBOARD = DEF_REG.register("straddleboard", () -> new ItemStraddleboard(itemProps("straddleboard", new Item.Properties()).fireResistant().durability(220)));
    public static final DeferredHolder<Item, Item> EMU_EGG = DEF_REG.register("emu_egg", () -> new ItemAnimalEgg(itemProps("emu_egg", new Item.Properties().dispensed(DISPENSE_EMU_EGG)).stacksTo(8)));
    public static final DeferredHolder<Item, Item> BOILED_EMU_EGG = DEF_REG.register("boiled_emu_egg", () -> new Item(itemProps("boiled_emu_egg", new Item.Properties()).food(new FoodProperties.Builder().nutrition(4).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> EMU_FEATHER = DEF_REG.register("emu_feather", () -> new Item(itemProps("emu_feather", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> EMU_LEGGINGS = DEF_REG.register("emu_leggings", () -> withItemId("emu_leggings", () -> new ItemModArmor(EMU_ARMOR_MATERIAL, ArmorType.LEGGINGS)));
    public static final DeferredHolder<Item, Item> PLATYPUS_BUCKET = DEF_REG.register("platypus_bucket", () -> new ItemModFishBucket(AMEntityRegistry.PLATYPUS, Fluids.WATER, itemProps("platypus_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> FEDORA = DEF_REG.register("fedora", () -> withItemId("fedora", () -> new ItemModArmor(FEDORA_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> DROPBEAR_CLAW = DEF_REG.register("dropbear_claw", () -> new Item(itemProps("dropbear_claw", new Item.Properties())));
    public static final DeferredHolder<Item, Item> KANGAROO_MEAT = DEF_REG.register("kangaroo_meat", () -> new Item(itemProps("kangaroo_meat", new Item.Properties()).food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).build())));
    public static final DeferredHolder<Item, Item> COOKED_KANGAROO_MEAT = DEF_REG.register("cooked_kangaroo_meat", () -> new Item(itemProps("cooked_kangaroo_meat", new Item.Properties()).food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.85F).build())));
    public static final DeferredHolder<Item, Item> KANGAROO_HIDE = DEF_REG.register("kangaroo_hide", () -> new Item(itemProps("kangaroo_hide", new Item.Properties())));
    public static final DeferredHolder<Item, Item> KANGAROO_BURGER = DEF_REG.register("kangaroo_burger", () -> new Item(itemProps("kangaroo_burger", new Item.Properties()).food(new FoodProperties.Builder().nutrition(12).saturationModifier(1F).build())));
    public static final DeferredHolder<Item, Item> AMBERGRIS = DEF_REG.register("ambergris", () -> new ItemFuel(itemProps("ambergris", new Item.Properties()), 12800));
    public static final DeferredHolder<Item, Item> CACHALOT_WHALE_TOOTH = DEF_REG.register("cachalot_whale_tooth", () -> new Item(itemProps("cachalot_whale_tooth", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ECHOLOCATOR = DEF_REG.register("echolocator", () -> new ItemEcholocator(itemProps("echolocator", new Item.Properties()).durability(100), ItemEcholocator.EchoType.ECHOLOCATION));
    public static final DeferredHolder<Item, Item> ENDOLOCATOR = DEF_REG.register("endolocator", () -> new ItemEcholocator(itemProps("endolocator", new Item.Properties()).durability(25), ItemEcholocator.EchoType.ENDER));
    public static final DeferredHolder<Item, Item> GONGYLIDIA = DEF_REG.register("gongylidia", () -> new Item(itemProps("gongylidia", new Item.Properties().compostable(COMPOSTABLE_GONGYLIDIA)).food(new FoodProperties.Builder().nutrition(3).saturationModifier(1.2F).build())));
    public static final DeferredHolder<Item, Item> LEAFCUTTER_ANT_PUPA = DEF_REG.register("leafcutter_ant_pupa", () -> new ItemLeafcutterPupa(itemProps("leafcutter_ant_pupa", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ENDERIOPHAGE_ROCKET = DEF_REG.register("enderiophage_rocket", () -> new ItemEnderiophageRocket(itemProps("enderiophage_rocket", new Item.Properties().dispensed(DISPENSE_ENDERIOPHAGE_ROCKET))));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE_INVENTORY = DEF_REG.register("falconry_glove_inventory", () -> new ItemInventoryOnly(itemProps("falconry_glove_inventory", new Item.Properties())));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE_HAND = DEF_REG.register("falconry_glove_hand", () -> new ItemInventoryOnly(itemProps("falconry_glove_hand", new Item.Properties())));
    public static final DeferredHolder<Item, Item> FALCONRY_GLOVE = DEF_REG.register("falconry_glove", () -> new ItemFalconryGlove(itemProps("falconry_glove", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> FALCONRY_HOOD = DEF_REG.register("falconry_hood", () -> new Item(itemProps("falconry_hood", new Item.Properties())));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_WING_FRAGMENT = DEF_REG.register("tarantula_hawk_wing_fragment", () -> new Item(itemProps("tarantula_hawk_wing_fragment", new Item.Properties())));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_WING = DEF_REG.register("tarantula_hawk_wing", () -> new Item(itemProps("tarantula_hawk_wing", new Item.Properties())));
    public static final DeferredHolder<Item, Item> TARANTULA_HAWK_ELYTRA = DEF_REG.register("tarantula_hawk_elytra", () -> new ItemTarantulaHawkElytra(itemProps("tarantula_hawk_elytra", new Item.Properties()).durability(800).rarity(Rarity.UNCOMMON), TARANTULA_HAWK_ELYTRA_MATERIAL.getMaterial()));
    public static final DeferredHolder<Item, Item> MYSTERIOUS_WORM = DEF_REG.register("mysterious_worm", () -> new ItemMysteriousWorm(itemProps("mysterious_worm", new Item.Properties()).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> VOID_WORM_MANDIBLE = DEF_REG.register("void_worm_mandible", () -> new Item(itemProps("void_worm_mandible", new Item.Properties())));
    public static final DeferredHolder<Item, Item> VOID_WORM_EYE = DEF_REG.register("void_worm_eye", () -> new Item(itemProps("void_worm_eye", new Item.Properties()).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> DIMENSIONAL_CARVER = DEF_REG.register("dimensional_carver", () -> new ItemDimensionalCarver(itemProps("dimensional_carver", new Item.Properties()).durability(20).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> SHATTERED_DIMENSIONAL_CARVER = DEF_REG.register("shattered_dimensional_carver", () -> new ItemShatteredDimensionalCarver(itemProps("shattered_dimensional_carver", new Item.Properties()).durability(4).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SERRATED_SHARK_TOOTH = DEF_REG.register("serrated_shark_tooth", () -> new Item(itemProps("serrated_shark_tooth", new Item.Properties())));
    public static final DeferredHolder<Item, Item> FRILLED_SHARK_BUCKET = DEF_REG.register("frilled_shark_bucket", () -> new ItemModFishBucket(AMEntityRegistry.FRILLED_SHARK, Fluids.WATER, itemProps("frilled_shark_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> SHIELD_OF_THE_DEEP = DEF_REG.register("shield_of_the_deep", () -> new ItemShieldOfTheDeep(itemProps("shield_of_the_deep", new Item.Properties()).durability(400).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> MIMIC_OCTOPUS_BUCKET = DEF_REG.register("mimic_octopus_bucket", () -> new ItemModFishBucket(AMEntityRegistry.MIMIC_OCTOPUS, Fluids.WATER, itemProps("mimic_octopus_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> FROSTSTALKER_HORN = DEF_REG.register("froststalker_horn", () -> new Item(itemProps("froststalker_horn", new Item.Properties())));
    public static final DeferredHolder<Item, Item> FROSTSTALKER_HELMET = DEF_REG.register("froststalker_helmet", () -> withItemId("froststalker_helmet", () -> new ItemModArmor(FROSTSTALKER_ARMOR_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> PIGSHOES = DEF_REG.register("pigshoes", () -> new ItemPigshoes(itemProps("pigshoes", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> STRADDLE_HELMET = DEF_REG.register("straddle_helmet", () -> new Item(itemProps("straddle_helmet", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> STRADDLE_SADDLE = DEF_REG.register("straddle_saddle", () -> new Item(itemProps("straddle_saddle", new Item.Properties()).fireResistant()));
    public static final DeferredHolder<Item, Item> COSMIC_COD = DEF_REG.register("cosmic_cod", () -> new Item(itemProps("cosmic_cod", new Item.Properties()).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.3F).build(), Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(AMEffectRegistry.ENDER_FLU, 12000), 0.15F)).build())));
    public static final DeferredHolder<Item, Item> SHED_SNAKE_SKIN = DEF_REG.register("shed_snake_skin", () -> new Item(itemProps("shed_snake_skin", new Item.Properties())));
    public static final DeferredHolder<Item, Item> VINE_LASSO_INVENTORY = DEF_REG.register("vine_lasso_inventory", () -> new ItemInventoryOnly(itemProps("vine_lasso_inventory", new Item.Properties())));
    public static final DeferredHolder<Item, Item> VINE_LASSO_HAND = DEF_REG.register("vine_lasso_hand", () -> new ItemInventoryOnly(itemProps("vine_lasso_hand", new Item.Properties())));
    public static final DeferredHolder<Item, Item> VINE_LASSO = DEF_REG.register("vine_lasso", () -> new ItemVineLasso(itemProps("vine_lasso", new Item.Properties()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> ROCKY_SHELL = DEF_REG.register("rocky_shell", () -> new Item(itemProps("rocky_shell", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ROCKY_CHESTPLATE = DEF_REG.register("rocky_chestplate", () -> withItemId("rocky_chestplate", () -> new ItemModArmor(ROCKY_ARMOR_MATERIAL, ArmorType.CHESTPLATE)));
    public static final DeferredHolder<Item, Item> POTTED_FLUTTER = DEF_REG.register("potted_flutter", () -> new ItemFlutterPot(itemProps("potted_flutter", new Item.Properties())));
    public static final DeferredHolder<Item, Item> TERRAPIN_BUCKET = DEF_REG.register("terrapin_bucket", () -> new ItemModFishBucket(AMEntityRegistry.TERRAPIN, Fluids.WATER, itemProps("terrapin_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> COMB_JELLY_BUCKET = DEF_REG.register("comb_jelly_bucket", () -> new ItemModFishBucket(AMEntityRegistry.COMB_JELLY, Fluids.WATER, itemProps("comb_jelly_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> RAINBOW_JELLY = DEF_REG.register("rainbow_jelly", () -> new ItemRainbowJelly(itemProps("rainbow_jelly", new Item.Properties()).food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build())));
    public static final DeferredHolder<Item, Item> COSMIC_COD_BUCKET = DEF_REG.register("cosmic_cod_bucket", () -> new ItemCosmicCodBucket(itemProps("cosmic_cod_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> MUNGAL_SPORES = DEF_REG.register("mungal_spores", () -> new Item(itemProps("mungal_spores", new Item.Properties())));
    public static final DeferredHolder<Item, Item> BISON_FUR = DEF_REG.register("bison_fur", () -> new Item(itemProps("bison_fur", new Item.Properties())));
    public static final DeferredHolder<Item, Item> LOST_TENTACLE = DEF_REG.register("lost_tentacle", () -> new Item(itemProps("lost_tentacle", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SQUID_GRAPPLE = DEF_REG.register("squid_grapple", () -> new ItemSquidGrapple(itemProps("squid_grapple", new Item.Properties()).durability(450)));
    public static final DeferredHolder<Item, Item> DEVILS_HOLE_PUPFISH_BUCKET = DEF_REG.register("devils_hole_pupfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.DEVILS_HOLE_PUPFISH, Fluids.WATER, itemProps("devils_hole_pupfish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> PUPFISH_LOCATOR = DEF_REG.register("pupfish_locator", () -> new ItemEcholocator(itemProps("pupfish_locator", new Item.Properties()).durability(200), ItemEcholocator.EchoType.PUPFISH));
    public static final DeferredHolder<Item, Item> SMALL_CATFISH_BUCKET = DEF_REG.register("small_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, itemProps("small_catfish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> MEDIUM_CATFISH_BUCKET = DEF_REG.register("medium_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, itemProps("medium_catfish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> LARGE_CATFISH_BUCKET = DEF_REG.register("large_catfish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.CATFISH, Fluids.WATER, itemProps("large_catfish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> RAW_CATFISH = DEF_REG.register("raw_catfish", () -> new Item(itemProps("raw_catfish", new Item.Properties()).food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
    public static final DeferredHolder<Item, Item> COOKED_CATFISH = DEF_REG.register("cooked_catfish", () -> new Item(itemProps("cooked_catfish", new Item.Properties()).food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build())));
    public static final DeferredHolder<Item, Item> FLYING_FISH = DEF_REG.register("flying_fish", () -> new Item(itemProps("flying_fish", new Item.Properties()).food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build())));
    public static final DeferredHolder<Item, Item> FLYING_FISH_BOOTS = DEF_REG.register("flying_fish_boots", () -> withItemId("flying_fish_boots", () -> new ItemModArmor(FLYING_FISH_MATERIAL, ArmorType.BOOTS)));
    public static final DeferredHolder<Item, Item> FLYING_FISH_BUCKET = DEF_REG.register("flying_fish_bucket", () -> new ItemModFishBucket(AMEntityRegistry.FLYING_FISH, Fluids.WATER, itemProps("flying_fish_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> FISH_BONES = DEF_REG.register("fish_bones", () -> new Item(itemProps("fish_bones", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD_INVENTORY = DEF_REG.register("skelewag_sword_inventory", () -> new ItemInventoryOnly(itemProps("skelewag_sword_inventory", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD_HAND = DEF_REG.register("skelewag_sword_hand", () -> new ItemInventoryOnly(itemProps("skelewag_sword_hand", new Item.Properties())));
    public static final DeferredHolder<Item, Item> SKELEWAG_SWORD = DEF_REG.register("skelewag_sword", () -> new ItemSkelewagSword(itemProps("skelewag_sword", new Item.Properties()).stacksTo(1).durability(430)));
    public static final DeferredHolder<Item, Item> NOVELTY_HAT = DEF_REG.register("novelty_hat", () -> withItemId("novelty_hat", () -> new ItemModArmor(NOVELTY_HAT_MATERIAL, ArmorType.HELMET)));
    public static final DeferredHolder<Item, Item> MUDSKIPPER_BUCKET = DEF_REG.register("mudskipper_bucket", () -> new ItemModFishBucket(AMEntityRegistry.MUDSKIPPER, Fluids.WATER, itemProps("mudskipper_bucket", new Item.Properties().dispensed(DispenseBehaviorIds.FILLED_BUCKET))));
    public static final DeferredHolder<Item, Item> FARSEER_ARM = DEF_REG.register("farseer_arm", () -> new Item(itemProps("farseer_arm", new Item.Properties()).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SKREECHER_SOUL = DEF_REG.register("skreecher_soul", () -> new Item(itemProps("skreecher_soul", new Item.Properties())));
    public static final DeferredHolder<Item, Item> GHOSTLY_PICKAXE = DEF_REG.register("ghostly_pickaxe", () -> new ItemGhostlyPickaxe(itemProps("ghostly_pickaxe", new Item.Properties())));
    public static final DeferredHolder<Item, Item> ELASTIC_TENDON = DEF_REG.register("elastic_tendon", () -> new Item(itemProps("elastic_tendon", new Item.Properties())));
    public static final DeferredHolder<Item, Item> TENDON_WHIP = DEF_REG.register("tendon_whip", () -> new ItemTendonWhip(itemProps("tendon_whip", new Item.Properties())));
    public static final DeferredHolder<Item, Item> UNSETTLING_KIMONO = DEF_REG.register("unsettling_kimono", () -> withItemId("unsettling_kimono", () -> new ItemModArmor(KIMONO_MATERIAL, ArmorType.CHESTPLATE)));
    public static final DeferredHolder<Item, Item> STINK_BOTTLE = DEF_REG.register("stink_bottle", () -> new ItemStinkBottle(AMBlockRegistry.SKUNK_SPRAY, itemProps("stink_bottle", new Item.Properties()).stacksTo(16)));

    public static final DeferredHolder<Item, Item> STINK_RAY_HAND = DEF_REG.register("stink_ray_hand", () -> new ItemInventoryOnly(itemProps("stink_ray_hand", new Item.Properties())));

    public static final DeferredHolder<Item, Item> STINK_RAY_INVENTORY = DEF_REG.register("stink_ray_inventory", () -> new ItemInventoryOnly(itemProps("stink_ray_inventory", new Item.Properties())));

    public static final DeferredHolder<Item, Item> STINK_RAY_EMPTY_HAND = DEF_REG.register("stink_ray_empty_hand", () -> new ItemInventoryOnly(itemProps("stink_ray_empty_hand", new Item.Properties())));

    public static final DeferredHolder<Item, Item> STINK_RAY_EMPTY_INVENTORY = DEF_REG.register("stink_ray_empty_inventory", () -> new ItemInventoryOnly(itemProps("stink_ray_empty_inventory", new Item.Properties())));

    public static final DeferredHolder<Item, Item> STINK_RAY = DEF_REG.register("stink_ray", () -> new ItemStinkRay(itemProps("stink_ray", new Item.Properties()).durability(5)));
    public static final DeferredHolder<Item, Item> BANANA_SLUG_SLIME = DEF_REG.register("banana_slug_slime", () -> new Item(itemProps("banana_slug_slime", new Item.Properties())));
    public static final DeferredHolder<Item, Item> MOSQUITO_REPELLENT_STEW = DEF_REG.register("mosquito_repellent_stew", () -> new Item(itemProps("mosquito_repellent_stew", new Item.Properties()).food(new FoodProperties.Builder().nutrition(4).alwaysEdible().saturationModifier(0.3F).build(), Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(AMEffectRegistry.MOSQUITO_REPELLENT, 24000), 1.0F)).build()).usingConvertsTo(Items.BOWL).stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRIOPS_BUCKET = DEF_REG.register("triops_bucket", () -> new ItemModFishBucket(AMEntityRegistry.TRIOPS, Fluids.WATER, itemProps("triops_bucket", new Item.Properties())));

    // Music discs - in 1.21+, use jukeboxPlayable component in item properties
    // The jukebox songs are data-driven and defined in data/alexsmobs/jukebox_song/
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_THIME = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("alexsmobs", "thime"));
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_DAZE = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath("alexsmobs", "daze"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_THIME = DEF_REG.register("music_disc_thime", () -> new Item(itemProps("music_disc_thime", new Item.Properties()).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(JUKEBOX_SONG_THIME)));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_DAZE = DEF_REG.register("music_disc_daze", () -> new Item(itemProps("music_disc_daze", new Item.Properties()).stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(JUKEBOX_SONG_DAZE)));

    public static void initSpawnEggs() {
        DEF_REG.register("spawn_egg_grizzly_bear", () -> new SpawnEggItem(itemProps("spawn_egg_grizzly_bear", new Item.Properties()).spawns(AMEntityRegistry.GRIZZLY_BEAR.get())));
        DEF_REG.register("spawn_egg_roadrunner", () -> new SpawnEggItem(itemProps("spawn_egg_roadrunner", new Item.Properties()).spawns(AMEntityRegistry.ROADRUNNER.get())));
        DEF_REG.register("spawn_egg_bone_serpent", () -> new SpawnEggItem(itemProps("spawn_egg_bone_serpent", new Item.Properties()).spawns(AMEntityRegistry.BONE_SERPENT.get())));
        DEF_REG.register("spawn_egg_gazelle", () -> new SpawnEggItem(itemProps("spawn_egg_gazelle", new Item.Properties()).spawns(AMEntityRegistry.GAZELLE.get())));
        DEF_REG.register("spawn_egg_crocodile", () -> new SpawnEggItem(itemProps("spawn_egg_crocodile", new Item.Properties()).spawns(AMEntityRegistry.CROCODILE.get())));
        DEF_REG.register("spawn_egg_fly", () -> new SpawnEggItem(itemProps("spawn_egg_fly", new Item.Properties()).spawns(AMEntityRegistry.FLY.get())));
        DEF_REG.register("spawn_egg_hummingbird", () -> new SpawnEggItem(itemProps("spawn_egg_hummingbird", new Item.Properties()).spawns(AMEntityRegistry.HUMMINGBIRD.get())));
        DEF_REG.register("spawn_egg_orca", () -> new SpawnEggItem(itemProps("spawn_egg_orca", new Item.Properties()).spawns(AMEntityRegistry.ORCA.get())));
        DEF_REG.register("spawn_egg_sunbird", () -> new SpawnEggItem(itemProps("spawn_egg_sunbird", new Item.Properties()).spawns(AMEntityRegistry.SUNBIRD.get())));
        DEF_REG.register("spawn_egg_gorilla", () -> new SpawnEggItem(itemProps("spawn_egg_gorilla", new Item.Properties()).spawns(AMEntityRegistry.GORILLA.get())));
        DEF_REG.register("spawn_egg_crimson_mosquito", () -> new SpawnEggItem(itemProps("spawn_egg_crimson_mosquito", new Item.Properties()).spawns(AMEntityRegistry.CRIMSON_MOSQUITO.get())));
        DEF_REG.register("spawn_egg_rattlesnake", () -> new SpawnEggItem(itemProps("spawn_egg_rattlesnake", new Item.Properties()).spawns(AMEntityRegistry.RATTLESNAKE.get())));
        DEF_REG.register("spawn_egg_endergrade", () -> new SpawnEggItem(itemProps("spawn_egg_endergrade", new Item.Properties()).spawns(AMEntityRegistry.ENDERGRADE.get())));
        DEF_REG.register("spawn_egg_hammerhead_shark", () -> new SpawnEggItem(itemProps("spawn_egg_hammerhead_shark", new Item.Properties()).spawns(AMEntityRegistry.HAMMERHEAD_SHARK.get())));
        DEF_REG.register("spawn_egg_lobster", () -> new SpawnEggItem(itemProps("spawn_egg_lobster", new Item.Properties()).spawns(AMEntityRegistry.LOBSTER.get())));
        DEF_REG.register("spawn_egg_komodo_dragon", () -> new SpawnEggItem(itemProps("spawn_egg_komodo_dragon", new Item.Properties()).spawns(AMEntityRegistry.KOMODO_DRAGON.get())));
        DEF_REG.register("spawn_egg_capuchin_monkey", () -> new SpawnEggItem(itemProps("spawn_egg_capuchin_monkey", new Item.Properties()).spawns(AMEntityRegistry.CAPUCHIN_MONKEY.get())));
        DEF_REG.register("spawn_egg_centipede", () -> new SpawnEggItem(itemProps("spawn_egg_centipede", new Item.Properties()).spawns(AMEntityRegistry.CENTIPEDE_HEAD.get())));
        DEF_REG.register("spawn_egg_warped_toad", () -> new SpawnEggItem(itemProps("spawn_egg_warped_toad", new Item.Properties()).spawns(AMEntityRegistry.WARPED_TOAD.get())));
        DEF_REG.register("spawn_egg_moose", () -> new SpawnEggItem(itemProps("spawn_egg_moose", new Item.Properties()).spawns(AMEntityRegistry.MOOSE.get())));
        DEF_REG.register("spawn_egg_mimicube", () -> new SpawnEggItem(itemProps("spawn_egg_mimicube", new Item.Properties()).spawns(AMEntityRegistry.MIMICUBE.get())));
        DEF_REG.register("spawn_egg_raccoon", () -> new SpawnEggItem(itemProps("spawn_egg_raccoon", new Item.Properties()).spawns(AMEntityRegistry.RACCOON.get())));
        DEF_REG.register("spawn_egg_blobfish", () -> new SpawnEggItem(itemProps("spawn_egg_blobfish", new Item.Properties()).spawns(AMEntityRegistry.BLOBFISH.get())));
        DEF_REG.register("spawn_egg_seal", () -> new SpawnEggItem(itemProps("spawn_egg_seal", new Item.Properties()).spawns(AMEntityRegistry.SEAL.get())));
        DEF_REG.register("spawn_egg_cockroach", () -> new SpawnEggItem(itemProps("spawn_egg_cockroach", new Item.Properties()).spawns(AMEntityRegistry.COCKROACH.get())));
        DEF_REG.register("spawn_egg_shoebill", () -> new SpawnEggItem(itemProps("spawn_egg_shoebill", new Item.Properties()).spawns(AMEntityRegistry.SHOEBILL.get())));
        DEF_REG.register("spawn_egg_elephant", () -> new SpawnEggItem(itemProps("spawn_egg_elephant", new Item.Properties()).spawns(AMEntityRegistry.ELEPHANT.get())));
        DEF_REG.register("spawn_egg_soul_vulture", () -> new SpawnEggItem(itemProps("spawn_egg_soul_vulture", new Item.Properties()).spawns(AMEntityRegistry.SOUL_VULTURE.get())));
        DEF_REG.register("spawn_egg_snow_leopard", () -> new SpawnEggItem(itemProps("spawn_egg_snow_leopard", new Item.Properties()).spawns(AMEntityRegistry.SNOW_LEOPARD.get())));
        DEF_REG.register("spawn_egg_spectre", () -> new SpawnEggItem(itemProps("spawn_egg_spectre", new Item.Properties()).spawns(AMEntityRegistry.SPECTRE.get())));
        DEF_REG.register("spawn_egg_crow", () -> new SpawnEggItem(itemProps("spawn_egg_crow", new Item.Properties()).spawns(AMEntityRegistry.CROW.get())));
        DEF_REG.register("spawn_egg_alligator_snapping_turtle", () -> new SpawnEggItem(itemProps("spawn_egg_alligator_snapping_turtle", new Item.Properties()).spawns(AMEntityRegistry.ALLIGATOR_SNAPPING_TURTLE.get())));
        DEF_REG.register("spawn_egg_mungus", () -> new SpawnEggItem(itemProps("spawn_egg_mungus", new Item.Properties()).spawns(AMEntityRegistry.MUNGUS.get())));
        DEF_REG.register("spawn_egg_mantis_shrimp", () -> new SpawnEggItem(itemProps("spawn_egg_mantis_shrimp", new Item.Properties()).spawns(AMEntityRegistry.MANTIS_SHRIMP.get())));
        DEF_REG.register("spawn_egg_guster", () -> new SpawnEggItem(itemProps("spawn_egg_guster", new Item.Properties()).spawns(AMEntityRegistry.GUSTER.get())));
        DEF_REG.register("spawn_egg_warped_mosco", () -> new SpawnEggItem(itemProps("spawn_egg_warped_mosco", new Item.Properties()).spawns(AMEntityRegistry.WARPED_MOSCO.get())));
        DEF_REG.register("spawn_egg_straddler", () -> new SpawnEggItem(itemProps("spawn_egg_straddler", new Item.Properties()).spawns(AMEntityRegistry.STRADDLER.get())));
        DEF_REG.register("spawn_egg_stradpole", () -> new SpawnEggItem(itemProps("spawn_egg_stradpole", new Item.Properties()).spawns(AMEntityRegistry.STRADPOLE.get())));
        DEF_REG.register("spawn_egg_emu", () -> new SpawnEggItem(itemProps("spawn_egg_emu", new Item.Properties()).spawns(AMEntityRegistry.EMU.get())));
        DEF_REG.register("spawn_egg_platypus", () -> new SpawnEggItem(itemProps("spawn_egg_platypus", new Item.Properties()).spawns(AMEntityRegistry.PLATYPUS.get())));
        DEF_REG.register("spawn_egg_dropbear", () -> new SpawnEggItem(itemProps("spawn_egg_dropbear", new Item.Properties()).spawns(AMEntityRegistry.DROPBEAR.get())));
        DEF_REG.register("spawn_egg_tasmanian_devil", () -> new SpawnEggItem(itemProps("spawn_egg_tasmanian_devil", new Item.Properties()).spawns(AMEntityRegistry.TASMANIAN_DEVIL.get())));
        DEF_REG.register("spawn_egg_kangaroo", () -> new SpawnEggItem(itemProps("spawn_egg_kangaroo", new Item.Properties()).spawns(AMEntityRegistry.KANGAROO.get())));
        DEF_REG.register("spawn_egg_cachalot_whale", () -> new SpawnEggItem(itemProps("spawn_egg_cachalot_whale", new Item.Properties()).spawns(AMEntityRegistry.CACHALOT_WHALE.get())));
        DEF_REG.register("spawn_egg_leafcutter_ant", () -> new SpawnEggItem(itemProps("spawn_egg_leafcutter_ant", new Item.Properties()).spawns(AMEntityRegistry.LEAFCUTTER_ANT.get())));
        DEF_REG.register("spawn_egg_enderiophage", () -> new SpawnEggItem(itemProps("spawn_egg_enderiophage", new Item.Properties()).spawns(AMEntityRegistry.ENDERIOPHAGE.get())));
        DEF_REG.register("spawn_egg_bald_eagle", () -> new SpawnEggItem(itemProps("spawn_egg_bald_eagle", new Item.Properties()).spawns(AMEntityRegistry.BALD_EAGLE.get())));
        DEF_REG.register("spawn_egg_tiger", () -> new SpawnEggItem(itemProps("spawn_egg_tiger", new Item.Properties()).spawns(AMEntityRegistry.TIGER.get())));
        DEF_REG.register("spawn_egg_tarantula_hawk", () -> new SpawnEggItem(itemProps("spawn_egg_tarantula_hawk", new Item.Properties()).spawns(AMEntityRegistry.TARANTULA_HAWK.get())));
        DEF_REG.register("spawn_egg_void_worm", () -> new SpawnEggItem(itemProps("spawn_egg_void_worm", new Item.Properties()).spawns(AMEntityRegistry.VOID_WORM.get())));
        DEF_REG.register("spawn_egg_frilled_shark", () -> new SpawnEggItem(itemProps("spawn_egg_frilled_shark", new Item.Properties()).spawns(AMEntityRegistry.FRILLED_SHARK.get())));
        DEF_REG.register("spawn_egg_mimic_octopus", () -> new SpawnEggItem(itemProps("spawn_egg_mimic_octopus", new Item.Properties()).spawns(AMEntityRegistry.MIMIC_OCTOPUS.get())));
        DEF_REG.register("spawn_egg_seagull", () -> new SpawnEggItem(itemProps("spawn_egg_seagull", new Item.Properties()).spawns(AMEntityRegistry.SEAGULL.get())));
        DEF_REG.register("spawn_egg_froststalker", () -> new SpawnEggItem(itemProps("spawn_egg_froststalker", new Item.Properties()).spawns(AMEntityRegistry.FROSTSTALKER.get())));
        DEF_REG.register("spawn_egg_tusklin", () -> new SpawnEggItem(itemProps("spawn_egg_tusklin", new Item.Properties()).spawns(AMEntityRegistry.TUSKLIN.get())));
        DEF_REG.register("spawn_egg_laviathan", () -> new SpawnEggItem(itemProps("spawn_egg_laviathan", new Item.Properties()).spawns(AMEntityRegistry.LAVIATHAN.get())));
        DEF_REG.register("spawn_egg_cosmaw", () -> new SpawnEggItem(itemProps("spawn_egg_cosmaw", new Item.Properties()).spawns(AMEntityRegistry.COSMAW.get())));
        DEF_REG.register("spawn_egg_toucan", () -> new SpawnEggItem(itemProps("spawn_egg_toucan", new Item.Properties()).spawns(AMEntityRegistry.TOUCAN.get())));
        DEF_REG.register("spawn_egg_maned_wolf", () -> new SpawnEggItem(itemProps("spawn_egg_maned_wolf", new Item.Properties()).spawns(AMEntityRegistry.MANED_WOLF.get())));
        DEF_REG.register("spawn_egg_anaconda", () -> new SpawnEggItem(itemProps("spawn_egg_anaconda", new Item.Properties()).spawns(AMEntityRegistry.ANACONDA.get())));
        DEF_REG.register("spawn_egg_anteater", () -> new SpawnEggItem(itemProps("spawn_egg_anteater", new Item.Properties()).spawns(AMEntityRegistry.ANTEATER.get())));
        DEF_REG.register("spawn_egg_rocky_roller", () -> new SpawnEggItem(itemProps("spawn_egg_rocky_roller", new Item.Properties()).spawns(AMEntityRegistry.ROCKY_ROLLER.get())));
        DEF_REG.register("spawn_egg_flutter", () -> new SpawnEggItem(itemProps("spawn_egg_flutter", new Item.Properties()).spawns(AMEntityRegistry.FLUTTER.get())));
        DEF_REG.register("spawn_egg_gelada_monkey", () -> new SpawnEggItem(itemProps("spawn_egg_gelada_monkey", new Item.Properties()).spawns(AMEntityRegistry.GELADA_MONKEY.get())));
        DEF_REG.register("spawn_egg_jerboa", () -> new SpawnEggItem(itemProps("spawn_egg_jerboa", new Item.Properties()).spawns(AMEntityRegistry.JERBOA.get())));
        DEF_REG.register("spawn_egg_terrapin", () -> new SpawnEggItem(itemProps("spawn_egg_terrapin", new Item.Properties()).spawns(AMEntityRegistry.TERRAPIN.get())));
        DEF_REG.register("spawn_egg_comb_jelly", () -> new SpawnEggItem(itemProps("spawn_egg_comb_jelly", new Item.Properties()).spawns(AMEntityRegistry.COMB_JELLY.get())));
        DEF_REG.register("spawn_egg_cosmic_cod", () -> new SpawnEggItem(itemProps("spawn_egg_cosmic_cod", new Item.Properties()).spawns(AMEntityRegistry.COSMIC_COD.get())));
        DEF_REG.register("spawn_egg_bunfungus", () -> new SpawnEggItem(itemProps("spawn_egg_bunfungus", new Item.Properties()).spawns(AMEntityRegistry.BUNFUNGUS.get())));
        DEF_REG.register("spawn_egg_bison", () -> new SpawnEggItem(itemProps("spawn_egg_bison", new Item.Properties()).spawns(AMEntityRegistry.BISON.get())));
        DEF_REG.register("spawn_egg_giant_squid", () -> new SpawnEggItem(itemProps("spawn_egg_giant_squid", new Item.Properties()).spawns(AMEntityRegistry.GIANT_SQUID.get())));
        DEF_REG.register("spawn_egg_devils_hole_pupfish", () -> new SpawnEggItem(itemProps("spawn_egg_devils_hole_pupfish", new Item.Properties()).spawns(AMEntityRegistry.DEVILS_HOLE_PUPFISH.get())));
        DEF_REG.register("spawn_egg_catfish", () -> new SpawnEggItem(itemProps("spawn_egg_catfish", new Item.Properties()).spawns(AMEntityRegistry.CATFISH.get())));
        DEF_REG.register("spawn_egg_flying_fish", () -> new SpawnEggItem(itemProps("spawn_egg_flying_fish", new Item.Properties()).spawns(AMEntityRegistry.FLYING_FISH.get())));
        DEF_REG.register("spawn_egg_skelewag", () -> new SpawnEggItem(itemProps("spawn_egg_skelewag", new Item.Properties()).spawns(AMEntityRegistry.SKELEWAG.get())));
        DEF_REG.register("spawn_egg_rain_frog", () -> new SpawnEggItem(itemProps("spawn_egg_rain_frog", new Item.Properties()).spawns(AMEntityRegistry.RAIN_FROG.get())));
        DEF_REG.register("spawn_egg_potoo", () -> new SpawnEggItem(itemProps("spawn_egg_potoo", new Item.Properties()).spawns(AMEntityRegistry.POTOO.get())));
        DEF_REG.register("spawn_egg_mudskipper", () -> new SpawnEggItem(itemProps("spawn_egg_mudskipper", new Item.Properties()).spawns(AMEntityRegistry.MUDSKIPPER.get())));
        DEF_REG.register("spawn_egg_rhinoceros", () -> new SpawnEggItem(itemProps("spawn_egg_rhinoceros", new Item.Properties()).spawns(AMEntityRegistry.RHINOCEROS.get())));
        DEF_REG.register("spawn_egg_sugar_glider", () -> new SpawnEggItem(itemProps("spawn_egg_sugar_glider", new Item.Properties()).spawns(AMEntityRegistry.SUGAR_GLIDER.get())));
        DEF_REG.register("spawn_egg_farseer", () -> new SpawnEggItem(itemProps("spawn_egg_farseer", new Item.Properties()).spawns(AMEntityRegistry.FARSEER.get())));
        DEF_REG.register("spawn_egg_skreecher", () -> new SpawnEggItem(itemProps("spawn_egg_skreecher", new Item.Properties()).spawns(AMEntityRegistry.SKREECHER.get())));
        DEF_REG.register("spawn_egg_underminer", () -> new SpawnEggItem(itemProps("spawn_egg_underminer", new Item.Properties()).spawns(AMEntityRegistry.UNDERMINER.get())));
        DEF_REG.register("spawn_egg_murmur", () -> new SpawnEggItem(itemProps("spawn_egg_murmur", new Item.Properties()).spawns(AMEntityRegistry.MURMUR.get())));
        DEF_REG.register("spawn_egg_skunk", () -> new SpawnEggItem(itemProps("spawn_egg_skunk", new Item.Properties()).spawns(AMEntityRegistry.SKUNK.get())));
        DEF_REG.register("spawn_egg_banana_slug", () -> new SpawnEggItem(itemProps("spawn_egg_banana_slug", new Item.Properties()).spawns(AMEntityRegistry.BANANA_SLUG.get())));
        DEF_REG.register("spawn_egg_blue_jay", () -> new SpawnEggItem(itemProps("spawn_egg_blue_jay", new Item.Properties()).spawns(AMEntityRegistry.BLUE_JAY.get())));
        DEF_REG.register("spawn_egg_caiman", () -> new SpawnEggItem(itemProps("spawn_egg_caiman", new Item.Properties()).spawns(AMEntityRegistry.CAIMAN.get())));
        DEF_REG.register("spawn_egg_triops", () -> new SpawnEggItem(itemProps("spawn_egg_triops", new Item.Properties()).spawns(AMEntityRegistry.TRIOPS.get())));
        registerPatternItem("bear");
        registerPatternItem("australia_0");
        registerPatternItem("australia_1");
        registerPatternItem("new_mexico");
        registerPatternItem("brazil");
        for(int i = 0; i <= 10; i++){
            final int shard = i;
            DEF_REG.register("dimensional_carver_shard_" + shard, () -> new ItemInventoryOnly(itemProps("dimensional_carver_shard_" + shard, new Item.Properties())));
        }
    }

    private static void registerPatternItem(String name) {
        TagKey<BannerPattern> bannerPatternTagKey = TagKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "pattern_for_" + name));
        DEF_REG.register("banner_pattern_" + name, () -> new Item(itemProps("banner_pattern_" + name, new Item.Properties()).stacksTo(1)));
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
        KIMONO_MATERIAL.setRepairMaterial(Ingredient.of(Items.WOOL.pick(DyeColor.WHITE), Items.WOOL.pick(DyeColor.ORANGE), Items.WOOL.pick(DyeColor.MAGENTA), Items.WOOL.pick(DyeColor.LIGHT_BLUE), Items.WOOL.pick(DyeColor.YELLOW), Items.WOOL.pick(DyeColor.LIME), Items.WOOL.pick(DyeColor.PINK), Items.WOOL.pick(DyeColor.GRAY), Items.WOOL.pick(DyeColor.LIGHT_GRAY), Items.WOOL.pick(DyeColor.CYAN), Items.WOOL.pick(DyeColor.PURPLE), Items.WOOL.pick(DyeColor.BLUE), Items.WOOL.pick(DyeColor.BROWN), Items.WOOL.pick(DyeColor.GREEN), Items.WOOL.pick(DyeColor.RED), Items.WOOL.pick(DyeColor.BLACK)));
        LecternBooks.BOOKS.put(ANIMAL_DICTIONARY.getId(), new LecternBooks.BookData(0X606B26, 0XFDF8ED));
    }


}

