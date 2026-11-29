package com.buildervillager.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BuilderStructureGenerator {
    private static final int RADIUS = 6;
    private static final int CLEAR_HEIGHT = 24;
    private static final int FILL_DEPTH = 6;

    public static void build(ServerLevel level, BlockPos origin, Direction facing, BuilderPlan plan) {
        if (plan == null) {
            return;
        }

        switch (plan) {
            case LEVEL_TERRAIN -> levelTerrain(level, origin);

            // Agrega o renombra los casos según los valores de tu BuilderPlan.java
            case HOUSE -> buildHouse(level, origin, facing);
            case WALL -> buildWall(level, origin, facing);
            case TOWER -> buildTower(level, origin, facing);
            case ROAD -> buildRoad(level, origin, facing);

            default -> {
                // TODO: Pega aquí lógica extra si agregas más opciones a BuilderPlan
            }
        }
    }

    private static void levelTerrain(ServerLevel level, BlockPos origin) {
        int baseY = origin.getY() - 1;

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                int targetX = origin.getX() + x;
                int targetZ = origin.getZ() + z;

                // 1. Recortar montaña / colina por encima del nivel del suelo
                for (int y = baseY + 1; y <= baseY + CLEAR_HEIGHT; y++) {
                    BlockPos pos = new BlockPos(targetX, y, targetZ);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                // 2. Colocar superficie nivelada en baseY
                BlockPos floorPos = new BlockPos(targetX, baseY, targetZ);
                level.setBlock(floorPos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);

                // 3. Rellenar huecos o barrancos debajo de baseY
                for (int d = 1; d <= FILL_DEPTH; d++) {
                    BlockPos belowPos = new BlockPos(targetX, baseY - d, targetZ);
                    BlockState belowState = level.getBlockState(belowPos);
                    if (belowState.isAir() || belowState.liquid()) {
                        BlockState filler = d <= 3
                                ? Blocks.DIRT.defaultBlockState()
                                : Blocks.STONE.defaultBlockState();
                        level.setBlock(belowPos, filler, 3);
                    }
                }
            }
        }
    }

    private static void buildHouse(ServerLevel level, BlockPos origin, Direction facing) {
        // TODO: Pega aquí tu código de construcción de casa
    }

    private static void buildWall(ServerLevel level, BlockPos origin, Direction facing) {
        // TODO: Pega aquí tu código de construcción de muralla
    }

    private static void buildTower(ServerLevel level, BlockPos origin, Direction facing) {
        // TODO: Pega aquí tu código de construcción de torre
    }

    private static void buildRoad(ServerLevel level, BlockPos origin, Direction facing) {
        // TODO: Pega aquí tu código de construcción de camino
    }
}
