package com.github.alexthe666.alexsmobs.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * 26.4 replaced the {@code Predicate<LivingEntity>} target selector with {@link TargetingConditions.Selector}.
 * This goal keeps the old constructor shape for the Alex's Mobs call sites.
 */
public class AMNearestAttackableTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {

    public AMNearestAttackableTargetGoal(Mob mob, Class<T> targetType, boolean mustSee) {
        this(mob, targetType, mustSee, false, null);
    }

    public AMNearestAttackableTargetGoal(Mob mob, Class<T> targetType, boolean mustSee, boolean mustReach) {
        this(mob, targetType, mustSee, mustReach, null);
    }

    public AMNearestAttackableTargetGoal(Mob mob, Class<T> targetType, boolean mustSee,
            @Nullable Predicate<? super T> predicate) {
        this(mob, targetType, mustSee, false, predicate);
    }

    public AMNearestAttackableTargetGoal(Mob mob, Class<T> targetType, boolean mustSee, boolean mustReach,
            @Nullable Predicate<? super T> predicate) {
        this(mob, targetType, 10, mustSee, mustReach, predicate);
    }

    @SuppressWarnings("unchecked")
    public AMNearestAttackableTargetGoal(Mob mob, Class<T> targetType, int randomInterval, boolean mustSee,
            boolean mustReach, @Nullable Predicate<? super T> predicate) {
        super(mob, targetType, randomInterval, mustSee, mustReach,
                predicate == null ? null : (target, level) -> predicate.test((T) target));
    }
}
