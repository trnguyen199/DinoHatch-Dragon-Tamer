package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.menu.IncubatorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    public IncubatorScreen(IncubatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Main panel
        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF2B2826);
        gui.submitOutline(x, y, imageWidth, imageHeight, 0xFF6B5B4A);
        gui.fill(x + 4, y + 4, x + imageWidth - 4, y + 78, 0xFF1F1D1C);

        // Slot frames: Egg (56,17), Fuel (56,53), Output (116,35)
        drawSlotBox(gui, x + 55, y + 16);
        drawSlotBox(gui, x + 55, y + 52);
        drawSlotBox(gui, x + 115, y + 34);

        // Fuel flame bar (x+57..71, y+36..50)
        gui.fill(x + 58, y + 36, x + 70, y + 50, 0xFF121010);
        int fuelH = menu.getScaledFuel(14);
        if (fuelH > 0) {
            int flameColor = menu.isAmberActive() ? 0xFFFFAA22 : 0xFFFF5511;
            gui.fill(x + 58, y + 50 - fuelH, x + 70, y + 50, flameColor);
        }

        // Incubation progress bar (x+78..110, y+39..48)
        gui.fill(x + 78, y + 39, x + 110, y + 48, 0xFF121010);
        gui.submitOutline(x + 78, y + 39, 32, 9, 0xFF554A40);
        int progW = menu.getScaledProgress(30);
        if (progW > 0) {
            int barColor = menu.isAmberActive() ? 0xFFFFC13B : 0xFF47C77A;
            gui.fill(x + 79, y + 40, x + 79 + progW, y + 47, barColor);
        }

        // Player inventory & hotbar slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gui, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 7 + col * 18, y + 141);
        }
    }

    private void drawSlotBox(GuiGraphics gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF3A3532);
        gui.submitOutline(x, y, 18, 18, 0xFF141211);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        gui.drawString(font, title, 8, 6, 0xFFE8D8B8, false);
        int pct = menu.getMaxProgress() > 0
                ? (int) Math.min(100L, ((long) menu.getProgress() * 100L) / menu.getMaxProgress())
                : 0;
        String status = pct + "%";
        if (menu.isAmberActive()) {
            status += " (+30% Amber)";
        }
        gui.drawString(font, status, 78, 25, 0xFFFFCC66, false);
        ItemStack egg = menu.getSlot(0).getItem();
        if (!egg.isEmpty()) {
            DinoSpecies sp = DormantEggItem.getEggData(egg).species();
            gui.drawString(font, sp.getRarity().getDisplayName() + " (" + sp.getIncubationMultiplier() + "x)",
                    78, 53, sp.getRarity().getRgbColor(), false);
            if (menu.getBurnTime() > 0) {
                int secs = menu.getRemainingSeconds();
                String eta = String.format("%d:%02d", secs / 60, secs % 60);
                gui.drawString(font, eta, 78, 63, 0xFFB8C4CC, false);
            }
        }
        gui.drawString(font, playerInventoryTitle, 8, 72, 0xFFB0A89E, false);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui, mouseX, mouseY, partialTick);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
