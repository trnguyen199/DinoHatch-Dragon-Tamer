package com.dinohatch.mod.forge.platform;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import com.dinohatch.mod.forge.DinoHatchForge;
import com.dinohatch.mod.platform.services.IPlatformHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.network.NetworkHooks;

import java.nio.file.Path;
import java.util.function.Supplier;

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
        return !FMLLoader.isProduction();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void openPosMenu(ServerPlayerEntity player, INamedContainerProvider provider, BlockPos pos) {
        NetworkHooks.openGui(player, provider, pos);
    }

    @Override
    public void openEntityMenu(ServerPlayerEntity player, INamedContainerProvider provider, int entityId) {
        NetworkHooks.openGui(player, provider, buf -> buf.writeInt(entityId));
    }

    @Override
    public void sendToServer(Object payload) {
        DinoHatchForge.CHANNEL.sendToServer(payload);
    }

    @Override
    public IItemTier createToolTier(int level, int uses, float speed,
                                    float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        return new IItemTier() {
            @Override
            public int getUses() {
                return uses;
            }

            @Override
            public float getSpeed() {
                return speed;
            }

            @Override
            public float getAttackDamageBonus() {
                return attackDamageBonus;
            }

            @Override
            public int getLevel() {
                return level;
            }

            @Override
            public int getEnchantmentValue() {
                return enchantmentValue;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return repairIngredient.get();
            }
        };
    }

    @Override
    public PetrifiedArmorItem createPetrifiedArmorItem(IArmorMaterial material, EquipmentSlotType slot, Item.Properties properties) {
        return new PetrifiedArmorItem(material, slot, properties);
    }
}
