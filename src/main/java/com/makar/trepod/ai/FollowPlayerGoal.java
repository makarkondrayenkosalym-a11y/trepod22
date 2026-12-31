package com.makar.trepod.ai;

import com.makar.trepod.entity.TripodEntity;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

public final class FollowPlayerGoal extends Goal {
    private static final double ACQUIRE_RANGE_XZ = 112.0D;
    private static final double ACQUIRE_RANGE_Y = 64.0D;
    private static final double STOP_DISTANCE = 12.0D;
    private static final double MAX_FOLLOW_DISTANCE = 160.0D;
    private static final double MOVE_SPEED = 0.92D;
    private static final int REPATH_INTERVAL = 30;

    private final TripodEntity tripod;
    private Player player;
    private int repathDelay;

    public FollowPlayerGoal(TripodEntity tripod) {
        this.tripod = tripod;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        this.player = this.tripod.level().getEntitiesOfClass(
                        Player.class,
                        this.tripod.getBoundingBox().inflate(
                                ACQUIRE_RANGE_XZ,
                                ACQUIRE_RANGE_Y,
                                ACQUIRE_RANGE_XZ
                        ),
                        candidate -> candidate.isAlive() && !candidate.isSpectator()
                )
                .stream()
                .min(Comparator.comparingDouble(candidate -> this.tripod.distanceToSqr(candidate)))
                .orElse(null);

        return this.player != null
                && this.tripod.distanceToSqr(this.player) > STOP_DISTANCE * STOP_DISTANCE;
    }

    @Override
    public boolean canContinueToUse() {
        return this.player != null
                && this.player.isAlive()
                && !this.player.isSpectator()
                && this.tripod.distanceToSqr(this.player) < MAX_FOLLOW_DISTANCE * MAX_FOLLOW_DISTANCE;
    }

    @Override
    public void start() {
        this.repathDelay = 0;
    }

    @Override
    public void stop() {
        this.player = null;
        this.tripod.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.player == null) {
            return;
        }

        double distanceSqr = this.tripod.distanceToSqr(this.player);
        if (distanceSqr <= STOP_DISTANCE * STOP_DISTANCE) {
            this.tripod.getNavigation().stop();
            return;
        }

        // Recalculate the route less aggressively. Replacing a huge mob's
        // path every few ticks caused abrupt heading changes around obstacles.
        if (this.repathDelay > 0) {
            --this.repathDelay;
            return;
        }

        this.repathDelay = REPATH_INTERVAL;
        this.tripod.getNavigation().moveTo(this.player, MOVE_SPEED);
    }
}
