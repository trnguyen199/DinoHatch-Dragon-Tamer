package com.dinohatch.mod.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.nio.file.Path;
import java.util.function.Supplier;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    void openPosMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

    void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId);

    void sendToServer(CustomPacketPayload payload);

    Tier createToolTier(TagKey<Block> incorrectBlocksForDrops, int uses, float speed,
                        float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient);

    CreativeModeTab.Builder createCreativeTabBuilder();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
