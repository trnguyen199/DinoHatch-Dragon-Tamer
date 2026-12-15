package com.dinohatch.mod.platform.services;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.loot.LootFunctionType;
import net.minecraft.potion.Effect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.BlockPos;

import java.util.function.Supplier;

public interface IRegistryHelper {
    <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> supplier);

    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> supplier);

    <T extends TileEntity> Supplier<TileEntityType<T>> registerBlockEntity(String name, BlockEntityFactory<T> factory, Supplier<? extends Block>... blocks);

    <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> supplier);

    <T extends Container> Supplier<ContainerType<T>> registerPosMenu(String name, PosMenuFactory<T> factory);

    <T extends Container> Supplier<ContainerType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory);

    Supplier<Effect> registerMobEffect(String name, Supplier<Effect> supplier);

    Supplier<LootFunctionType> registerLootFunction(String name, Supplier<LootFunctionType> supplier);

    @FunctionalInterface
    interface BlockEntityFactory<T extends TileEntity> {
        T create(BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    interface PosMenuFactory<T extends Container> {
        T create(int containerId, PlayerInventory playerInventory, BlockPos pos);
    }

    @FunctionalInterface
    interface EntityMenuFactory<T extends Container> {
        T create(int containerId, PlayerInventory playerInventory, int entityId);
    }
}
