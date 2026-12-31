package com.makar.trepod.client;

import com.makar.trepod.entity.TripodEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class TripodRenderer extends GeoEntityRenderer<TripodEntity> {
    public TripodRenderer(EntityRendererProvider.Context context) {
        super(context, new TripodModel());
        this.shadowRadius = 7.0F;
        this.withScale(8.0F);
    }
}
