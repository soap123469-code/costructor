package com.buildervillager.menu;

import com.buildervillager.entity.BuilderVillagerEntity;
import com.buildervillager.init.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class BuilderMenu extends AbstractContainerMenu {
    private final BuilderVillagerEntity builder;
    private final int entityId;

    public BuilderMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, readEntityId(extraData));
    }

    private BuilderMenu(int containerId, Inventory inv, int entityId) {
        super(ModMenus.BUILDER_MENU.get(), containerId);
        this.entityId = entityId;
        Entity entity = inv.player.level().getEntity(entityId);
        this.builder = entity instanceof BuilderVillagerEntity villager ? villager : null;
    }

    public BuilderMenu(int containerId, Inventory inv, BuilderVillagerEntity builder) {
        super(ModMenus.BUILDER_MENU.get(), containerId);
        this.builder = builder;
        this.entityId = builder != null ? builder.getId() : -1;
    }

    private static int readEntityId(FriendlyByteBuf data) {
        return data != null ? data.readInt() : -1;
    }

    public BuilderVillagerEntity getBuilder() {
        return builder;
    }

    public int getEntityId() {
        if (this.builder != null) {
            return this.builder.getId();
        }
        return this.entityId;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (builder != null) {
            return builder.isAlive() && player.distanceToSqr(builder) < 64.0D;
        }
        return entityId != -1;
    }
}
