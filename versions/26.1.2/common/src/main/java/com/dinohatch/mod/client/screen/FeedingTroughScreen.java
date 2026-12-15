package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.menu.FeedingTroughMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FeedingTroughScreen extends AbstractContainerScreen<FeedingTroughMenu> {
    public FeedingTroughScreen(FeedingTroughMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 133);
        this.inventoryLabelY = 39;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(gui, mouseX, mouseY, partialTick);
        int x = leftPos;
        int y = topPos;

        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF33261B);
        gui.outline(x, y, imageWidth, imageHeight, 0xFF7A5A3E);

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

    private void drawSlotBox(GuiGraphicsExtractor gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF241B13);
        gui.outline(x, y, 18, 18, 0xFF110C08);
    }
}
