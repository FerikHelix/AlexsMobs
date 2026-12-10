package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.function.Consumer;

public class ItemModArmor extends Item {
    private final AMArmorMaterial amMaterial;
    private final ArmorType type;

    public ItemModArmor(AMArmorMaterial armorMaterial, ArmorType slot) {
        super(AMItemRegistry.itemProps(new Item.Properties()).humanoidArmor(armorMaterial.getMaterial(), slot));
        this.amMaterial = armorMaterial;
        this.type = slot;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (this.amMaterial == AMItemRegistry.CENTIPEDE_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.centipede_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.EMU_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.emu_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (this.amMaterial == AMItemRegistry.ROADRUNNER_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.roadrunner_boots.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.amMaterial == AMItemRegistry.RACCOON_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.frontier_cap.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.amMaterial == AMItemRegistry.FROSTSTALKER_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.froststalker_helmet.desc").withStyle(ChatFormatting.AQUA));
        }
        if (this.amMaterial == AMItemRegistry.ROCKY_ARMOR_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.rocky_chestplate.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.SOMBRERO_ARMOR_MATERIAL && AlexsMobs.isAprilFools()) {
            tooltip.accept(Component.translatable("item.alexsmobs.sombrero.special_desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.FLYING_FISH_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.flying_fish_boots.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.NOVELTY_HAT_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.novelty_hat.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.amMaterial == AMItemRegistry.KIMONO_MATERIAL) {
            tooltip.accept(Component.translatable("item.alexsmobs.unsettling_kimono.desc").withStyle(ChatFormatting.GRAY));
        }
    }

    public ArmorType getArmorType() {
        return this.type;
    }

    public AMArmorMaterial getArmorMaterial() {
        return this.amMaterial;
    }
}
