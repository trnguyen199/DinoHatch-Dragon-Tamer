package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.menu.IncubatorMenu;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;

public class IncubatorScreen extends ContainerScreen<IncubatorMenu> {
    public IncubatorScreen(IncubatorMenu menu, PlayerInventory playerInventory, ITextComponent title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(MatrixStack gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        AbstractGui.fill(gui, x, y, x + imageWidth, y + imageHeight, 0xFF2B2826);
        renderOutline(gui, x, y, imageWidth, imageHeight, 0xFF6B5B4A);
        AbstractGui.fill(gui, x + 4, y + 4, x + imageWidth - 4, y + 78, 0xFF1F1D1C);

        drawSlotBox(gui, x + 55, y + 16);
        drawSlotBox(gui, x + 55, y + 52);
        drawSlotBox(gui, x + 115, y + 34);

        AbstractGui.fill(gui, x + 58, y + 36, x + 70, y + 50, 0xFF121010);
        int fuelH = menu.getScaledFuel(14);
        if (fuelH > 0) {
            int flameColor = menu.isAmberActive() ? 0xFFFFAA22 : 0xFFFF5511;
            AbstractGui.fill(gui, x + 58, y + 50 - fuelH, x + 70, y + 50, flameColor);
        }

        AbstractGui.fill(gui, x + 78, y + 39, x + 110, y + 48, 0xFF121010);
        renderOutline(gui, x + 78, y + 39, 32, 9, 0xFF554A40);
        int progW = menu.getScaledProgress(30);
        if (progW > 0) {
            int barColor = menu.isAmberActive() ? 0xFFFFC13B : 0xFF47C77A;
            AbstractGui.fill(gui, x + 79, y + 40, x + 79 + progW, y + 47, barColor);
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gui, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 7 + col * 18, y + 141);
        }
    }

    private static void drawSlotBox(MatrixStack gui, int x, int y) {
        AbstractGui.fill(gui, x, y, x + 18, y + 18, 0xFF3A3532);
        renderOutline(gui, x, y, 18, 18, 0xFF141211);
    }

    private static void renderOutline(MatrixStack stack, int x, int y, int width, int height, int color) {
        AbstractGui.fill(stack, x, y, x + width, y + 1, color);
        AbstractGui.fill(stack, x, y + height - 1, x + width, y + height, color);
        AbstractGui.fill(stack, x, y + 1, x + 1, y + height - 1, color);
        AbstractGui.fill(stack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    @Override
    protected void renderLabels(MatrixStack gui, int mouseX, int mouseY) {
        this.font.draw(gui, this.title, 8, 6, 0xFFE8D8B8);
        int pct = menu.getMaxProgress() > 0
                ? (int) Math.min(100L, ((long) menu.getProgress() * 100L) / menu.getMaxProgress())
                : 0;
        String status = pct + "%";
        if (menu.isAmberActive()) {
            status += " (+30% Amber)";
        }
        this.font.draw(gui, status, 78, 25, 0xFFFFCC66);
        ItemStack egg = menu.getSlot(0).getItem();
        if (!egg.isEmpty()) {
            DinoSpecies sp = DormantEggItem.getEggData(egg).species();
            this.font.draw(gui, sp.getRarity().getDisplayName() + " (" + sp.getIncubationMultiplier() + "x)",
                    78, 53, sp.getRarity().getRgbColor());
            if (menu.getBurnTime() > 0) {
                int secs = menu.getRemainingSeconds();
                String eta = String.format("%d:%02d", secs / 60, secs % 60);
                this.font.draw(gui, eta, 78, 63, 0xFFB8C4CC);
            }
        }
        this.font.draw(gui, this.inventory.getDisplayName(), 8, 72, 0xFFB0A89E);
    }

    @Override
    public void render(MatrixStack gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
