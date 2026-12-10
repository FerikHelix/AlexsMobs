package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * A custom projectile dispense behavior that doesn't require ProjectileItem.
 */
public abstract class AMProjectileDispenseBehavior implements DispenseBehavior {

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack stack) {
        Level level = source.level();
        Position position = DispenserBlock.getDispensePosition(source);
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Projectile projectile = this.getProjectile(level, position, stack);
        projectile.shoot(direction.getStepX(), (direction.getStepY() + 0.1F), direction.getStepZ(), this.getPower(), this.getUncertainty());
        level.addFreshEntity(projectile);
        stack.shrink(1);
        return new DispenseBehavior.DispenseResult.Success(stack);
    }

    @Override
    public void playSuccessSound(BlockSource source) {
        source.level().levelEvent(1002, source.pos(), 0);
    }

    /**
     * Return the projectile entity spawned by this dispense behavior.
     */
    protected abstract Projectile getProjectile(Level level, Position position, ItemStack stack);

    protected float getUncertainty() {
        return 6.0F;
    }

    protected float getPower() {
        return 1.1F;
    }
}
