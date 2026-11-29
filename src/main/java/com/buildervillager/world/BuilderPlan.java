package com.buildervillager.world;

public enum BuilderPlan {
    HOUSE("Casa Básica"),
    WALL_LV1("Muro Nivel 1"),
    REDSTONE_GATE("Puerta Redstone"),
    LEVEL_TERRAIN("Nivelar Terreno");

    private final String displayName;

    BuilderPlan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
