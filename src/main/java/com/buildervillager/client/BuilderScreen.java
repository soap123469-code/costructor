package com.buildervillager.client;

import com.buildervillager.menu.BuilderMenu;
import com.buildervillager.network.BuildStructurePacket;
import com.buildervillager.network.NetworkHandler;
import com.buildervillager.world.BuilderPlan;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BuilderScreen extends AbstractContainerScreen<BuilderMenu> {
    public BuilderScreen(BuilderMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        int yOffset = 25;
        for (BuilderPlan plan : BuilderPlan.values()) {
            this.addRenderableWidget(Button.builder(Component.literal(plan.getDisplayName()), btn -> {
                int targetId = this.menu.getEntityId();
                if (targetId != -1) {
                    NetworkHandler.INSTANCE.sendToServer(new BuildStructurePacket(targetId, plan));
                    this.onClose();
                }
            }).bounds(this.leftPos + 20, this.topPos + yOffset, 136, 20).build());
            yOffset += 26;
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, 0xCC1E1E1E);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
