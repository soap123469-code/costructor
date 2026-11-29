package com.buildervillager.entity;

import com.buildervillager.menu.BuilderMenu;
import com.buildervillager.world.BuilderPlan;
import com.buildervillager.world.BuilderStructureGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

public class BuilderVillagerEntity extends PathfinderMob implements MenuProvider {
    private static final int BLOCKS_PER_STEP = 6;
    private static final int STEP_INTERVAL_TICKS = 3;

    private final Deque> buildQueue = new ArrayDeque<>();
    private Direction activeFacing = Direction.NORTH;
    private int workCooldown = 0;

    public BuilderVillagerEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new MoveControl(this);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        GroundPathNavigation nav = new GroundPathNavigation(this, level);
        nav.setCanOpenDoors(true);
        nav.setCanFloat(true);
        return nav;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Aldeano Constructor");
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, this, buf -> buf.writeInt(this.getId()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new BuilderMenu(containerId, inventory, this);
    }

    public void executeBuild(ServerPlayer player, BuilderPlan plan) {
        if (!(this.level() instanceof ServerLevel serverLevel) || plan == null) {
            return;
        }

        Direction dir = this.getDirection().getAxis().isHorizontal() ? this.getDirection() : Direction.NORTH;
        this.activeFacing = dir;
        this.buildQueue.clear();

        // Genera la lista ordenada de bloques a colocar/limpiar para que el aldeano avance sobre ellos
        this.buildQueue.addAll(BuilderStructureGenerator.collectPlanSteps(serverLevel, this.blockPosition(), dir, plan));
        this.workCooldown = 0;

        if (!this.buildQueue.isEmpty()) {
            BlockPos firstTarget = this.buildQueue.peekFirst().getKey();
            moveToward(firstTarget);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide || this.buildQueue.isEmpty()) {
            return;
        }

        if (this.workCooldown > 0) {
            this.workCooldown--;
            return;
        }

        this.workCooldown = STEP_INTERVAL_TICKS;
        ServerLevel serverLevel = (ServerLevel) this.level();
        BlockPos lastTarget = null;

        for (int i = 0; i < BLOCKS_PER_STEP && !this.buildQueue.isEmpty(); i++) {
            Map.Entry<BlockPos, BlockState> entry = this.buildQueue.pollFirst();
            if (entry != null) {
                BlockPos targetPos = entry.getKey();
                BlockState targetState = entry.getValue();
                serverLevel.setBlock(targetPos, targetState, 3);
                lastTarget = targetPos;
            }
        }

        if (lastTarget != null) {
            this.getLookControl().setLookAt(
                    lastTarget.getX() + 0.5D,
                    lastTarget.getY() + 0.5D,
                    lastTarget.getZ() + 0.5D
            );
            this.swing(InteractionHand.MAIN_HAND);

            // Solo camina hacia el bloque si está a más de 3 bloques de distancia, para no trabarse
            if (this.blockPosition().distSqr(lastTarget) > 9.0D) {
                moveToward(lastTarget);
            }
        }
    }

    private void moveToward(BlockPos pos) {
        this.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1.15D);
    }
}
