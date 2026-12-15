package com.dinohatch.mod.forge.platform;

import com.dinohatch.mod.forge.DinoHatchForge;
import com.dinohatch.mod.platform.services.IPlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;

import java.nio.file.Path;

public class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FMLLoader.isProduction() == false;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void openPosMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(provider, pos);
    }

    @Override
    public void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId) {
        player.openMenu(provider, buf -> buf.writeInt(entityId));
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        DinoHatchForge.CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }

    @Override
    public CreativeModeTab.Builder createCreativeTabBuilder() {
        return CreativeModeTab.builder();
    }
}
