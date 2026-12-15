package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record DinoCycleAiPayload(int entityId) {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "cycle_ai");

    public static void encode(DinoCycleAiPayload payload, FriendlyByteBuf buf) {
        buf.writeInt(payload.entityId());
    }

    public static DinoCycleAiPayload decode(FriendlyByteBuf buf) {
        return new DinoCycleAiPayload(buf.readInt());
    }

    public static void handle(DinoCycleAiPayload payload, Player player) {
        Entity entity = player.level().getEntity(payload.entityId());
        if (entity instanceof BaseDinoEntity dino && dino.isOwnedBy(player)) {
            dino.setAiMode(dino.getAiMode().next());
        }
    }
}
