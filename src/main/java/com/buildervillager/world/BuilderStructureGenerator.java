package com.buildervillager.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class BuilderStructureGenerator {
    private static final int RADIUS = 9;
    private static final int CLEAR_HEIGHT = 18;
    private static final int FILL_DEPTH = 6;
    private static final int MAX_PATH_STEPS = 24;

    public static void build(ServerLevel level, BlockPos origin, Direction facing, BuilderPlan plan) {
        if (plan == null) {
            return;
        }

        Direction dir = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.NORTH;

        switch (plan) {
            case LEVEL_TERRAIN -> levelTerrain(level, origin, dir);
            case HOUSE_LV1 -> buildHouse(level, origin, dir, 1);
            case HOUSE_LV2 -> buildHouse(level, origin, dir, 2);
            case HOUSE_LV3 -> buildHouse(level, origin, dir, 3);
            case WALL_LV1 -> buildWall(level, origin, dir, 1);
            case WALL_LV2 -> buildWall(level, origin, dir, 2);
            case WALL_LV3 -> buildWall(level, origin, dir, 3);
            case REDSTONE_GATE -> buildRedstoneGate(level, origin, dir);
        }
    }

    // Llama a este método desde BuilderVillagerEntity.executeBuild para que el aldeano se mueva y trabaje
    public static void animateBuilder(PathfinderMob builder, BlockPos targetPos) {
        if (builder == null || targetPos == null) {
            return;
        }
        builder.getNavigation().moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D, 1.1D);
        builder.getLookControl().setLookAt(targetPos.getX() + 0.5D, targetPos.getY() + 1.0D, targetPos.getZ() + 0.5D);
        builder.swing(InteractionHand.MAIN_HAND);
    }

    private static void levelTerrain(ServerLevel level, BlockPos origin, Direction facing) {
        int baseY = origin.getY() - 1;

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int targetX = origin.getX() + dx;
                int targetZ = origin.getZ() + dz;

                for (int y = baseY + 1; y <= baseY + CLEAR_HEIGHT; y++) {
                    BlockPos pos = new BlockPos(targetX, y, targetZ);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                BlockPos floorPos = new BlockPos(targetX, baseY, targetZ);
                level.setBlock(floorPos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);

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

        buildPathToWaterIfElevated(level, origin, facing, baseY);
    }

    private static void buildPathToWaterIfElevated(ServerLevel level, BlockPos origin, Direction facing, int baseY) {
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
                        level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                if (descends) {
                    BlockState stair = Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, facing);
                    level.setBlock(pathPos, stair, 3);
                } else {
                    level.setBlock(pathPos, Blocks.COBBLESTONE.defaultBlockState(), 3);
                }

                BlockPos supportPos = pathPos.below();
                if (level.getBlockState(supportPos).isAir() || level.getBlockState(supportPos).liquid()) {
                    level.setBlock(supportPos, Blocks.COBBLESTONE.defaultBlockState(), 3);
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

    private static void buildHouse(ServerLevel level, BlockPos origin, Direction facing, int houseLevel) {
        BlockPos start = origin.relative(facing, 4);
        Direction side = facing.getClockWise();

        int halfSize = switch (houseLevel) {
            case 2 -> 3; // 7x7
            case 3 -> 4; // 9x9
            default -> 2; // 5x5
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
        BlockState doorBlock = switch (houseLevel) {
            case 2 -> Blocks.SPRUCE_DOOR;
            case 3 -> Blocks.DARK_OAK_DOOR;
            default -> Blocks.OAK_DOOR;
        };

        for (int s = -halfSize; s <= halfSize; s++) {
            for (int f = 0; f <= halfSize * 2; f++) {
                BlockPos baseCell = start.relative(facing, f).relative(side, s);
                level.setBlock(baseCell.below(), floorBlock, 3);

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
                        level.setBlock(pos, doorState, 3);
                    } else if (isCorner) {
                        level.setBlock(pos, pillarBlock, 3);
                    } else if (isWindow) {
                        level.setBlock(pos, Blocks.GLASS_PANE.defaultBlockState(), 3);
                    } else if (isWall) {
                        level.setBlock(pos, wallBlock, 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                level.setBlock(baseCell.above(wallHeight), floorBlock, 3);
            }
        }

        // Camas completas (1 en Lv1, 3 en Lv2, 5 en Lv3)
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
            placeBed(level, footPos, facing);
        }

        int chestsToPlace = switch (houseLevel) {
            case 2 -> 2;
            case 3 -> 4;
            default -> 1;
        };
        for (int c = 0; c < chestsToPlace; c++) {
            int chestSide = -1 + c;
            BlockPos chestPos = start.relative(facing, halfSize * 2 - 1).relative(side, chestSide);
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        }

        if (houseLevel >= 2) {
            level.setBlock(start.relative(facing, 2).relative(side, halfSize - 1), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
            level.setBlock(start.relative(facing, 3).relative(side, halfSize - 1), Blocks.FURNACE.defaultBlockState(), 3);
        }
        if (houseLevel == 3) {
            level.setBlock(start.relative(facing, halfSize).relative(side, 0).above(wallHeight - 1), Blocks.LANTERN.defaultBlockState(), 3);
        }
    }

    private static void placeBed(ServerLevel level, BlockPos footPos, Direction facing) {
        BlockPos headPos = footPos.relative(facing);
        BlockState footState = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, facing)
                .setValue(BedBlock.PART, BedPart.FOOT);
        BlockState headState = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, facing)
                .setValue(BedBlock.PART, BedPart.HEAD);

        level.setBlock(footPos, footState, 3);
        level.setBlock(headPos, headState, 3);
    }

    private static void buildWall(ServerLevel level, BlockPos origin, Direction facing, int wallLevel) {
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
                level.setBlock(base.above(y), mainBlock, 3);
            }
            if (Math.abs(s) % 2 == 0) {
                level.setBlock(base.above(height), trimBlock, 3);
            }
        }
    }

    private static void buildRedstoneGate(ServerLevel level, BlockPos origin, Direction facing) {
        BlockPos center = origin.relative(facing, 3);
        Direction side = facing.getClockWise();

        for (int y = 0; y <= 3; y++) {
            level.setBlock(center.relative(side, -2).above(y), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            level.setBlock(center.relative(side, 2).above(y), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }
        for (int s = -2; s <= 2; s++) {
            level.setBlock(center.relative(side, s).above(4), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        }

        level.setBlock(center.above(4), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(center.relative(side, 2).above(1), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);

        for (int s = -1; s <= 1; s++) {
            for (int y = 0; y <= 2; y++) {
                level.setBlock(center.relative(side, s).above(y), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }
}
