package com.buildervillager.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BuildStep {
    private final BlockPos pos;
    private final BlockState state;

    public BuildStep(BlockPos pos, BlockState state) {
        this.pos = pos;
        this.state = state;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }
}
