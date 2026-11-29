package com.buildervillager.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public class BuilderStructureGenerator {
    public static void build(ServerLevel level, BlockPos origin, Direction facing, BuilderPlan plan) {
        if (plan == BuilderPlan.LEVEL_TERRAIN) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    level.setBlock(origin.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                }
            }
        }
    }
}
