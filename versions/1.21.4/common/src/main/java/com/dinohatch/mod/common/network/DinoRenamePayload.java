package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record DinoRenamePayload(int entityId, String name) implements CustomPacketPayload {
    public static final Type<DinoRenamePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "rename_dino"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DinoRenamePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DinoRenamePayload::entityId,
            ByteBufCodecs.STRING_UTF8, DinoRenamePayload::name,
            DinoRenamePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DinoRenamePayload payload, Player player) {
        Entity entity = player.level().getEntity(payload.entityId());
        if (entity instanceof BaseDinoEntity dino && dino.isOwnedBy(player)) {
            String trimmed = payload.name().trim();
            if (trimmed.isEmpty()) {
                dino.setCustomName(null);
            } else {
                String safe = trimmed.length() > 24 ? trimmed.substring(0, 24) : trimmed;
                dino.setCustomName(Component.literal(safe));
            }
        }
    }
}
