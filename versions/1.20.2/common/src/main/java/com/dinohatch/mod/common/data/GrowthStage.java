package com.dinohatch.mod.common.data;

public enum GrowthStage {
    HATCHLING(0, 18000, 0.45F, 0.55D, "Hatchling"),
    JUVENILE(18000, 42000, 0.85F, 0.78D, "Juvenile"),
    SUB_ADULT(42000, 72000, 1.20F, 0.95D, "Sub-Adult"),
    ADULT(72000, 108000, 1.65F, 1.15D, "Adult"),
    ELDER(108000, 144000, 2.10F, 1.45D, "Elder"),
    APEX_ANCIENT(144000, 144000, 2.50F, 1.75D, "Apex Ancient");

    private final int minTicks;
    private final int nextStageTicks;
    private final float scale;
    private final double statMultiplier;
    private final String displayName;

    GrowthStage(int minTicks, int nextStageTicks, float scale, double statMultiplier, String displayName) {
        this.minTicks = minTicks;
        this.nextStageTicks = nextStageTicks;
        this.scale = scale;
        this.statMultiplier = statMultiplier;
        this.displayName = displayName;
    }

    public int getMinTicks() {
        return minTicks;
    }

    public int getNextStageTicks() {
        return nextStageTicks;
    }

    public float getScale() {
        return scale;
    }

    public double getStatMultiplier() {
        return statMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canAttackSmallMobs() {
        return this != HATCHLING;
    }

    public boolean canMount() {
        return ordinal() >= ADULT.ordinal();
    }

    public boolean isAtLeast(GrowthStage other) {
        return this.ordinal() >= other.ordinal();
    }

    public static GrowthStage fromAgeTicks(int ageTicks, boolean wellFedForElder) {
        if (ageTicks >= APEX_ANCIENT.minTicks && wellFedForElder) {
            return APEX_ANCIENT;
        }
        if (ageTicks >= ELDER.minTicks && wellFedForElder) {
            return ELDER;
        }
        if (ageTicks >= ADULT.minTicks) {
            return ADULT;
        }
        if (ageTicks >= SUB_ADULT.minTicks) {
            return SUB_ADULT;
        }
        if (ageTicks >= JUVENILE.minTicks) {
            return JUVENILE;
        }
        return HATCHLING;
    }

    public float getProgressToNext(int ageTicks) {
        if (this == APEX_ANCIENT) {
            return 1.0F;
        }
        int span = nextStageTicks - minTicks;
        if (span <= 0) {
            return 1.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (float) (ageTicks - minTicks) / (float) span));
    }
}
