package com.dinohatch.mod.platform.services;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface IRegistryHelper {
    <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> supplier);

    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> supplier);

    <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, BlockEntityFactory<T> factory, Supplier<? extends Block>... blocks);

    <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> supplier);

    <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerPosMenu(String name, PosMenuFactory<T> factory);

    <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory);

    <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder);

    Supplier<Holder<MobEffect>> registerMobEffect(String name, Supplier<MobEffect> supplier);

    Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> supplier);

    <T extends LootItemConditionalFunction> Supplier<LootItemFunctionType<T>> registerLootFunction(String name, MapCodec<T> codec);

    Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> supplier);

    @FunctionalInterface
    interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    interface PosMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInventory, BlockPos pos);
    }

    @FunctionalInterface
    interface EntityMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInventory, int entityId);
    }
}
