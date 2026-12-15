package com.dinohatch.mod.common.component;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record DinoEggData(DinoSpecies species, int primaryColor, int secondaryColor) {
    private static final String TAG_KEY = "DinoEggData";

    public static final Codec<DinoEggData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DinoSpecies.CODEC.fieldOf("species").forGetter(DinoEggData::species),
            Codec.INT.fieldOf("primary_color").forGetter(DinoEggData::primaryColor),
            Codec.INT.fieldOf("secondary_color").forGetter(DinoEggData::secondaryColor)
    ).apply(instance, DinoEggData::new));

    public static DinoEggData of(DinoSpecies species) {
        return new DinoEggData(species, species.getPrimaryEggColor(), species.getSecondaryEggColor());
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("species", species.getId());
        tag.putInt("primary_color", primaryColor);
        tag.putInt("secondary_color", secondaryColor);
        return tag;
    }

    public static DinoEggData fromTag(@Nullable CompoundTag tag) {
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
        CompoundTag tag = stack.getOrCreateTagElement(TAG_KEY);
        tag.putString("species", data.species().getId());
        tag.putInt("primary_color", data.primaryColor());
        tag.putInt("secondary_color", data.secondaryColor());
    }
}
