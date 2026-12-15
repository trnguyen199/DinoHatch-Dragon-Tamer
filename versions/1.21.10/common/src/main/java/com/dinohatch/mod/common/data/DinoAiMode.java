package com.dinohatch.mod.common.data;

public enum DinoAiMode {
    FOLLOW("Follow"),
    STAY("Stay"),
    WANDER("Wander");

    private final String displayName;

    DinoAiMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public DinoAiMode next() {
        DinoAiMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static DinoAiMode byIndex(int idx) {
        DinoAiMode[] values = values();
        return values[Math.floorMod(idx, values.length)];
    }
}
