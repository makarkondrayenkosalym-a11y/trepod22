package com.makar.trepod.registry;

import com.makar.trepod.TrepodMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TrepodMod.MOD_ID);

    public static final RegistryObject<Item> TRIPOD_SPAWN_EGG = ITEMS.register(
            "tripod_spawn_egg",
            () -> new SpawnEggItem(ModEntities.TRIPOD.get(), 0x24292B, 0xE56B24, new Item.Properties())
    );

    private ModItems() {
    }
}
