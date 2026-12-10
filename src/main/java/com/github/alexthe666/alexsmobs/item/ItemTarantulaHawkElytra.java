package com.github.alexthe666.alexsmobs.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;

public class ItemTarantulaHawkElytra extends Item {

    public ItemTarantulaHawkElytra(Item.Properties props, ArmorMaterial mat) {
        super(props.humanoidArmor(mat, ArmorType.CHESTPLATE).component(DataComponents.GLIDER, Unit.INSTANCE));
    }

    public static boolean isUsable(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        return super.use(worldIn, playerIn, handIn);
    }

    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST);
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        if (!entity.level().isClientSide() && (flightTicks + 1) % 20 == 0) {
            stack.hurtAndBreak(1, entity, net.minecraft.world.entity.EquipmentSlot.CHEST);
        }
        return true;
    }
}
