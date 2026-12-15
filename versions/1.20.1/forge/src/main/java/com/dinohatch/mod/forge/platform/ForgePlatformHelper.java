package com.dinohatch.mod.forge.platform;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import com.dinohatch.mod.forge.DinoHatchForge;
import com.dinohatch.mod.forge.item.ForgePetrifiedArmorItem;
import com.dinohatch.mod.platform.services.IPlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkHooks;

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
        return FMLLoader.isProduction() == false;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void openPosMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        NetworkHooks.openScreen(player, provider, pos);
    }

    @Override
    public void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId) {
        NetworkHooks.openScreen(player, provider, buf -> buf.writeInt(entityId));
    }

    @Override
    public void sendToServer(Object payload) {
        DinoHatchForge.CHANNEL.sendToServer(payload);
    }

    @Override
    public Tier createToolTier(int level, int uses, float speed,
                               float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        return new Tier() {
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
    public PetrifiedArmorItem createPetrifiedArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
        return new ForgePetrifiedArmorItem(material, type, properties);
    }

    @Override
    public CreativeModeTab.Builder createCreativeTabBuilder() {
        return CreativeModeTab.builder();
    }
}
