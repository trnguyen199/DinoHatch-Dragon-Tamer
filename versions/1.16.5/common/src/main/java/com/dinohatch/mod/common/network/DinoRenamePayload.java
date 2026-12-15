package com.dinohatch.mod.common.network;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

public final class DinoRenamePayload {
    public static final ResourceLocation ID = new ResourceLocation(DinoHatchMod.MOD_ID, "rename_dino");

    private final int entityId;
    private final String name;

    public DinoRenamePayload(int entityId, String name) {
        this.entityId = entityId;
        this.name = name;
    }

    public int entityId() {
        return entityId;
    }

    public String name() {
        return name;
    }

    public static void encode(DinoRenamePayload payload, PacketBuffer buf) {
        buf.writeInt(payload.entityId());
        buf.writeUtf(payload.name());
    }

    public static DinoRenamePayload decode(PacketBuffer buf) {
        return new DinoRenamePayload(buf.readInt(), buf.readUtf(32767));
    }

    public static void handle(DinoRenamePayload payload, PlayerEntity player) {
        Entity entity = player.level.getEntity(payload.entityId());
        if (entity instanceof BaseDinoEntity) {
            BaseDinoEntity dino = (BaseDinoEntity) entity;
            if (dino.isOwnedBy(player)) {
                String trimmed = payload.name().trim();
                if (trimmed.isEmpty()) {
                    dino.setCustomName(null);
                } else {
                    String safe = trimmed.length() > 24 ? trimmed.substring(0, 24) : trimmed;
                    dino.setCustomName(new StringTextComponent(safe));
                }
            }
        }
    }
}
