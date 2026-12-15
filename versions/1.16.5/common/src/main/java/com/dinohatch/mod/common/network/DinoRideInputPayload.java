package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;

public final class DinoRideInputPayload {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "ride_input");

    private final int entityId;
    private final boolean jump;
    private final boolean descend;
    private final boolean dash;
    private final boolean triggerSkill;

    public DinoRideInputPayload(int entityId, boolean jump, boolean descend, boolean dash, boolean triggerSkill) {
        this.entityId = entityId;
        this.jump = jump;
        this.descend = descend;
        this.dash = dash;
        this.triggerSkill = triggerSkill;
    }

    public int entityId() {
        return entityId;
    }

    public boolean jump() {
        return jump;
    }

    public boolean descend() {
        return descend;
    }

    public boolean dash() {
        return dash;
    }

    public boolean triggerSkill() {
        return triggerSkill;
    }

    public static void encode(DinoRideInputPayload payload, PacketBuffer buf) {
        buf.writeInt(payload.entityId());
        buf.writeBoolean(payload.jump());
        buf.writeBoolean(payload.descend());
        buf.writeBoolean(payload.dash());
        buf.writeBoolean(payload.triggerSkill());
    }

    public static DinoRideInputPayload decode(PacketBuffer buf) {
        return new DinoRideInputPayload(buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(DinoRideInputPayload payload, PlayerEntity player) {
        Entity vehicle = player.getVehicle();
        if (vehicle instanceof BaseDinoEntity) {
            BaseDinoEntity dino = (BaseDinoEntity) vehicle;
            if (dino.getId() == payload.entityId() && dino.isOwnedBy(player)) {
                dino.handleRiderControls(payload.jump(), payload.descend(), payload.dash(), payload.triggerSkill());
            }
        }
    }
}
