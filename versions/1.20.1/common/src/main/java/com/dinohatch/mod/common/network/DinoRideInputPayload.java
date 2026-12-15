package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record DinoRideInputPayload(int entityId, boolean jump, boolean descend, boolean dash, boolean triggerSkill) {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "ride_input");

    public static void encode(DinoRideInputPayload payload, FriendlyByteBuf buf) {
        buf.writeInt(payload.entityId());
        buf.writeBoolean(payload.jump());
        buf.writeBoolean(payload.descend());
        buf.writeBoolean(payload.dash());
        buf.writeBoolean(payload.triggerSkill());
    }

    public static DinoRideInputPayload decode(FriendlyByteBuf buf) {
        return new DinoRideInputPayload(buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(DinoRideInputPayload payload, Player player) {
        Entity vehicle = player.getVehicle();
        if (vehicle instanceof BaseDinoEntity dino && dino.getId() == payload.entityId()
                && dino.isOwnedBy(player)) {
            dino.handleRiderControls(payload.jump(), payload.descend(), payload.dash(), payload.triggerSkill());
        }
    }
}
