package com.buildervillager.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.List;

public class BuilderStructureGenerator {
    private static final int RADIUS = 9;
    private static final int CLEAR_HEIGHT = 18;
    private static final int FILL_DEPTH = 6;
    private static final int MAX_PATH_STEPS = 24;

    public static void build(ServerLevel level, BlockPos origin, Direction facing, BuilderPlan plan) {
        List<BuildStep> steps = collectPlanSteps(level, origin, facing, plan);
        for (BuildStep step : steps) {
            level.setBlock(step.getPos(), step.getState(), 3);
        }
    }

    public static List<BuildStep> collectPlanSteps(
            ServerLevel level,
            BlockPos origin,
            Direction facing,
            BuilderPlan plan
    ) {
        List<BuildStep> steps = new ArrayList<>();
        if (plan == null) {
            return steps;
        }

        Direction dir = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.NORTH;

        switch (plan) {
            case LEVEL_TERRAIN -> collectLevelTerrain(level, origin, dir, steps);
            case HOUSE_LV1 -> collectHouse(origin, dir, 1, steps);
            case HOUSE_LV2 -> collectHouse(origin, dir, 2, steps);
            case HOUSE_LV3 -> collectHouse(origin, dir, 3, steps);
            case WALL_LV1 -> collectWall(origin, dir, 1, steps);
            case WALL_LV2 -> collectWall(origin, dir, 2, steps);
            case WALL_LV3 -> collectWall(origin, dir, 3, steps);
            case REDSTONE_GATE -> collectRedstoneGate(origin, dir, steps);
        }

        return steps;
    }

    private static void addStep(List<BuildStep> steps, BlockPos pos, BlockState state) {
        steps.add(new BuildStep(pos, state));
    }

    private static void collectLevelTerrain(
            ServerLevel level,
            BlockPos origin,
            Direction facing,
            List<BuildStep> steps
    ) {
        int baseY = origin.getY() - 1;

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int targetX = origin.getX() + dx;
                int targetZ = origin.getZ() + dz;

                for (int y = baseY + 1; y <= baseY + CLEAR_HEIGHT; y++) {
                    BlockPos pos = new BlockPos(targetX, y, targetZ);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0) {
                        addStep(steps, pos, Blocks.AIR.defaultBlockState());
                    }
                }

                BlockPos floorPos = new BlockPos(targetX, baseY, targetZ);
                addStep(steps, floorPos, Blocks.GRASS_BLOCK.defaultBlockState());

                for (int d = 1; d <= FILL_DEPTH; d++) {
                    BlockPos belowPos = new BlockPos(targetX, baseY - d, targetZ);
                    BlockState belowState = level.getBlockState(belowPos);
                    if (belowState.isAir() || belowState.liquid()) {
                        BlockState filler = d <= 3
                                ? Blocks.DIRT.defaultBlockState()
                                : Blocks.STONE.defaultBlockState();
                        addStep(steps, belowPos, filler);
                    }
                }
            }
        }

        collectPathToWaterIfElevated(level, origin, facing, baseY, steps);
    }

    private static void collectPathToWaterIfElevated(
            ServerLevel level,
            BlockPos origin,
            Direction facing,
            int baseY,
            List<BuildStep> steps
    ) {
        Direction side = facing.getClockWise();
        BlockPos edgeStart = origin.relative(facing, RADIUS + 1).atY(baseY);
        Integer waterSurfaceY = findWaterSurfaceY(level, edgeStart, facing, MAX_PATH_STEPS);

        if (waterSurfaceY == null || waterSurfaceY >= baseY) {
            return;
        }

        int currentY = baseY;
        for (int step = 0; step < MAX_PATH_STEPS; step++) {
            BlockPos centerPos = edgeStart.relative(facing, step).atY(currentY);

            if (level.getFluidState(centerPos.above()).is(FluidTags.WATER)
                    || level.getBlockState(centerPos.above()).is(Blocks.WATER)) {
                break;
            }

            int nextY = (currentY > waterSurfaceY) ? currentY - 1 : currentY;
            boolean descends = nextY < currentY;

            for (int w = -1; w <= 1; w++) {
                BlockPos pathPos = centerPos.relative(side, w).atY(descends ? nextY : currentY);

                for (int h = 1; h <= 3; h++) {
                    BlockPos clearPos = pathPos.above(h);
                    if (!level.getBlockState(clearPos).isAir()) {
                        addStep(steps, clearPos, Blocks.AIR.defaultBlockState());
                    }
                }

                if (descends) {
                    BlockState stair = Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, facing);
                    addStep(steps, pathPos, stair);
                } else {
                    addStep(steps, pathPos, Blocks.COBBLESTONE.defaultBlockState());
                }

                BlockPos supportPos = pathPos.below();
                if (level.getBlockState(supportPos).isAir() || level.getBlockState(supportPos).liquid()) {
                    addStep(steps, supportPos, Blocks.COBBLESTONE.defaultBlockState());
                }
            }

            currentY = nextY;
        }
    }

    private static Integer findWaterSurfaceY(ServerLevel level, BlockPos start, Direction dir, int maxSteps) {
        for (int step = 0; step < maxSteps; step++) {
            BlockPos probeCol = start.relative(dir, step);
            for (int y = start.getY() - 1; y >= level.getMinBuildHeight() + 1; y--) {
                BlockPos pos = new BlockPos(probeCol.getX(), y, probeCol.getZ());
                if (level.getFluidState(pos).is(FluidTags.WATER)) {
                    return y;
                }
                if (!level.getBlockState(pos).isAir() && !level.getBlockState(pos).liquid()) {
                    break;
                }
            }
        }
        return null;
    }

    private static void collectHouse(
            BlockPos origin,
            Direction facing,
            int houseLevel,
            List<BuildStep> steps
    ) {
        BlockPos start = origin.relative(facing, 4);
        Direction side = facing.getClockWise();

        int halfSize = switch (houseLevel) {
            case 2 -> 3;
            case 3 -> 4;
            default -> 2;
        };
        int wallHeight = (houseLevel == 3) ? 5 : 4;

        BlockState floorBlock = switch (houseLevel) {
            case 2 -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            case 3 -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            default -> Blocks.OAK_PLANKS.defaultBlockState();
        };
        BlockState wallBlock = switch (houseLevel) {
            case 2 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 3 -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            default -> Blocks.COBBLESTONE.defaultBlockState();
        };
        BlockState pillarBlock = switch (houseLevel) {
            case 2 -> Blocks.SPRUCE_LOG.defaultBlockState();
            case 3 -> Blocks.DARK_OAK_LOG.defaultBlockState();
            default -> Blocks.OAK_LOG.defaultBlockState();
        };
        Block doorBlock = switch (houseLevel) {
            case 2 -> Blocks.SPRUCE_DOOR;
            case 3 -> Blocks.DARK_OAK_DOOR;
            default -> Blocks.OAK_DOOR;
        };

        for (int s = -halfSize; s <= halfSize; s++) {
            for (int f = 0; f <= halfSize * 2; f++) {
                BlockPos baseCell = start.relative(facing, f).relative(side, s);
                addStep(steps, baseCell.below(), floorBlock);

                for (int y = 0; y < wallHeight; y++) {
                    BlockPos pos = baseCell.above(y);
                    boolean isCorner = Math.abs(s) == halfSize && (f == 0 || f == halfSize * 2);
                    boolean isFrontDoor = f == 0 && s == 0 && y < 2;
                    boolean isWall = Math.abs(s) == halfSize || f == 0 || f == halfSize * 2;
                    boolean isWindow = isWall && !isCorner && y == 1 && (Math.abs(s) == 1 || f == halfSize);

                    if (isFrontDoor) {
                        DoubleBlockHalf half = (y == 0) ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER;
                        BlockState doorState = doorBlock.defaultBlockState()
                                .setValue(DoorBlock.FACING, facing)
                                .setValue(DoorBlock.HALF, half)
                                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
                        addStep(steps, pos, doorState);
                    } else if (isCorner) {
                        addStep(steps, pos, pillarBlock);
                    } else if (isWindow) {
                        addStep(steps, pos, Blocks.GLASS_PANE.defaultBlockState());
                    } else if (isWall) {
                        addStep(steps, pos, wallBlock);
                    } else {
                        addStep(steps, pos, Blocks.AIR.defaultBlockState());
                    }
                }

                addStep(steps, baseCell.above(wallHeight), floorBlock);
            }
        }

        int bedsToPlace = switch (houseLevel) {
            case 2 -> 3;
            case 3 -> 5;
            default -> 1;
        };

        int maxDepth = halfSize * 2 - 2;
        for (int b = 0; b < bedsToPlace; b++) {
            int col = b % 3;
            int row = b / 3;
            int offsetS = (col - 1) * 2;
            offsetS = Math.max(-halfSize + 1, Math.min(halfSize - 1, offsetS));
            int offsetF = Math.max(2, maxDepth - (row * 2));

            BlockPos footPos = start.relative(facing, offsetF).relative(side, offsetS);
            BlockPos headPos = footPos.relative(facing);
            addStep(steps, footPos, Blocks.RED_BED.defaultBlockState()
                    .setValue(BedBlock.FACING, facing)
                    .setValue(BedBlock.PART, BedPart.FOOT));
            addStep(steps, headPos, Blocks.RED_BED.defaultBlockState()
                    .setValue(BedBlock.FACING, facing)
                    .setValue(BedBlock.PART, BedPart.HEAD));
        }

        int chestsToPlace = switch (houseLevel) {
            case 2 -> 2;
            case 3 -> 4;
            default -> 1;
        };
        for (int c = 0; c < chestsToPlace; c++) {
            int chestSide = -1 + c;
            BlockPos chestPos = start.relative(facing, halfSize * 2 - 1).relative(side, chestSide);
            addStep(steps, chestPos, Blocks.CHEST.defaultBlockState());
        }

        if (houseLevel >= 2) {
            addStep(steps, start.relative(facing, 2).relative(side, halfSize - 1), Blocks.CRAFTING_TABLE.defaultBlockState());
            addStep(steps, start.relative(facing, 3).relative(side, halfSize - 1), Blocks.FURNACE.defaultBlockState());
        }
        if (houseLevel == 3) {
            addStep(steps, start.relative(facing, halfSize).relative(side, 0).above(wallHeight - 1), Blocks.LANTERN.defaultBlockState());
        }
    }

    private static void collectWall(
            BlockPos origin,
            Direction facing,
            int wallLevel,
            List<BuildStep> steps
    ) {
        BlockPos start = origin.relative(facing, 3);
        Direction side = facing.getClockWise();
        int halfLength = 5 + wallLevel;

        int height = switch (wallLevel) {
            case 2 -> 5;
            case 3 -> 7;
            default -> 3;
        };

        BlockState mainBlock = switch (wallLevel) {
            case 2 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 3 -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            default -> Blocks.COBBLESTONE.defaultBlockState();
        };

        BlockState trimBlock = switch (wallLevel) {
            case 2 -> Blocks.STONE_BRICK_WALL.defaultBlockState();
            case 3 -> Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState();
            default -> Blocks.COBBLESTONE_WALL.defaultBlockState();
        };

        for (int s = -halfLength; s <= halfLength; s++) {
            BlockPos base = start.relative(side, s);
            for (int y = 0; y < height; y++) {
                addStep(steps, base.above(y), mainBlock);
            }
            if (Math.abs(s) % 2 == 0) {
                addStep(steps, base.above(height), trimBlock);
            }
        }
    }

    private static void collectRedstoneGate(
            BlockPos origin,
            Direction facing,
            List<BuildStep> steps
    ) {
        BlockPos center = origin.relative(facing, 3);
        Direction side = facing.getClockWise();

        for (int y = 0; y <= 3; y++) {
            addStep(steps, center.relative(side, -2).above(y), Blocks.STONE_BRICKS.defaultBlockState());
            addStep(steps, center.relative(side, 2).above(y), Blocks.STONE_BRICKS.defaultBlockState());
        }
        for (int s = -2; s <= 2; s++) {
            addStep(steps, center.relative(side, s).above(4), Blocks.STONE_BRICKS.defaultBlockState());
        }

        addStep(steps, center.above(4), Blocks.REDSTONE_LAMP.defaultBlockState());
        addStep(steps, center.relative(side, 2).above(1), Blocks.REDSTONE_BLOCK.defaultBlockState());

        for (int s = -1; s <= 1; s++) {
            for (int y = 0; y <= 2; y++) {
                addStep(steps, center.relative(side, s).above(y), Blocks.AIR.defaultBlockState());
            }
        }
    }
}
