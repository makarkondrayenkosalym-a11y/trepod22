package com.makar.trepod.ai;

import com.makar.trepod.entity.TripodEntity;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

public final class FollowPlayerGoal extends Goal {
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
                        this.tripod.getBoundingBox().inflate(112.0D, 64.0D, 112.0D),
                        candidate -> candidate.isAlive() && !candidate.isSpectator()
                )
                .stream()
                .min(Comparator.comparingDouble(candidate -> this.tripod.distanceToSqr(candidate)))
                .orElse(null);

        return this.player != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.player != null
                && this.player.isAlive()
                && !this.player.isSpectator()
                && this.tripod.distanceToSqr(this.player) < 160.0D * 160.0D;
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
        if (distanceSqr < 11.0D * 11.0D) {
            this.tripod.getNavigation().stop();
            return;
        }

        if (--this.repathDelay <= 0) {
            this.repathDelay = 12;
            this.tripod.getNavigation().moveTo(this.player, 0.88D);
        }
    }
}
