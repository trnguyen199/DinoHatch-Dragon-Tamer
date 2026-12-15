package com.dinohatch.mod.common.component;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import javax.annotation.Nullable;

import java.util.Objects;

public final class DinoEggData {
    private static final String TAG_KEY = "DinoEggData";

    private final DinoSpecies species;
    private final int primaryColor;
    private final int secondaryColor;

    public static final Codec<DinoEggData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DinoSpecies.CODEC.fieldOf("species").forGetter(DinoEggData::species),
            Codec.INT.fieldOf("primary_color").forGetter(DinoEggData::primaryColor),
            Codec.INT.fieldOf("secondary_color").forGetter(DinoEggData::secondaryColor)
    ).apply(instance, DinoEggData::new));

    public DinoEggData(DinoSpecies species, int primaryColor, int secondaryColor) {
        this.species = species;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public DinoSpecies species() {
        return species;
    }

    public int primaryColor() {
        return primaryColor;
    }

    public int secondaryColor() {
        return secondaryColor;
    }

    public static DinoEggData of(DinoSpecies species) {
        return new DinoEggData(species, species.getPrimaryEggColor(), species.getSecondaryEggColor());
    }

    public CompoundNBT toTag() {
        CompoundNBT tag = new CompoundNBT();
        tag.putString("species", species.getId());
        tag.putInt("primary_color", primaryColor);
        tag.putInt("secondary_color", secondaryColor);
        return tag;
    }

    public static DinoEggData fromTag(@Nullable CompoundNBT tag) {
        if (tag == null || !tag.contains("species")) {
            return of(DinoSpecies.VELOCIRAPTOR);
        }
        DinoSpecies sp = DinoSpecies.byId(tag.getString("species"));
        int primary = tag.contains("primary_color") ? tag.getInt("primary_color") : sp.getPrimaryEggColor();
        int secondary = tag.contains("secondary_color") ? tag.getInt("secondary_color") : sp.getSecondaryEggColor();
        return new DinoEggData(sp, primary, secondary);
    }

    public static DinoEggData readFromStack(ItemStack stack) {
        return fromTag(stack.getTagElement(TAG_KEY));
    }

    public static void writeToStack(ItemStack stack, DinoEggData data) {
        CompoundNBT tag = stack.getOrCreateTagElement(TAG_KEY);
        tag.putString("species", data.species().getId());
        tag.putInt("primary_color", data.primaryColor());
        tag.putInt("secondary_color", data.secondaryColor());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DinoEggData)) return false;
        DinoEggData that = (DinoEggData) o;
        return primaryColor == that.primaryColor
                && secondaryColor == that.secondaryColor
                && species == that.species;
    }

    @Override
    public int hashCode() {
        return Objects.hash(species, primaryColor, secondaryColor);
    }
}
