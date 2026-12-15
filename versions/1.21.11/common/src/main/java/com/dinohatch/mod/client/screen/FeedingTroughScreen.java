package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.menu.FeedingTroughMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FeedingTroughScreen extends AbstractContainerScreen<FeedingTroughMenu> {
    public FeedingTroughScreen(FeedingTroughMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 133;
        this.inventoryLabelY = 39;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF33261B);
        gui.renderOutline(x, y, imageWidth, imageHeight, 0xFF7A5A3E);

        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 7 + col * 18, y + 19);
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gui, x + 7 + col * 18, y + 50 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 7 + col * 18, y + 108);
        }
    }

    private void drawSlotBox(GuiGraphics gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF241B13);
        gui.renderOutline(x, y, 18, 18, 0xFF110C08);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui, mouseX, mouseY, partialTick);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
