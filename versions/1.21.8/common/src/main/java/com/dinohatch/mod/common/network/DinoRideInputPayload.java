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

public record DinoRideInputPayload(int entityId, boolean jump, boolean descend, boolean dash, boolean triggerSkill)
        implements CustomPacketPayload {
    public static final Type<DinoRideInputPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "ride_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DinoRideInputPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DinoRideInputPayload::entityId,
            ByteBufCodecs.BOOL, DinoRideInputPayload::jump,
            ByteBufCodecs.BOOL, DinoRideInputPayload::descend,
            ByteBufCodecs.BOOL, DinoRideInputPayload::dash,
            ByteBufCodecs.BOOL, DinoRideInputPayload::triggerSkill,
            DinoRideInputPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DinoRideInputPayload payload, Player player) {
        Entity vehicle = player.getVehicle();
        if (vehicle instanceof BaseDinoEntity dino && dino.getId() == payload.entityId()
                && dino.isOwnedBy(player)) {
            dino.handleRiderControls(payload.jump(), payload.descend(), payload.dash(), payload.triggerSkill());
        }
    }
}
