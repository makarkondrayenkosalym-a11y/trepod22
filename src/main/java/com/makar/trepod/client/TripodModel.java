package com.makar.trepod.client;

import com.makar.trepod.TrepodMod;
import com.makar.trepod.entity.TripodEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class TripodModel extends GeoModel<TripodEntity> {
    private static final float RENDER_SCALE = 8.0F;
    private static final float MODEL_TO_BLOCK = RENDER_SCALE / 16.0F;
    private static final float BLOCK_TO_MODEL = 1.0F / MODEL_TO_BLOCK;

    // Foot anchors are measured from the transformed long support struts in the
    // supplied Blockbench rig. Each support has its own gait phase and flex bone.
    private static final List<LegRig> LEGS = List.of(
            new LegRig("bone10", "bone10_part_2", -4.6351F, 0.6825F, -26.8736F, 0.0F),
            new LegRig("bone6", "bone6_part_2", -24.9014F, 0.8561F, 6.2477F, 0.333333F),
            new LegRig("bone11", "bone11_part_2", 4.9577F, 4.3275F, -28.222F, 0.666667F)
    );

    @Override
    public ResourceLocation getModelResource(TripodEntity entity) {
        return new ResourceLocation(TrepodMod.MOD_ID, "geo/tripod.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(TripodEntity entity) {
        return new ResourceLocation(TrepodMod.MOD_ID, "textures/entity/tripod.png");
    }

    @Override
    public ResourceLocation getAnimationResource(TripodEntity entity) {
        return new ResourceLocation(TrepodMod.MOD_ID, "animations/tripod.animation.json");
    }

    @Override
    public void setCustomAnimations(TripodEntity entity, long instanceId, AnimationState<TripodEntity> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);

        float time = entity.tickCount + animationState.getPartialTick();
        float horizontalSpeed = (float) entity.getDeltaMovement().horizontalDistance();
        float movement = Mth.clamp(horizontalSpeed * 7.0F, 0.0F, 1.0F);

        // The hull is deliberately slow to react: a heavy step compresses the body,
        // then the upper chassis rocks back instead of bobbing like a small mob.
        float impact = movement > 0.02F
                ? (float) Math.pow(Math.max(0.0D, Math.sin(time * 0.22D)), 8.0D)
                : 0.0F;
        GeoBone root = this.getBone("bone").orElse(null);
        if (root != null) {
            root.setRotX(root.getRotX() - movement * 0.026F + (float) Math.sin(time * 0.035D) * 0.008F);
            root.setRotZ(root.getRotZ() + (float) Math.sin(time * 0.07D) * (0.014F + movement * 0.026F));
            root.setPosY(root.getPosY() - impact * 1.2F);
        }

        GeoBone torso = this.getBone("bone5").orElse(null);
        if (torso != null) {
            torso.setRotZ(torso.getRotZ() + (float) Math.sin(time * 0.11D) * (0.012F + movement * 0.028F));
            torso.setRotX(torso.getRotX() + impact * 0.018F);
        }

        // The head and the eye (bone8, its child) keep tracking the nearest player.
        Player lookTarget = findNearestPlayer(entity);
        GeoBone head = this.getBone("head").orElse(null);
        if (head != null) {
            if (lookTarget != null) {
                double dx = lookTarget.getX() - entity.getX();
                double dy = lookTarget.getEyeY() - (entity.getY() + 29.0D);
                double dz = lookTarget.getZ() - entity.getZ();
                float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float relativeYaw = Mth.wrapDegrees(desiredYaw - entity.getYRot());
                float desiredPitch = (float) (-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
                head.setRotY(head.getRotY() + Mth.clamp(relativeYaw, -58.0F, 58.0F) * Mth.DEG_TO_RAD);
                head.setRotX(head.getRotX() + Mth.clamp(desiredPitch, -28.0F, 28.0F) * Mth.DEG_TO_RAD);
            } else {
                head.setRotY(head.getRotY() + (float) Math.sin(time * 0.025D) * 0.035F);
            }
            head.setRotX(head.getRotX() + (float) Math.sin(time * 0.17D) * movement * 0.018F);
        }

        if (movement < 0.015F) {
            return;
        }

        float yaw = entity.getYRot() * Mth.DEG_TO_RAD;
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        Level level = entity.level();

        for (LegRig rig : LEGS) {
            GeoBone leg = this.getBone(rig.bone()).orElse(null);
            if (leg == null) {
                continue;
            }

            // Three legs move one after another, with a long planted phase and
            // a lifted reach-forward phase. The large stride sells the scale.
            float phase = (time * 0.018F + rig.phase()) % 1.0F;
            float strideBlocks;
            float liftPixels = 0.0F;
            float swing = 0.0F;
            if (phase < 0.25F) {
                float swingProgress = phase / 0.25F;
                strideBlocks = Mth.lerp(swingProgress, -5.0F, 5.0F);
                liftPixels = (float) Math.sin(swingProgress * Math.PI) * 6.4F;
                swing = (float) Math.sin(swingProgress * Math.PI);
            } else {
                float stanceProgress = (phase - 0.25F) / 0.75F;
                strideBlocks = Mth.lerp(stanceProgress, 5.0F, -5.0F);
            }

            double baseX = rig.x() * MODEL_TO_BLOCK;
            double baseZ = rig.z() * MODEL_TO_BLOCK;
            double footWorldX = entity.getX() + baseX * cos - baseZ * sin - Math.sin(yaw) * strideBlocks;
            double footWorldZ = entity.getZ() + baseX * sin + baseZ * cos + Math.cos(yaw) * strideBlocks;
            BlockPos footColumn = BlockPos.containing(footWorldX, entity.getY(), footWorldZ);
            if (!level.hasChunkAt(footColumn)) {
                continue;
            }

            int surfaceY = level.getHeight(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    footColumn.getX(),
                    footColumn.getZ()
            );
            double verticalGap = surfaceY - entity.getY();
            if (Math.abs(verticalGap) > 9.0D) {
                continue;
            }

            float targetFootY = (float) (verticalGap * BLOCK_TO_MODEL);
            float verticalCorrection = Mth.clamp(targetFootY - rig.y(), -14.0F, 14.0F);
            float localStridePixels = strideBlocks * BLOCK_TO_MODEL;

            // The parent moves the entire leg. Its long inner strut flexes separately,
            // which keeps the three supports from behaving like rigid poles.
            leg.setPosZ(leg.getPosZ() + localStridePixels);
            leg.setPosY(leg.getPosY() + verticalCorrection + liftPixels);
            leg.setRotX(leg.getRotX() + swing * 0.12F);

            GeoBone flex = this.getBone(rig.flexBone()).orElse(null);
            if (flex != null) {
                flex.setRotZ(flex.getRotZ() + swing * 0.16F);
                flex.setRotX(flex.getRotX() - swing * 0.08F);
            }
        }
    }

    private static Player findNearestPlayer(TripodEntity entity) {
        AABB searchBox = entity.getBoundingBox().inflate(96.0D, 64.0D, 96.0D);
        return entity.level().getEntitiesOfClass(
                        Player.class,
                        searchBox,
                        player -> player.isAlive() && !player.isSpectator()
                )
                .stream()
                .min((a, b) -> Double.compare(entity.distanceToSqr(a), entity.distanceToSqr(b)))
                .orElse(null);
    }

    private record LegRig(String bone, String flexBone, float x, float y, float z, float phase) {
    }
}