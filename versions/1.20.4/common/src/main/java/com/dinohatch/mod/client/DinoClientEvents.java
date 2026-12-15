package com.dinohatch.mod.client;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.item.DinoCompendiumItem;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModItems;
import com.dinohatch.mod.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

public class DinoClientEvents {
    private static boolean lastJump = false;
    private static boolean lastDescend = false;
    private static boolean lastDash = false;
    private static int lastMountedId = -1;

    public static void init() {
        DinoCompendiumItem.clientOpenHook = () -> Minecraft.getInstance().setScreen(new com.dinohatch.mod.client.screen.DinoGuideScreen());
    }

    public static void registerItemColors(BiConsumer<ItemColor, Item> consumer) {
        consumer.accept((stack, tintIndex) -> {
            DinoEggData data = DormantEggItem.getEggData(stack);
            return switch (tintIndex) {
                case 0 -> data.primaryColor();
                case 1 -> data.secondaryColor();
                default -> 0xFFFFFFFF;
            };
        }, ModItems.DORMANT_DRAGON_EGG.get());

        consumer.accept((stack, tintIndex) -> {
            DinoEggData data = HatchingEggItem.getEggData(stack);
            return switch (tintIndex) {
                case 0 -> data.primaryColor();
                case 1 -> data.secondaryColor();
                default -> 0xFFFFFFFF;
            };
        }, ModItems.HATCHING_DRAGON_EGG.get());
    }

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (mc.player.getVehicle() instanceof BaseDinoEntity dino && dino.isSaddled()) {
            boolean jump = mc.options.keyJump.isDown();
            boolean descend = DinoKeyMappings.DESCEND.isDown();
            boolean dash = mc.options.keySprint.isDown();
            boolean skill = DinoKeyMappings.SKILL.consumeClick();

            dino.setClientRiderInputs(jump, descend, dash);
            boolean changed = dino.getId() != lastMountedId || jump != lastJump || descend != lastDescend || dash != lastDash;
            boolean activeKeepAlive = (jump || descend || dash) && mc.player.tickCount % 5 == 0;
            if (changed || skill || activeKeepAlive) {
                Services.PLATFORM.sendToServer(new DinoRideInputPayload(dino.getId(), jump, descend, dash, skill));
                lastMountedId = dino.getId();
                lastJump = jump;
                lastDescend = descend;
                lastDash = dash;
            }
        } else if (lastMountedId != -1) {
            lastMountedId = -1;
            lastJump = false;
            lastDescend = false;
            lastDash = false;
        }
    }

    public static void onRenderHud(GuiGraphics gui) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !(mc.player.getVehicle() instanceof BaseDinoEntity dino)) {
            return;
        }

        int x = 10;
        int y = 10;
        int w = 208;
        int h = 58;

        gui.fill(x, y, x + w, y + h, 0xB416181A);
        gui.renderOutline(x, y, w, h, 0xFF7A6A4E);

        String title = dino.getDisplayName().getString() + " [" + dino.getGrowthStage().getDisplayName() + "]";
        String clippedTitle = mc.font.plainSubstrByWidth(title, w - 12);
        gui.drawString(mc.font, clippedTitle, x + 6, y + 5, 0xFFFFD88A, false);

        int barW = w - 12;
        float hpRatio = Math.max(0.0F, Math.min(1.0F, dino.getHealth() / Math.max(1.0F, dino.getMaxHealth())));
        gui.fill(x + 6, y + 17, x + 6 + barW, y + 23, 0xFF2B1111);
        gui.fill(x + 6, y + 17, x + 6 + Math.round(barW * hpRatio), y + 23, 0xFFD93838);

        float hungerRatio = Math.max(0.0F, Math.min(1.0F, dino.getHunger() / 100.0F));
        gui.fill(x + 6, y + 26, x + 6 + barW, y + 32, 0xFF2B2211);
        gui.fill(x + 6, y + 26, x + 6 + Math.round(barW * hungerRatio), y + 32,
                dino.isStarvingAlert() ? 0xFFE67E22 : 0xFFF1C40F);

        int cd = dino.getSkillCooldown();
        String skillText;
        int skillColor;
        if (dino.isStarvingAlert()) {
            skillText = "Skill: LOW HUNGER";
            skillColor = 0xFFE67E22;
        } else if (cd > 0) {
            skillText = String.format("Skill [R]: %.1fs", cd / 20.0F);
            skillColor = 0xFFFF8866;
        } else {
            skillText = "Skill [R]: READY";
            skillColor = 0xFF66EE88;
        }
        gui.drawString(mc.font, skillText, x + 6, y + 35, skillColor, false);

        if (dino.isFlying()) {
            String badge = "FLYING";
            gui.drawString(mc.font, badge, x + w - 6 - mc.font.width(badge), y + 35, 0xFF66CCFF, false);
        } else if (dino.isInWater() && dino.getSpecies().getLocomotionType() == DinoSpecies.LocomotionType.AQUATIC) {
            String badge = "DIVING";
            gui.drawString(mc.font, badge, x + w - 6 - mc.font.width(badge), y + 35, 0xFF55E6D6, false);
        }

        DinoSpecies.LocomotionType loco = dino.getSpecies().getLocomotionType();
        String hint = switch (loco) {
            case AERIAL -> "[Space] Up  [X] Down  [R] Skill";
            case AQUATIC -> "[Space] Up  [X] Dive  [R] Surge";
            case TERRESTRIAL -> "[Space] Jump  [Ctrl] Dash  [R] Skill";
        };
        gui.drawString(mc.font, hint, x + 6, y + 46, 0xFFB8C4CC, false);
    }
}
