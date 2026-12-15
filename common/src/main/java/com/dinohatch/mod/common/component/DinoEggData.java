package com.dinohatch.mod.common.component;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DinoEggData(DinoSpecies species, int primaryColor, int secondaryColor) {
    public static final Codec<DinoEggData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DinoSpecies.CODEC.fieldOf("species").forGetter(DinoEggData::species),
            Codec.INT.fieldOf("primary_color").forGetter(DinoEggData::primaryColor),
            Codec.INT.fieldOf("secondary_color").forGetter(DinoEggData::secondaryColor)
    ).apply(instance, DinoEggData::new));

    public static final StreamCodec<ByteBuf, DinoEggData> STREAM_CODEC = StreamCodec.composite(
            DinoSpecies.STREAM_CODEC, DinoEggData::species,
            ByteBufCodecs.INT, DinoEggData::primaryColor,
            ByteBufCodecs.INT, DinoEggData::secondaryColor,
            DinoEggData::new
    );

    public static DinoEggData of(DinoSpecies species) {
        return new DinoEggData(species, species.getPrimaryEggColor(), species.getSecondaryEggColor());
    }
}
