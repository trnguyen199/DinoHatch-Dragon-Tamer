package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.menu.FeedingTroughMenu;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

public class FeedingTroughScreen extends ContainerScreen<FeedingTroughMenu> {
    public FeedingTroughScreen(FeedingTroughMenu menu, PlayerInventory playerInventory, ITextComponent title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 133;
        this.inventoryLabelY = 39;
    }

    @Override
    protected void renderBg(MatrixStack gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        AbstractGui.fill(gui, x, y, x + imageWidth, y + imageHeight, 0xFF33261B);
        renderOutline(gui, x, y, imageWidth, imageHeight, 0xFF7A5A3E);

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

    private static void drawSlotBox(MatrixStack gui, int x, int y) {
        AbstractGui.fill(gui, x, y, x + 18, y + 18, 0xFF241B13);
        renderOutline(gui, x, y, 18, 18, 0xFF110C08);
    }

    private static void renderOutline(MatrixStack stack, int x, int y, int width, int height, int color) {
        AbstractGui.fill(stack, x, y, x + width, y + 1, color);
        AbstractGui.fill(stack, x, y + height - 1, x + width, y + height, color);
        AbstractGui.fill(stack, x, y + 1, x + 1, y + height - 1, color);
        AbstractGui.fill(stack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    @Override
    public void render(MatrixStack gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
