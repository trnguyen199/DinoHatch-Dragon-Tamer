package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public record DinoRenamePayload(int entityId, String name) {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "rename_dino");

    public static void encode(DinoRenamePayload payload, FriendlyByteBuf buf) {
        buf.writeInt(payload.entityId());
        buf.writeUtf(payload.name());
    }

    public static DinoRenamePayload decode(FriendlyByteBuf buf) {
        return new DinoRenamePayload(buf.readInt(), buf.readUtf());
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
