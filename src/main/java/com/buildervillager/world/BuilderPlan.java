package com.buildervillager.world;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum BuilderPlan {
    LEVEL_TERRAIN("Nivelar Terreno", Items.DIRT, 16, 0, 0),

    // Casas con 3 niveles (1 aldeano -> 2-3 aldeanos -> 5 aldeanos)
    HOUSE_LV1("Casa Nivel 1 (1 Aldeano)", Items.OAK_PLANKS, 32, 1, 1),
    HOUSE_LV2("Casa Nivel 2 (2-3 Aldeanos)", Items.SPRUCE_PLANKS, 64, 3, 2),
    HOUSE_LV3("Casa Nivel 3 (5 Aldeanos)", Items.DARK_OAK_PLANKS, 128, 5, 3),

    // Muros con 3 niveles (aumenta altura y costo de materiales en cada mejora)
    WALL_LV1("Muro Nivel 1 (Altura 3)", Items.COBBLESTONE, 24, 0, 1),
    WALL_LV2("Muro Nivel 2 (Altura 5)", Items.STONE_BRICKS, 48, 0, 2),
    WALL_LV3("Muro Nivel 3 (Altura 7)", Items.DEEPSLATE_BRICKS, 96, 0, 3),

    REDSTONE_GATE("Puerta Redstone", Items.REDSTONE, 16, 0, 1);

    private final String displayName;
    private final Item materialItem;
    private final int materialCost;
    private final int villagerCapacity;
    private final int tier;

    BuilderPlan(String displayName, Item materialItem, int materialCost, int villagerCapacity, int tier) {
        this.displayName = displayName;
        this.materialItem = materialItem;
        this.materialCost = materialCost;
        this.villagerCapacity = villagerCapacity;
        this.tier = tier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Item getMaterialItem() {
        return materialItem;
    }

    public int getMaterialCost() {
        return materialCost;
    }

    public int getVillagerCapacity() {
        return villagerCapacity;
    }

    public int getTier() {
        return tier;
    }

    public boolean isHouse() {
        return this == HOUSE_LV1 || this == HOUSE_LV2 || this == HOUSE_LV3;
    }

    public boolean isWall() {
        return this == WALL_LV1 || this == WALL_LV2 || this == WALL_LV3;
    }
}
