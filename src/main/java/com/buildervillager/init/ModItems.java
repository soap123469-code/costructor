package com.buildervillager.init;

import com.buildervillager.BuilderVillagerMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BuilderVillagerMod.MODID);

    public static final RegistryObject<Item> BUILDER_VILLAGER_SPAWN_EGG =
            ITEMS.register("builder_villager_spawn_egg",
                    () -> new ForgeSpawnEggItem(ModEntities.BUILDER_VILLAGER, 0x563C33, 0xBD8B72, new Item.Properties()));
}
