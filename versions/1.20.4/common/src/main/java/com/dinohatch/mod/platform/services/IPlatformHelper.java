package com.dinohatch.mod.platform.services;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.nio.file.Path;
import java.util.function.Supplier;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    void openPosMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

    void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId);

    void sendToServer(Object payload);

    Tier createToolTier(int level, int uses, float speed,
                        float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient);

    PetrifiedArmorItem createPetrifiedArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Properties properties);

    CreativeModeTab.Builder createCreativeTabBuilder();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
