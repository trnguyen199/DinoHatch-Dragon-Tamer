package com.dinohatch.mod.common.data;

import net.minecraft.ChatFormatting;

public enum EggRarity {
    COMMON("common", "Common", ChatFormatting.GREEN, 0xFF55FF55),
    RARE("rare", "Rare", ChatFormatting.AQUA, 0xFF55CCFF),
    MYTHIC("mythic", "Mythic", ChatFormatting.GOLD, 0xFFFFAA00);

    private final String id;
    private final String displayName;
    private final ChatFormatting chatColor;
    private final int rgbColor;

    EggRarity(String id, String displayName, ChatFormatting chatColor, int rgbColor) {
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

    public ChatFormatting getChatColor() {
        return chatColor;
    }

    public int getRgbColor() {
        return rgbColor;
    }
}
