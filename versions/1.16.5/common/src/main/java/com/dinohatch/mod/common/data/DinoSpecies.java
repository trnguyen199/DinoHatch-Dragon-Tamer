package com.dinohatch.mod.common.data;

import com.mojang.serialization.Codec;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.IStringSerializable;

import java.util.Random;

public enum DinoSpecies implements IStringSerializable {
    VELOCIRAPTOR("velociraptor", "Velociraptor", EggRarity.COMMON, 40, 1.00F,
            LocomotionType.TERRESTRIAL, DietType.CARNIVORE,
            0xFF3B8C3A, 0xFFE5C93B, 42.0D, 0.36D, 7.0D, 0.0D, false, false),
    PLESIOSAUR("plesiosaur", "Plesiosaur", EggRarity.COMMON, 32, 1.00F,
            LocomotionType.AQUATIC, DietType.PISCIVORE,
            0xFF1BA39C, 0xFF0E5A6D, 65.0D, 0.20D, 8.0D, 0.42D, false, false),
    QUETZALCOATLUS("quetzalcoatlus", "Quetzalcoatlus", EggRarity.RARE, 16, 1.35F,
            LocomotionType.AERIAL, DietType.CARNIVORE_OR_FISH,
            0xFF4B3D6B, 0xFFEDEAF5, 70.0D, 0.24D, 6.0D, 0.40D, false, true),
    TYRANNOSAURUS("tyrannosaurus", "Tyrannosaurus", EggRarity.RARE, 9, 1.50F,
            LocomotionType.TERRESTRIAL, DietType.CARNIVORE,
            0xFF6B442A, 0xFFB3281E, 120.0D, 0.27D, 15.0D, 0.0D, false, false),
    IGNIS_WYVERN("ignis_wyvern", "Ignis Wyvern", EggRarity.MYTHIC, 3, 1.85F,
            LocomotionType.AERIAL, DietType.CARNIVORE,
            0xFFE84A1B, 0xFF1E1412, 90.0D, 0.28D, 11.0D, 0.48D, true, false);

    public static final Codec<DinoSpecies> CODEC = IStringSerializable.fromEnum(DinoSpecies::values, DinoSpecies::byId);

    private final String id;
    private final String displayName;
    private final EggRarity rarity;
    private final int dropWeight;
    private final float incubationMultiplier;
    private final LocomotionType locomotionType;
    private final DietType dietType;
    private final int primaryEggColor;
    private final int secondaryEggColor;
    private final double baseHealth;
    private final double baseSpeed;
    private final double baseAttackDamage;
    private final double specialMoveSpeed;
    private final boolean fireImmune;
    private final boolean hasCargoInventory;

    DinoSpecies(String id, String displayName, EggRarity rarity, int dropWeight, float incubationMultiplier,
                LocomotionType locomotionType, DietType dietType,
                int primaryEggColor, int secondaryEggColor, double baseHealth, double baseSpeed,
                double baseAttackDamage, double specialMoveSpeed, boolean fireImmune, boolean hasCargoInventory) {
        this.id = id;
        this.displayName = displayName;
        this.rarity = rarity;
        this.dropWeight = dropWeight;
        this.incubationMultiplier = incubationMultiplier;
        this.locomotionType = locomotionType;
        this.dietType = dietType;
        this.primaryEggColor = primaryEggColor;
        this.secondaryEggColor = secondaryEggColor;
        this.baseHealth = baseHealth;
        this.baseSpeed = baseSpeed;
        this.baseAttackDamage = baseAttackDamage;
        this.specialMoveSpeed = specialMoveSpeed;
        this.fireImmune = fireImmune;
        this.hasCargoInventory = hasCargoInventory;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public EggRarity getRarity() {
        return rarity;
    }

    public int getDropWeight() {
        return dropWeight;
    }

    public float getIncubationMultiplier() {
        return incubationMultiplier;
    }

    public LocomotionType getLocomotionType() {
        return locomotionType;
    }

    public DietType getDietType() {
        return dietType;
    }

    public int getPrimaryEggColor() {
        return primaryEggColor;
    }

    public int getSecondaryEggColor() {
        return secondaryEggColor;
    }

    public double getBaseHealth() {
        return baseHealth;
    }

    public double getBaseSpeed() {
        return baseSpeed;
    }

    public double getBaseAttackDamage() {
        return baseAttackDamage;
    }

    public double getSpecialMoveSpeed() {
        return specialMoveSpeed;
    }

    public boolean isFireImmune() {
        return fireImmune;
    }

    public boolean hasCargoInventory() {
        return hasCargoInventory;
    }

    public IParticleData getIncubationParticle() {
        switch (this) {
            case IGNIS_WYVERN:
                return ParticleTypes.FLAME;
            case VELOCIRAPTOR:
                return ParticleTypes.HAPPY_VILLAGER;
            case PLESIOSAUR:
                return ParticleTypes.SPLASH;
            case QUETZALCOATLUS:
                return ParticleTypes.END_ROD;
            case TYRANNOSAURUS:
            default:
                return ParticleTypes.SMOKE;
        }
    }

    public boolean isFoodValid(ItemStack stack) {
        if (stack.isEmpty()) return false;
        switch (dietType) {
            case CARNIVORE:
                return isMeat(stack);
            case PISCIVORE:
                return isFish(stack);
            case CARNIVORE_OR_FISH:
                return isMeat(stack) || isFish(stack) || stack.getItem() == Items.APPLE;
            default:
                return false;
        }
    }

    private static boolean isMeat(ItemStack stack) {
        return stack.getItem() == Items.BEEF || stack.getItem() == Items.MUTTON || stack.getItem() == Items.CHICKEN
                || stack.getItem() == Items.PORKCHOP || stack.getItem() == Items.RABBIT
                || stack.getItem() == Items.COOKED_BEEF || stack.getItem() == Items.COOKED_MUTTON
                || stack.getItem() == Items.COOKED_CHICKEN || stack.getItem() == Items.COOKED_PORKCHOP;
    }

    private static boolean isFish(ItemStack stack) {
        return stack.getItem() == Items.COD || stack.getItem() == Items.SALMON || stack.getItem() == Items.TROPICAL_FISH
                || stack.getItem() == Items.COOKED_COD || stack.getItem() == Items.COOKED_SALMON;
    }

    /**
     * Weighted random species selection: Common species drop far more frequently than Rare/Mythic ones.
     */
    public static DinoSpecies randomWeighted(Random random) {
        int totalWeight = 0;
        for (DinoSpecies species : values()) {
            totalWeight += species.dropWeight;
        }
        int roll = random.nextInt(totalWeight);
        int acc = 0;
        for (DinoSpecies species : values()) {
            acc += species.dropWeight;
            if (roll < acc) {
                return species;
            }
        }
        return VELOCIRAPTOR;
    }

    public static DinoSpecies byId(String id) {
        for (DinoSpecies species : values()) {
            if (species.id.equals(id)) {
                return species;
            }
        }
        return VELOCIRAPTOR;
    }

    public enum LocomotionType {
        TERRESTRIAL,
        AERIAL,
        AQUATIC
    }

    public enum DietType {
        CARNIVORE,
        PISCIVORE,
        CARNIVORE_OR_FISH
    }
}
