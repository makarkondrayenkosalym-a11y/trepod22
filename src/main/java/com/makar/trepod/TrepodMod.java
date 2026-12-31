package com.makar.trepod;

import com.makar.trepod.registry.ModEntities;
import com.makar.trepod.registry.ModItems;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

@Mod(TrepodMod.MOD_ID)
public final class TrepodMod {
    public static final String MOD_ID = "trepod";

    public TrepodMod() {
        GeckoLib.initialize();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        ModItems.ITEMS.register(modBus);
        modBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TRIPOD.get(), com.makar.trepod.entity.TripodEntity.createAttributes().build());
    }
}
