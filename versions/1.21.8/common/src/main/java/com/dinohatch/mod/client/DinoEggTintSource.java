package com.dinohatch.mod.client;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record DinoEggTintSource(int layer) implements ItemTintSource {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "egg_tint");
    public static final MapCodec<DinoEggTintSource> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(Codec.INT.optionalFieldOf("layer", 0).forGetter(DinoEggTintSource::layer))
                    .apply(instance, DinoEggTintSource::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        DinoEggData data = DormantEggItem.getEggData(stack);
        return switch (layer) {
            case 0 -> data.primaryColor();
            case 1 -> data.secondaryColor();
            default -> 0xFFFFFFFF;
        };
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return MAP_CODEC;
    }
}
