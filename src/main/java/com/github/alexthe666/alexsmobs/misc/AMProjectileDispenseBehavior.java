package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityEnderiophageRocket;
import com.github.alexthe666.alexsmobs.entity.EntityTossedItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Datapack-registered dispense behaviour ({@code alexsmobs:shoot_entity}) that launches a
 * configured projectile entity without requiring the item to implement {@code ProjectileItem}.
 * Ports the old {@code AbstractProjectileDispenseBehavior} registrations (power 1.1, uncertainty 6.0).
 */
public class AMProjectileDispenseBehavior implements DispenseBehavior {

    public static final MapCodec<AMProjectileDispenseBehavior> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            EntityType.CODEC.fieldOf("entity").forGetter(behavior -> behavior.entityType),
            Codec.BOOL.optionalFieldOf("dart", false).forGetter(behavior -> behavior.dart)
        ).apply(instance, AMProjectileDispenseBehavior::new)
    );

    private final EntityType<?> entityType;
    private final boolean dart;

    public AMProjectileDispenseBehavior(EntityType<?> entityType, boolean dart) {
        this.entityType = entityType;
        this.dart = dart;
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack stack) {
        Level level = source.level();
        Position position = DispenserBlock.getDispensePosition(source);
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Projectile projectile;
        if (this.entityType == AMEntityRegistry.ENDERIOPHAGE_ROCKET.get()) {
            // The rocket carries its fireworks stack in entity data; generic entity creation would lose it.
            projectile = new EntityEnderiophageRocket(level, position.x(), position.y(), position.z(), stack.copyWithCount(1));
        } else {
            var entity = this.entityType.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (entity == null) {
                return DispenseBehavior.DispenseResult.failure();
            }
            entity.snapTo(position.x(), position.y(), position.z(), 0.0F, 0.0F);
            if (entity instanceof ThrowableItemProjectile throwable) {
                throwable.setItem(stack.copyWithCount(1));
            }
            if (entity instanceof EntityTossedItem tossedItem) {
                tossedItem.setDart(this.dart);
            }
            if (!(entity instanceof Projectile projectileEntity)) {
                return DispenseBehavior.DispenseResult.failure();
            }
            projectile = projectileEntity;
        }
        projectile.shoot(direction.getStepX(), (direction.getStepY() + 0.1F), direction.getStepZ(), 1.1F, 6.0F);
        level.addFreshEntity(projectile);
        stack.shrink(1);
        return new DispenseBehavior.DispenseResult.Success(stack);
    }

    @Override
    public void playSuccessSound(BlockSource source) {
        source.level().levelEvent(1002, source.pos(), 0);
    }
}
