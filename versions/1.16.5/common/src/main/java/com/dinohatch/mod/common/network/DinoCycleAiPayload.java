package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;

public final class DinoCycleAiPayload {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "cycle_ai");

    private final int entityId;

    public DinoCycleAiPayload(int entityId) {
        this.entityId = entityId;
    }

    public int entityId() {
        return entityId;
    }

    public static void encode(DinoCycleAiPayload payload, PacketBuffer buf) {
        buf.writeInt(payload.entityId());
    }

    public static DinoCycleAiPayload decode(PacketBuffer buf) {
        return new DinoCycleAiPayload(buf.readInt());
    }

    public static void handle(DinoCycleAiPayload payload, PlayerEntity player) {
        Entity entity = player.level.getEntity(payload.entityId());
        if (entity instanceof BaseDinoEntity) {
            BaseDinoEntity dino = (BaseDinoEntity) entity;
            if (dino.isOwnedBy(player)) {
                dino.setAiMode(dino.getAiMode().next());
            }
        }
    }
}
