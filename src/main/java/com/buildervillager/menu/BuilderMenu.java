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

    public BuilderMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, getEntity(inv, extraData));
    }

    public BuilderMenu(int containerId, Inventory inv, BuilderVillagerEntity builder) {
        super(ModMenus.BUILDER_MENU.get(), containerId);
        this.builder = builder;
    }

    private static BuilderVillagerEntity getEntity(Inventory inv, FriendlyByteBuf data) {
        Entity entity = inv.player.level().getEntity(data.readInt());
        return entity instanceof BuilderVillagerEntity villager ? villager : null;
    }

    public BuilderVillagerEntity getBuilder() {
        return builder;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return builder != null && builder.isAlive() && player.distanceToSqr(builder) < 64.0D;
    }
}
