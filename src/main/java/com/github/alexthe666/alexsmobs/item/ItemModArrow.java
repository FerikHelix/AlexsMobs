package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntitySharkToothArrow;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemModArrow extends ArrowItem {
    public ItemModArrow(Item.Properties group) {
        super(group);
    }

    @Override
    public AbstractArrow createArrow(Level worldIn, ItemStack stack, LivingEntity shooter, ItemStack weaponStack) {
        if(this == AMItemRegistry.SHARK_TOOTH_ARROW.get()){
            Arrow arrowentity = new EntitySharkToothArrow(worldIn, shooter);
            return arrowentity;
        }else {
            return super.createArrow(worldIn, stack, shooter, weaponStack);
        }
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        if (this == AMItemRegistry.SHARK_TOOTH_ARROW.get()) {
            EntitySharkToothArrow arrow = new EntitySharkToothArrow(AMEntityRegistry.SHARK_TOOTH_ARROW.get(), position.x(), position.y(), position.z(), level);
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            return arrow;
        } else {
            return super.asProjectile(level, position, itemStack, direction);
        }
    }

}
