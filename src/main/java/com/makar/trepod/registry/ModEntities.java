package com.makar.trepod.registry;

import com.makar.trepod.TrepodMod;
import com.makar.trepod.entity.TripodEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TrepodMod.MOD_ID);

    public static final RegistryObject<EntityType<TripodEntity>> TRIPOD = ENTITY_TYPES.register(
            "tripod",
            () -> EntityType.Builder.<TripodEntity>of(TripodEntity::new, MobCategory.MONSTER)
                    .sized(8.0F, 34.0F)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build(TrepodMod.MOD_ID + ":tripod")
    );

    private ModEntities() {
    }
}
