package com.buildervillager.event;

import com.buildervillager.BuilderVillagerMod;
import com.buildervillager.entity.BuilderVillagerEntity;
import com.buildervillager.init.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuilderVillagerMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BUILDER_VILLAGER.get(), BuilderVillagerEntity.createAttributes().build());
    }
}
