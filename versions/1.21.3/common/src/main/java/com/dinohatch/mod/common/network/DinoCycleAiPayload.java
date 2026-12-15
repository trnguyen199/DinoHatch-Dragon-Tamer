package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record DinoCycleAiPayload(int entityId) implements CustomPacketPayload {
    public static final Type<DinoCycleAiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "cycle_ai"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DinoCycleAiPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DinoCycleAiPayload::entityId,
            DinoCycleAiPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DinoCycleAiPayload payload, Player player) {
        Entity entity = player.level().getEntity(payload.entityId());
        if (entity instanceof BaseDinoEntity dino && dino.isOwnedBy(player)) {
            dino.setAiMode(dino.getAiMode().next());
        }
    }
}
