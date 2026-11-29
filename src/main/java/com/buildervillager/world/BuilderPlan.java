package com.buildervillager.world;

public enum BuilderPlan {
    LEVEL_TERRAIN("Nivelar Terreno"),
    HOUSE_LV1("Casa Nivel 1"),
    HOUSE_LV2("Casa Nivel 2"),
    HOUSE_LV3("Casa Nivel 3"),
    WALL_LV1("Muro Nivel 1"),
    WALL_LV2("Muro Nivel 2"),
    WALL_LV3("Muro Nivel 3"),
    REDSTONE_GATE("Puerta Redstone");

    private final String label;

    BuilderPlan(String label) {
        this.label = label;
    }

    public String getDisplayName() {
        return label;
    }

    public String getLabel() {
        return label;
    }
}
