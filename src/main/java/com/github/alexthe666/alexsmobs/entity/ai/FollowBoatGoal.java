package com.github.alexthe666.alexsmobs.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.vehicle.boat.Boat;

import java.util.EnumSet;

/**
 * 26.4 removed vanilla's FollowBoatGoal; this keeps the old behavior for the
 * aquatic mobs that used it (follow the nearest boat from a moderate distance).
 */
public class FollowBoatGoal extends Goal {
    private final Mob mob;
    private Boat boat;
    private int cooldown;

    public FollowBoatGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        var boats = this.mob.level().getEntitiesOfClass(Boat.class, this.mob.getBoundingBox().inflate(48.0D),
                boat -> boat.isAlive());
        if (boats.isEmpty()) {
            this.cooldown = 100;
            return false;
        }
        this.boat = boats.get(0);
        double best = this.mob.distanceToSqr(this.boat);
        for (Boat candidate : boats) {
            double dist = this.mob.distanceToSqr(candidate);
            if (dist < best) {
                best = dist;
                this.boat = candidate;
            }
        }
        return best > 16.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return this.boat != null && this.boat.isAlive() && this.mob.distanceToSqr(this.boat) > 16.0D;
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.boat, 1.0D);
    }

    @Override
    public void tick() {
        if (this.boat != null && this.mob.tickCount % 20 == 0) {
            this.mob.getNavigation().moveTo(this.boat, 1.0D);
        }
    }

    @Override
    public void stop() {
        this.boat = null;
        this.cooldown = 100;
        this.mob.getNavigation().stop();
    }
}
