package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.menu.DinoMenu;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.platform.Services;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class DinoScreen extends AbstractContainerScreen<DinoMenu> {
    private EditBox nameBox;
    private Button aiModeButton;

    public DinoScreen(DinoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 294;
        this.imageHeight = 222;
    }

    @Override
    protected void init() {
        super.init();
        BaseDinoEntity dino = menu.getDino();

        String currentName = dino.hasCustomName() && dino.getCustomName() != null
                ? dino.getCustomName().getString()
                : dino.getSpecies().getDisplayName();

        this.nameBox = new EditBox(this.font, leftPos + 10, topPos + 106, 58, 16, Component.literal("Name"));
        this.nameBox.setMaxLength(24);
        this.nameBox.setValue(currentName);
        this.nameBox.moveCursorToStart(false);
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.literal("OK"), btn -> {
            Services.PLATFORM.sendToServer(new DinoRenamePayload(dino.getId(), nameBox.getValue()));
        }).bounds(leftPos + 70, topPos + 106, 20, 16).build());

        this.aiModeButton = Button.builder(getAiModeLabel(dino), btn -> {
            Services.PLATFORM.sendToServer(new DinoCycleAiPayload(dino.getId()));
        }).bounds(leftPos + 195, topPos + 40, 90, 16).build();
        this.addRenderableWidget(this.aiModeButton);
    }

    private Component getAiModeLabel(BaseDinoEntity dino) {
        return Component.literal("AI: " + dino.getAiMode().getDisplayName());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (aiModeButton != null) {
            aiModeButton.setMessage(getAiModeLabel(menu.getDino()));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (nameBox != null && nameBox.isFocused()) {
            if (keyCode == 257 || keyCode == 335) { // Enter
                Services.PLATFORM.sendToServer(new DinoRenamePayload(menu.getDino().getId(), nameBox.getValue()));
                nameBox.setFocused(false);
                return true;
            }
            if (nameBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        BaseDinoEntity dino = menu.getDino();

        // Outer prehistoric slate panel
        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF232528);
        gui.renderOutline(x, y, imageWidth, imageHeight, 0xFF7A6A4E);

        // Left Column: 3D Model Preview box
        gui.fill(x + 10, y + 18, x + 90, y + 102, 0xFF141618);
        gui.renderOutline(x + 10, y + 18, 80, 84, 0xFF4C453B);

        // Render rotating 3D entity inside clipped preview box
        float angle = (System.currentTimeMillis() % 7200L) / 20.0F;
        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(angle));
        Quaternionf cam = new Quaternionf().rotateX((float) Math.toRadians(10.0F));
        float speciesFactor = switch (dino.getSpecies()) {
            case IGNIS_WYVERN, QUETZALCOATLUS -> 1.65F;
            case PLESIOSAUR -> 1.25F;
            case TYRANNOSAURUS -> 1.15F;
            case VELOCIRAPTOR -> 0.90F;
        };
        float previewScale = Math.max(6.5F, 24.0F / (Math.max(0.5F, dino.getGrowthStage().getScale()) * speciesFactor));
        gui.enableScissor(x + 11, y + 19, x + 89, y + 101);
        InventoryScreen.renderEntityInInventory(
                gui,
                x + 50.0F,
                y + 84.0F,
                Math.round(previewScale),
                new Vector3f(0.0F, 0.25F, 0.0F),
                pose,
                cam,
                dino
        );
        gui.disableScissor();

        // Middle Column: Survival Stats box
        gui.fill(x + 94, y + 18, x + 190, y + 122, 0xFF191B1E);
        gui.renderOutline(x + 94, y + 18, 96, 104, 0xFF4C453B);

        // Health bar
        float hpRatio = Math.max(0.0F, Math.min(1.0F, dino.getHealth() / Math.max(1.0F, dino.getMaxHealth())));
        drawBar(gui, x + 99, y + 36, 86, 8, hpRatio, 0xFFD93838);

        // Hunger bar
        float hungerRatio = Math.max(0.0F, Math.min(1.0F, dino.getHunger() / 100.0F));
        int hungerColor = dino.isStarvingAlert() ? 0xFFE67E22 : 0xFFF1C40F;
        drawBar(gui, x + 99, y + 60, 86, 8, hungerRatio, hungerColor);

        // Growth bar
        GrowthStage stage = dino.getGrowthStage();
        float growthRatio = stage.getProgressToNext(dino.getAgeTicks());
        drawBar(gui, x + 99, y + 84, 86, 8, growthRatio, 0xFF2ECC71);

        // Right Column: Equipment & Cargo
        drawSlotBox(gui, x + 197, y + 19); // Saddle
        drawSlotBox(gui, x + 219, y + 19); // Armor

        if (dino.getSpecies().hasCargoInventory()) {
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 5; col++) {
                    drawSlotBox(gui, x + 195 + col * 18, y + 67 + row * 18);
                }
            }
        }

        // Player Inventory & Hotbar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gui, x + 66 + col * 18, y + 137 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 66 + col * 18, y + 195);
        }
    }

    private void drawBar(GuiGraphics gui, int x, int y, int width, int height, float ratio, int color) {
        gui.fill(x, y, x + width, y + height, 0xFF0E0F10);
        gui.renderOutline(x, y, width, height, 0xFF3E3B36);
        int fillW = Math.round((width - 2) * ratio);
        if (fillW > 0) {
            gui.fill(x + 1, y + 1, x + 1 + fillW, y + height - 1, color);
        }
    }

    private void drawSlotBox(GuiGraphics gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF34363A);
        gui.renderOutline(x, y, 18, 18, 0xFF111214);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        BaseDinoEntity dino = menu.getDino();
        gui.drawString(font, dino.getDisplayName(), 10, 6, 0xFFFFD88A, false);

        // Middle Column labels
        gui.drawString(font, String.format("HP: %.0f/%.0f", dino.getHealth(), dino.getMaxHealth()), 98, 25, 0xFFFFAAAA, false);
        gui.drawString(font, String.format("Hunger: %.0f/100", dino.getHunger()), 98, 49, 0xFFFFE599, false);
        GrowthStage stage = dino.getGrowthStage();
        int pct = Math.round(stage.getProgressToNext(dino.getAgeTicks()) * 100.0F);
        gui.drawString(font, stage.getDisplayName(), 97, 73, 0xFFA3F7B5, false);
        String pctStr = pct + "%";
        gui.drawString(font, pctStr, 188 - font.width(pctStr), 73, 0xFFA3F7B5, false);
        String locoAndBoost = dino.getSpecies().getLocomotionType().name();
        if (dino.getHeartBoosts() > 0) {
            locoAndBoost += " +" + dino.getHeartBoosts() + "\u2665";
        }
        gui.drawString(font, locoAndBoost, 98, 102, 0xFF9EB3C2, false);

        // Right Column labels
        gui.drawString(font, "Gear", 244, 24, 0xFFCCCCCC, false);
        if (dino.getSpecies().hasCargoInventory()) {
            gui.drawString(font, "Cargo", 196, 58, 0xFFCCCCCC, false);
        }
        gui.drawString(font, playerInventoryTitle, 67, 127, 0xFFA0A0A0, false);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui, mouseX, mouseY, partialTick);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
