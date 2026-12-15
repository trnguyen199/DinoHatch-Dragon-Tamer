package com.dinohatch.mod.platform.services;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.math.BlockPos;

import java.nio.file.Path;
import java.util.function.Supplier;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    void openPosMenu(ServerPlayerEntity player, INamedContainerProvider provider, BlockPos pos);

    void openEntityMenu(ServerPlayerEntity player, INamedContainerProvider provider, int entityId);

    void sendToServer(Object payload);

    IItemTier createToolTier(int level, int uses, float speed,
                             float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient);

    PetrifiedArmorItem createPetrifiedArmorItem(IArmorMaterial material, EquipmentSlotType slot, Item.Properties properties);

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}
