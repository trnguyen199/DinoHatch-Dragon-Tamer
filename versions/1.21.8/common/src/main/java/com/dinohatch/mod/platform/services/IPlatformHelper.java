package com.dinohatch.mod.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.CreativeModeTab;

import java.nio.file.Path;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    void openPosMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

    void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId);

    void sendToServer(CustomPacketPayload payload);

    CreativeModeTab.Builder createCreativeTabBuilder();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
