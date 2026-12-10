package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.EnumMap;
import java.util.Map;

/**
 * Armor material helper for NeoForge 26.4. Armor materials are plain records
 * consumed by {@code Item.Properties#humanoidArmor}, not registry entries.
 */
public class AMArmorMaterial {

    private static final ResourceKey<? extends Registry<EquipmentAsset>> EQUIPMENT_ASSET_REGISTRY =
        ResourceKey.createRegistryKey(Identifier.parse("minecraft:equipment_asset"));

    private final String name;
    private final int durability;
    private final int[] damageReduction;
    private final int enchantability;
    private final Holder<SoundEvent> sound;
    private final float toughness;
    public float knockbackResistance = 0.0F;
    private final ArmorMaterial material;

    public AMArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness) {
        this(name, durability, damageReduction, enchantability, sound, toughness, 0.0F);
    }

    public AMArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness, float knockbackResist) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResist;
        Map<ArmorType, Integer> defenseMap = new EnumMap<>(ArmorType.class);
        defenseMap.put(ArmorType.HELMET, damageReduction[0]);
        defenseMap.put(ArmorType.CHESTPLATE, damageReduction[1]);
        defenseMap.put(ArmorType.LEGGINGS, damageReduction[2]);
        defenseMap.put(ArmorType.BOOTS, damageReduction[3]);
        defenseMap.put(ArmorType.BODY, damageReduction[1]);
        ResourceKey<EquipmentAsset> assetId = ResourceKey.create(EQUIPMENT_ASSET_REGISTRY, AlexsMobs.prefix(name));
        this.material = new ArmorMaterial(durability, defenseMap, enchantability, sound, toughness, knockbackResist,
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, AlexsMobs.prefix("repairs_" + name + "_armor")), assetId);
    }

    public int getDurabilityForType(ArmorType type) {
        return type.getDurability(this.durability);
    }

    public int getDefenseForType(ArmorType type) {
        return this.material.defense().getOrDefault(type, 0);
    }

    public int getEnchantmentValue() {
        return this.enchantability;
    }

    public Holder<SoundEvent> getEquipSound() {
        return this.sound;
    }

    /**
     * Legacy hook kept for call-site compatibility. The 26.4 armor material record
     * is immutable and repairs are tag-driven; custom per-material repair tags are
     * tracked as a parity follow-up.
     */
    public void setRepairMaterial(Ingredient ingredient) {
    }

    public String getName() {
        return name;
    }

    public float getToughness() {
        return toughness;
    }

    public float getKnockbackResistance() {
        return knockbackResistance;
    }

    public ArmorMaterial getMaterial() {
        return material;
    }
}
