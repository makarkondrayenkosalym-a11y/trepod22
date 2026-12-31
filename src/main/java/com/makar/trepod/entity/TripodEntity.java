package com.makar.trepod.entity;

import com.makar.trepod.ai.FollowPlayerGoal;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class TripodEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE =
            RawAnimation.begin().thenLoop("animation.tripod.idle");
    private static final RawAnimation WALK =
            RawAnimation.begin().thenLoop("animation.tripod.walk");

    // A giant machine should turn like a heavy object, not snap toward every
    // path node. This cap also prevents path recalculations from spinning it.
    private static final float MAX_BODY_TURN_PER_TICK = 3.0F;
    private static final double MIN_TURN_SPEED_SQR = 0.0025D;

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    public TripodEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.08D)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 14.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new FollowPlayerGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        // Use the actual travel direction and approach it gradually. Do not
        // rotate while standing still: a blocked path must not make the body
        // spin around its vertical axis.
        if (!this.level().isClientSide && this.isAlive()) {
            Vec3 motion = this.getDeltaMovement();
            if (motion.horizontalDistanceSqr() > MIN_TURN_SPEED_SQR) {
                float desiredYaw = (float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0F;
                float stableYaw = Mth.approachDegrees(
                        this.getYRot(),
                        desiredYaw,
                        MAX_BODY_TURN_PER_TICK
                );
                this.setYRot(stableYaw);
                this.setYBodyRot(stableYaw);
                this.setYHeadRot(stableYaw);
            }
        }

        if (!this.level().isClientSide
                && this.isAlive()
                && this.onGround()
                && this.getDeltaMovement().horizontalDistance() > 0.035D
                && this.tickCount % 34 == 0) {
            this.level().playSound(
                    null,
                    this.blockPosition(),
                    SoundEvents.IRON_GOLEM_STEP,
                    SoundSource.HOSTILE,
                    3.5F,
                    0.52F
            );
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, state ->
                state.isMoving()
                        ? state.setAndContinue(WALK)
                        : state.setAndContinue(IDLE)
        ));
    }
}
