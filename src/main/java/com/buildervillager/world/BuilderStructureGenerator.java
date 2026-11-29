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
                    BlockPos basePos = origin.offset(x, -1, z);
                    level.setBlock(basePos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                    for (int y = 0; y <= 2; y++) {
                        BlockPos abovePos = origin.offset(x, y, z);
                        if (!level.getBlockState(abovePos).isAir()) {
                            level.setBlock(abovePos, Blocks.AIR.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }
}
