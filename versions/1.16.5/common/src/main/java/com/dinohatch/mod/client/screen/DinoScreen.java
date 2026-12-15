package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.menu.DinoMenu;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.platform.Services;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public class DinoScreen extends ContainerScreen<DinoMenu> {
    private TextFieldWidget nameBox;
    private Button aiModeButton;

    public DinoScreen(DinoMenu menu, PlayerInventory playerInventory, ITextComponent title) {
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

        this.nameBox = new TextFieldWidget(this.font, leftPos + 10, topPos + 106, 58, 16, new StringTextComponent("Name"));
        this.nameBox.setMaxLength(24);
        this.nameBox.setValue(currentName);
        this.nameBox.moveCursorToStart();
        this.addButton(this.nameBox);

        this.addButton(new Button(leftPos + 70, topPos + 106, 20, 16, new StringTextComponent("OK"), btn ->
                Services.PLATFORM.sendToServer(new DinoRenamePayload(dino.getId(), nameBox.getValue()))));

        this.aiModeButton = new Button(leftPos + 195, topPos + 40, 90, 16, getAiModeLabel(dino), btn ->
                Services.PLATFORM.sendToServer(new DinoCycleAiPayload(dino.getId())));
        this.addButton(this.aiModeButton);
    }

    private ITextComponent getAiModeLabel(BaseDinoEntity dino) {
        return new StringTextComponent("AI: " + dino.getAiMode().getDisplayName());
    }

    @Override
    public void tick() {
        super.tick();
        if (nameBox != null) {
            nameBox.tick();
        }
        if (aiModeButton != null) {
            aiModeButton.setMessage(getAiModeLabel(menu.getDino()));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (nameBox != null && nameBox.isFocused()) {
            if (keyCode == 257 || keyCode == 335) {
                Services.PLATFORM.sendToServer(new DinoRenamePayload(menu.getDino().getId(), nameBox.getValue()));
                nameBox.setFocus(false);
                return true;
            }
            if (nameBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(MatrixStack gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        BaseDinoEntity dino = menu.getDino();

        AbstractGui.fill(gui, x, y, x + imageWidth, y + imageHeight, 0xFF232528);
        renderOutline(gui, x, y, imageWidth, imageHeight, 0xFF7A6A4E);

        AbstractGui.fill(gui, x + 10, y + 18, x + 90, y + 102, 0xFF141618);
        renderOutline(gui, x + 10, y + 18, 80, 84, 0xFF4C453B);

        float speciesFactor;
        switch (dino.getSpecies()) {
            case IGNIS_WYVERN:
            case QUETZALCOATLUS:
                speciesFactor = 1.65F;
                break;
            case PLESIOSAUR:
                speciesFactor = 1.25F;
                break;
            case TYRANNOSAURUS:
                speciesFactor = 1.15F;
                break;
            case VELOCIRAPTOR:
            default:
                speciesFactor = 0.90F;
                break;
        }
        float previewScale = Math.max(6.5F, 24.0F / (Math.max(0.5F, dino.getGrowthStage().getScale()) * speciesFactor));
        InventoryScreen.renderEntityInInventory(
                x + 50,
                y + 84,
                Math.round(previewScale),
                (float) (x + 50 - mouseX),
                (float) (y + 52 - mouseY),
                dino
        );

        AbstractGui.fill(gui, x + 94, y + 18, x + 190, y + 122, 0xFF191B1E);
        renderOutline(gui, x + 94, y + 18, 96, 104, 0xFF4C453B);

        float hpRatio = Math.max(0.0F, Math.min(1.0F, dino.getHealth() / Math.max(1.0F, dino.getMaxHealth())));
        drawBar(gui, x + 99, y + 36, 86, 8, hpRatio, 0xFFD93838);

        float hungerRatio = Math.max(0.0F, Math.min(1.0F, dino.getHunger() / 100.0F));
        int hungerColor = dino.isStarvingAlert() ? 0xFFE67E22 : 0xFFF1C40F;
        drawBar(gui, x + 99, y + 60, 86, 8, hungerRatio, hungerColor);

        GrowthStage stage = dino.getGrowthStage();
        float growthRatio = stage.getProgressToNext(dino.getAgeTicks());
        drawBar(gui, x + 99, y + 84, 86, 8, growthRatio, 0xFF2ECC71);

        drawSlotBox(gui, x + 197, y + 19);
        drawSlotBox(gui, x + 219, y + 19);

        if (dino.getSpecies().hasCargoInventory()) {
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 5; col++) {
                    drawSlotBox(gui, x + 195 + col * 18, y + 67 + row * 18);
                }
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gui, x + 66 + col * 18, y + 137 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gui, x + 66 + col * 18, y + 195);
        }
    }

    private static void drawBar(MatrixStack gui, int x, int y, int width, int height, float ratio, int color) {
        AbstractGui.fill(gui, x, y, x + width, y + height, 0xFF0E0F10);
        renderOutline(gui, x, y, width, height, 0xFF3E3B36);
        int fillW = Math.round((width - 2) * ratio);
        if (fillW > 0) {
            AbstractGui.fill(gui, x + 1, y + 1, x + 1 + fillW, y + height - 1, color);
        }
    }

    private static void drawSlotBox(MatrixStack gui, int x, int y) {
        AbstractGui.fill(gui, x, y, x + 18, y + 18, 0xFF34363A);
        renderOutline(gui, x, y, 18, 18, 0xFF111214);
    }

    private static void renderOutline(MatrixStack stack, int x, int y, int width, int height, int color) {
        AbstractGui.fill(stack, x, y, x + width, y + 1, color);
        AbstractGui.fill(stack, x, y + height - 1, x + width, y + height, color);
        AbstractGui.fill(stack, x, y + 1, x + 1, y + height - 1, color);
        AbstractGui.fill(stack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    @Override
    protected void renderLabels(MatrixStack gui, int mouseX, int mouseY) {
        BaseDinoEntity dino = menu.getDino();
        this.font.draw(gui, dino.getDisplayName(), 10, 6, 0xFFFFD88A);

        this.font.draw(gui, String.format("HP: %.0f/%.0f", dino.getHealth(), dino.getMaxHealth()), 98, 25, 0xFFFFAAAA);
        this.font.draw(gui, String.format("Hunger: %.0f/100", dino.getHunger()), 98, 49, 0xFFFFE599);
        GrowthStage stage = dino.getGrowthStage();
        int pct = Math.round(stage.getProgressToNext(dino.getAgeTicks()) * 100.0F);
        this.font.draw(gui, stage.getDisplayName(), 97, 73, 0xFFA3F7B5);
        String pctStr = pct + "%";
        this.font.draw(gui, pctStr, 188 - font.width(pctStr), 73, 0xFFA3F7B5);
        String locoAndBoost = dino.getSpecies().getLocomotionType().name();
        if (dino.getHeartBoosts() > 0) {
            locoAndBoost += " +" + dino.getHeartBoosts() + "\u2665";
        }
        this.font.draw(gui, locoAndBoost, 98, 102, 0xFF9EB3C2);

        this.font.draw(gui, "Gear", 244, 24, 0xFFCCCCCC);
        if (dino.getSpecies().hasCargoInventory()) {
            this.font.draw(gui, "Cargo", 196, 58, 0xFFCCCCCC);
        }
        this.font.draw(gui, this.inventory.getDisplayName(), 67, 127, 0xFFA0A0A0);
    }

    @Override
    public void render(MatrixStack gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
