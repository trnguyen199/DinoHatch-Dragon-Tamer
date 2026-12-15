package com.dinohatch.mod.client.screen;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.EggRarity;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModItems;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class DinoGuideScreen extends Screen {
    private static final int BOOK_W = 368;
    private static final int BOOK_H = 220;

    @Nullable
    private DinoSpecies selectedSpecies = null;
    private final Map<DinoSpecies, BaseDinoEntity> previewCache = new EnumMap<>(DinoSpecies.class);

    public DinoGuideScreen() {
        super(new TranslationTextComponent("item.dinohatch.dino_compendium"));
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

        addButton(new Button(left + 14, top + 34, 156, 20,
                new TranslationTextComponent("gui.dinohatch.guide.overview"),
                b -> selectedSpecies = null));

        DinoSpecies[] speciesList = DinoSpecies.values();
        for (int i = 0; i < speciesList.length; i++) {
            final DinoSpecies sp = speciesList[i];
            ITextComponent label = new StringTextComponent("[" + sp.getRarity().getDisplayName() + "] " + sp.getDisplayName())
                    .withStyle(sp.getRarity().getChatColor());
            addButton(new Button(left + 14, top + 60 + i * 24, 156, 20, label, b -> selectedSpecies = sp));
        }

        addButton(new Button(left + BOOK_W - 24, top + 8, 16, 16,
                new StringTextComponent("X"), b -> onClose()));
    }

    @Override
    public void renderBackground(MatrixStack gui) {
        super.renderBackground(gui);
        int left = (this.width - BOOK_W) / 2;
        int top = (this.height - BOOK_H) / 2;

        AbstractGui.fill(gui, left, top, left + BOOK_W, top + BOOK_H, 0xFF3E2616);
        renderOutline(gui, left, top, BOOK_W, BOOK_H, 0xFF1D1008);
        AbstractGui.fill(gui, left + 6, top + 6, left + BOOK_W / 2 - 2, top + BOOK_H - 6, 0xFFEAD9B7);
        AbstractGui.fill(gui, left + BOOK_W / 2 + 2, top + 6, left + BOOK_W - 6, top + BOOK_H - 6, 0xFFF2E5C9);
        AbstractGui.fill(gui, left + BOOK_W / 2 - 2, top + 6, left + BOOK_W / 2 + 2, top + BOOK_H - 6, 0xFF8C6E4A);

        this.font.draw(gui, new TranslationTextComponent("gui.dinohatch.guide.title"), left + 16, top + 14, 0xFF3B2010);
        this.font.draw(gui, new TranslationTextComponent("gui.dinohatch.guide.craft_note"), left + 14, top + 186, 0xFF5E4530);
        this.font.draw(gui, new TranslationTextComponent("gui.dinohatch.guide.amber_note"), left + 14, top + 196, 0xFF8A4B08);

        if (selectedSpecies == null) {
            renderOverviewPage(gui, left + BOOK_W / 2 + 12, top + 16);
        } else {
            renderSpeciesPage(gui, left + BOOK_W / 2 + 12, top + 16, selectedSpecies);
        }
    }

    @Override
    public void render(MatrixStack gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private void renderOverviewPage(MatrixStack gui, int x, int y) {
        this.font.draw(gui, new TranslationTextComponent("gui.dinohatch.guide.mining_header"), x, y, 0xFF4A2511);
        this.font.draw(gui, "Y = 0 .. 45 (Iron Pickaxe+)", x, y + 14, 0xFF2B2118);
        this.font.draw(gui, "Best Biomes (2x Ore Rate):", x, y + 26, 0xFF4A2511);
        this.font.draw(gui, "Jungle, Swamp, Desert, Ocean", x, y + 36, 0xFF1E5C2E);

        this.font.draw(gui, "Ore Loot Table:", x, y + 54, 0xFF4A2511);
        this.font.draw(gui, "45% Crushed Fossil (5x5 Fert.)", x, y + 66, 0xFF332920);
        this.font.draw(gui, "25% Amber Shard (-30% Incub.)", x, y + 76, 0xFF9E5A00);
        this.font.draw(gui, "12% Ancient Claw (Bleeding)", x, y + 86, 0xFF7A1E1E);
        this.font.draw(gui, "10% Petrified Scale (3D Armor)", x, y + 96, 0xFF4F3E32);
        this.font.draw(gui, " 5% Ancient Heart (Stat Boost)", x, y + 106, 0xFF991A42);
        this.font.draw(gui, " 3% Dormant Egg (3D Egg)", x, y + 116, 0xFF1F5478);

        this.font.draw(gui, "Egg Rarity & Incubation:", x, y + 134, 0xFF4A2511);
        this.font.draw(gui, "Common (72%): 1.0x time", x, y + 146, 0xFF1B7A28);
        this.font.draw(gui, "Rare (25%): 1.35x - 1.50x time", x, y + 156, 0xFF1068A8);
        this.font.draw(gui, "Mythic (3%): 1.85x time", x, y + 166, 0xFFB56A00);
        this.font.draw(gui, "Growth: 6 Stages (0.45x->2.5x)", x, y + 182, 0xFF3B2010);
    }

    private void renderSpeciesPage(MatrixStack gui, int x, int y, DinoSpecies sp) {
        ItemStack eggStack = DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), sp);
        Minecraft.getInstance().getItemRenderer().renderGuiItem(eggStack, x, y - 2);
        this.font.draw(gui, sp.getDisplayName(), x + 20, y, 0xFF2E180A);

        EggRarity rarity = sp.getRarity();
        String badge = rarity.getDisplayName().toUpperCase() + " (" + sp.getDropWeight() + "% of eggs)";
        this.font.draw(gui, badge, x + 20, y + 10, darkenForParchment(rarity));

        int boxX = x + 2;
        int boxY = y + 24;
        int boxW = 152;
        int boxH = 74;
        AbstractGui.fill(gui, boxX, boxY, boxX + boxW, boxY + boxH, 0xFF1A1B1E);
        renderOutline(gui, boxX, boxY, boxW, boxH, 0xFF6B5335);

        BaseDinoEntity preview = getOrCreatePreview(sp);
        if (preview != null) {
            float scale;
            switch (sp) {
                case VELOCIRAPTOR:
                    scale = 19.0F;
                    break;
                case PLESIOSAUR:
                    scale = 13.5F;
                    break;
                case QUETZALCOATLUS:
                    scale = 11.0F;
                    break;
                case TYRANNOSAURUS:
                    scale = 12.5F;
                    break;
                case IGNIS_WYVERN:
                default:
                    scale = 11.5F;
                    break;
            }
            float spinYaw = (float) Math.sin((System.currentTimeMillis() % 7200L) / 1146.0D) * 45.0F;
            InventoryScreen.renderEntityInInventory(
                    boxX + boxW / 2,
                    boxY + boxH - 10,
                    Math.round(scale),
                    spinYaw,
                    -10.0F,
                    preview
            );
        }

        int sy = boxY + boxH + 6;
        this.font.draw(gui, String.format("Incubation: %.2fx base time", sp.getIncubationMultiplier()), x, sy, 0xFF5C2D0C);
        this.font.draw(gui, String.format("HP: %.0f  ATK: %.0f  %s", sp.getBaseHealth(), sp.getBaseAttackDamage(),
                sp.getLocomotionType().name()), x, sy + 11, 0xFF2B2118);
        this.font.draw(gui, "Diet: " + formatDiet(sp), x, sy + 22, 0xFF2B2118);
        this.font.draw(gui, "Where: " + getFindTip(sp), x, sy + 33, 0xFF1F5478);
        this.font.draw(gui, "Skill [R]: " + getSkillTip(sp), x, sy + 46, 0xFF7A1E1E);
        this.font.draw(gui, "Max Stage: Apex Ancient (2.5x)", x, sy + 59, 0xFF4A2511);
    }

    private static void renderOutline(MatrixStack stack, int x, int y, int width, int height, int color) {
        AbstractGui.fill(stack, x, y, x + width, y + 1, color);
        AbstractGui.fill(stack, x, y + height - 1, x + width, y + height, color);
        AbstractGui.fill(stack, x, y + 1, x + 1, y + height - 1, color);
        AbstractGui.fill(stack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    private static int darkenForParchment(EggRarity rarity) {
        switch (rarity) {
            case COMMON:
                return 0xFF157A25;
            case RARE:
                return 0xFF0E649E;
            case MYTHIC:
            default:
                return 0xFFB86000;
        }
    }

    private static String formatDiet(DinoSpecies sp) {
        switch (sp.getDietType()) {
            case CARNIVORE:
                return "Raw Meat";
            case PISCIVORE:
                return "Raw Fish";
            case CARNIVORE_OR_FISH:
            default:
                return "Meat, Fish & Apples";
        }
    }

    private static String getFindTip(DinoSpecies sp) {
        switch (sp) {
            case VELOCIRAPTOR:
                return "Jungle / Desert ores";
            case PLESIOSAUR:
                return "Ocean / Swamp ores";
            case QUETZALCOATLUS:
                return "Jungle / Deep ores";
            case TYRANNOSAURUS:
                return "Desert / Deep Y=0..45";
            case IGNIS_WYVERN:
            default:
                return "Fossil Ores (3% Mythic!)";
        }
    }

    private static String getSkillTip(DinoSpecies sp) {
        switch (sp) {
            case VELOCIRAPTOR:
                return "High Jump + Pack Stun";
            case PLESIOSAUR:
                return "Water Breath + Surge";
            case QUETZALCOATLUS:
                return "High Flight + 15 Cargo";
            case TYRANNOSAURUS:
                return "Fear Roar (-30% Armor)";
            case IGNIS_WYVERN:
            default:
                return "Fireball + Lava Immune";
        }
    }

    @Nullable
    private BaseDinoEntity getOrCreatePreview(DinoSpecies sp) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        return previewCache.computeIfAbsent(sp, s -> {
            BaseDinoEntity e = ModEntities.getEntityType(s).create(mc.level);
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
