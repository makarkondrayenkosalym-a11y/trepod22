package com.makar.trepod.client;

import com.makar.trepod.TrepodMod;
import com.makar.trepod.entity.TripodEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class TripodModel extends GeoModel<TripodEntity> {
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
}
