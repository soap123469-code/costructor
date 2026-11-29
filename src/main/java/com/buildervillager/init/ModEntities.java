package com.buildervillager.init;

import com.buildervillager.BuilderVillagerMod;
import com.buildervillager.entity.BuilderVillagerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BuilderVillagerMod.MODID);

    public static final RegistryObject<EntityType<BuilderVillagerEntity>> BUILDER_VILLAGER =
            ENTITIES.register("builder_villager", () -> EntityType.Builder.of(BuilderVillagerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .build("builder_villager"));
}
