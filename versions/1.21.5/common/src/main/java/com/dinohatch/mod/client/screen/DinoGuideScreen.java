package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.EggRarity;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;

public class DinoGuideScreen extends Screen {
    private static final int BOOK_W = 368;
    private static final int BOOK_H = 220;

    @Nullable
    private DinoSpecies selectedSpecies = null; // null = Mining & Overview page
    private final Map<DinoSpecies, BaseDinoEntity> previewCache = new EnumMap<>(DinoSpecies.class);

    public DinoGuideScreen() {
        super(Component.translatable("item.dinohatch.dino_compendium"));
    }

    public DinoGuideScreen(@Nullable DinoSpecies initialSpecies) {
        this();
        this.selectedSpecies = initialSpecies;
    }

    @Override
    protected void init() {
        super.init();
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        // Overview button
        addRenderableWidget(Button.builder(Component.translatable("gui.dinohatch.guide.overview"), b -> selectedSpecies = null)
                .bounds(left + 14, top + 34, 156, 20)
                .build());

        // 5 Species buttons
        DinoSpecies[] speciesList = DinoSpecies.values();
        for (int i = 0; i < speciesList.length; i++) {
            DinoSpecies sp = speciesList[i];
            Component label = Component.literal("[" + sp.getRarity().getDisplayName() + "] " + sp.getDisplayName())
                    .withStyle(sp.getRarity().getChatColor());
            addRenderableWidget(Button.builder(label, b -> selectedSpecies = sp)
                    .bounds(left + 14, top + 60 + i * 24, 156, 20)
                    .build());
        }

        addRenderableWidget(Button.builder(Component.literal("X"), b -> onClose())
                .bounds(left + BOOK_W - 24, top + 8, 16, 16)
                .build());
    }

    @Override
    public void renderBackground(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(gui, mouseX, mouseY, partialTick);
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        // Leather book cover & parchment pages
        gui.fill(left, top, left + BOOK_W, top + BOOK_H, 0xFF3E2616);
        gui.renderOutline(left, top, BOOK_W, BOOK_H, 0xFF1D1008);
        gui.fill(left + 6, top + 6, left + BOOK_W / 2 - 2, top + BOOK_H - 6, 0xFFEAD9B7);
        gui.fill(left + BOOK_W / 2 + 2, top + 6, left + BOOK_W - 6, top + BOOK_H - 6, 0xFFF2E5C9);
        // Book spine shadow
        gui.fill(left + BOOK_W / 2 - 2, top + 6, left + BOOK_W / 2 + 2, top + BOOK_H - 6, 0xFF8C6E4A);

        // Left page header
        gui.drawString(font, Component.translatable("gui.dinohatch.guide.title"), left + 16, top + 14, 0xFF3B2010, false);
        gui.drawString(font, Component.translatable("gui.dinohatch.guide.craft_note"), left + 14, top + 186, 0xFF5E4530, false);
        gui.drawString(font, Component.translatable("gui.dinohatch.guide.amber_note"), left + 14, top + 196, 0xFF8A4B08, false);

        if (selectedSpecies == null) {
            renderOverviewPage(gui, left + BOOK_W / 2 + 12, top + 16);
        } else {
            renderSpeciesPage(gui, left + BOOK_W / 2 + 12, top + 16, selectedSpecies);
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private void renderOverviewPage(GuiGraphics gui, int x, int y) {
        gui.drawString(font, Component.translatable("gui.dinohatch.guide.mining_header"), x, y, 0xFF4A2511, false);
        gui.drawString(font, "Y = -64 .. 45 (Iron Pickaxe+)", x, y + 14, 0xFF2B2118, false);
        gui.drawString(font, "Best Biomes (2x Ore Rate):", x, y + 26, 0xFF4A2511, false);
        gui.drawString(font, "Jungle, Swamp, Desert, Ocean", x, y + 36, 0xFF1E5C2E, false);

        gui.drawString(font, "Ore Loot Table:", x, y + 54, 0xFF4A2511, false);
        gui.drawString(font, "45% Crushed Fossil (5x5 Fert.)", x, y + 66, 0xFF332920, false);
        gui.drawString(font, "25% Amber Shard (-30% Incub.)", x, y + 76, 0xFF9E5A00, false);
        gui.drawString(font, "12% Ancient Claw (Bleeding)", x, y + 86, 0xFF7A1E1E, false);
        gui.drawString(font, "10% Petrified Scale (3D Armor)", x, y + 96, 0xFF4F3E32, false);
        gui.drawString(font, " 5% Ancient Heart (Stat Boost)", x, y + 106, 0xFF991A42, false);
        gui.drawString(font, " 3% Dormant Egg (3D Egg)", x, y + 116, 0xFF1F5478, false);

        gui.drawString(font, "Egg Rarity & Incubation:", x, y + 134, 0xFF4A2511, false);
        gui.drawString(font, "Common (72%): 1.0x time", x, y + 146, 0xFF1B7A28, false);
        gui.drawString(font, "Rare (25%): 1.35x - 1.50x time", x, y + 156, 0xFF1068A8, false);
        gui.drawString(font, "Mythic (3%): 1.85x time", x, y + 166, 0xFFB56A00, false);
        gui.drawString(font, "Growth: 6 Stages (0.45x->2.5x)", x, y + 182, 0xFF3B2010, false);
    }

    private void renderSpeciesPage(GuiGraphics gui, int x, int y, DinoSpecies sp) {
        // Species Header + 3D Egg Icon
        ItemStack eggStack = DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), sp);
        gui.renderItem(eggStack, x, y - 2);
        gui.drawString(font, sp.getDisplayName(), x + 20, y, 0xFF2E180A, false);

        EggRarity rarity = sp.getRarity();
        String badge = rarity.getDisplayName().toUpperCase() + " (" + sp.getDropWeight() + "% of eggs)";
        gui.drawString(font, badge, x + 20, y + 10, darkenForParchment(rarity), false);

        // 3D Live Entity Preview Window
        int boxX = x + 2;
        int boxY = y + 24;
        int boxW = 152;
        int boxH = 74;
        gui.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xFF1A1B1E);
        gui.renderOutline(boxX, boxY, boxW, boxH, 0xFF6B5335);

        BaseDinoEntity preview = getOrCreatePreview(sp);
        if (preview != null) {
            float angle = (System.currentTimeMillis() % 7200L) / 20.0F;
            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(angle));
            Quaternionf cam = new Quaternionf().rotateX((float) Math.toRadians(12.0F));
            float scale = switch (sp) {
                case VELOCIRAPTOR -> 19.0F;
                case PLESIOSAUR -> 13.5F;
                case QUETZALCOATLUS -> 11.0F;
                case TYRANNOSAURUS -> 12.5F;
                case IGNIS_WYVERN -> 11.5F;
            };
            gui.enableScissor(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH - 1);
            InventoryScreen.renderEntityInInventory(
                    gui,
                    boxX + boxW / 2.0F,
                    boxY + boxH - 10.0F,
                    scale,
                    new Vector3f(0.0F, 0.25F, 0.0F),
                    pose,
                    cam,
                    preview
            );
            gui.disableScissor();
        }

        int sy = boxY + boxH + 6;
        gui.drawString(font, String.format("Incubation: %.2fx base time", sp.getIncubationMultiplier()), x, sy, 0xFF5C2D0C, false);
        gui.drawString(font, String.format("HP: %.0f  ATK: %.0f  %s", sp.getBaseHealth(), sp.getBaseAttackDamage(),
                sp.getLocomotionType().name()), x, sy + 11, 0xFF2B2118, false);
        gui.drawString(font, "Diet: " + formatDiet(sp), x, sy + 22, 0xFF2B2118, false);
        gui.drawString(font, "Where: " + getFindTip(sp), x, sy + 33, 0xFF1F5478, false);
        gui.drawString(font, "Skill [R]: " + getSkillTip(sp), x, sy + 46, 0xFF7A1E1E, false);
        gui.drawString(font, "Max Stage: Apex Ancient (2.5x)", x, sy + 59, 0xFF4A2511, false);
    }

    private static int darkenForParchment(EggRarity rarity) {
        return switch (rarity) {
            case COMMON -> 0xFF157A25;
            case RARE -> 0xFF0E649E;
            case MYTHIC -> 0xFFB86000;
        };
    }

    private static String formatDiet(DinoSpecies sp) {
        return switch (sp.getDietType()) {
            case CARNIVORE -> "Raw Meat";
            case PISCIVORE -> "Raw Fish";
            case CARNIVORE_OR_FISH -> "Meat, Fish & Apples";
        };
    }

    private static String getFindTip(DinoSpecies sp) {
        return switch (sp) {
            case VELOCIRAPTOR -> "Jungle / Desert ores";
            case PLESIOSAUR -> "Ocean / Swamp ores";
            case QUETZALCOATLUS -> "Jungle / Deep ores";
            case TYRANNOSAURUS -> "Desert / Deep Y=-64..45";
            case IGNIS_WYVERN -> "Fossil Ores (3% Mythic!)";
        };
    }

    private static String getSkillTip(DinoSpecies sp) {
        return switch (sp) {
            case VELOCIRAPTOR -> "High Jump + Pack Stun";
            case PLESIOSAUR -> "Water Breath + Surge";
            case QUETZALCOATLUS -> "High Flight + 15 Cargo";
            case TYRANNOSAURUS -> "Fear Roar (-30% Armor)";
            case IGNIS_WYVERN -> "Fireball + Lava Immune";
        };
    }

    @Nullable
    private BaseDinoEntity getOrCreatePreview(DinoSpecies sp) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        return previewCache.computeIfAbsent(sp, s -> {
            BaseDinoEntity e = ModEntities.getEntityType(s).create(mc.level, EntitySpawnReason.LOAD);
            if (e != null) {
                e.setAgeTicks(GrowthStage.ADULT.getMinTicks());
                e.refreshGrowthAndModifiers();
            }
            return e;
        });
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
