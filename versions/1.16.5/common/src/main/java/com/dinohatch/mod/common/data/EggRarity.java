package com.dinohatch.mod.common.data;

import net.minecraft.util.text.TextFormatting;

public enum EggRarity {
    COMMON("common", "Common", TextFormatting.GREEN, 0xFF55FF55),
    RARE("rare", "Rare", TextFormatting.AQUA, 0xFF55CCFF),
    MYTHIC("mythic", "Mythic", TextFormatting.GOLD, 0xFFFFAA00);

    private final String id;
    private final String displayName;
    private final TextFormatting chatColor;
    private final int rgbColor;

    EggRarity(String id, String displayName, TextFormatting chatColor, int rgbColor) {
        this.id = id;
        this.displayName = displayName;
        this.chatColor = chatColor;
        this.rgbColor = rgbColor;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public TextFormatting getChatColor() {
        return chatColor;
    }

    public int getRgbColor() {
        return rgbColor;
    }
}
