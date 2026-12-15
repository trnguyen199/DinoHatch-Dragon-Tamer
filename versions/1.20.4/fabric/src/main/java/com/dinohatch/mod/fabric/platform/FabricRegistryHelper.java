package com.dinohatch.mod.fabric.platform;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.platform.services.IRegistryHelper;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.Arrays;
import java.util.function.Supplier;

public class FabricRegistryHelper implements IRegistryHelper {
    private static ResourceLocation id(String name) {
        return new ResourceLocation(DinoHatchMod.MOD_ID, name);
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> supplier) {
        T block = Registry.register(BuiltInRegistries.BLOCK, id(name), supplier.get());
        return () -> block;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> supplier) {
        T item = Registry.register(BuiltInRegistries.ITEM, id(name), supplier.get());
        return () -> item;
    }

    @Override
    @SafeVarargs
    public final <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(
            String name, BlockEntityFactory<T> factory, Supplier<? extends Block>... blocks) {
        Block[] resolved = Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new);
        BlockEntityType<T> type = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name),
                BlockEntityType.Builder.of(factory::create, resolved).build(null));
        return () -> type;
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> supplier) {
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, id(name), supplier.get());
        return () -> type;
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerPosMenu(String name, PosMenuFactory<T> factory) {
        MenuType<T> menu = Registry.register(BuiltInRegistries.MENU, id(name),
                new ExtendedScreenHandlerType<>((id, inv, buf) -> factory.create(id, inv, buf.readBlockPos())));
        return () -> menu;
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
        MenuType<T> menu = Registry.register(BuiltInRegistries.MENU, id(name),
                new ExtendedScreenHandlerType<>((id, inv, buf) -> factory.create(id, inv, buf.readInt())));
        return () -> menu;
    }

    @Override
    public Supplier<MobEffect> registerMobEffect(String name, Supplier<MobEffect> supplier) {
        MobEffect effect = Registry.register(BuiltInRegistries.MOB_EFFECT, id(name), supplier.get());
        return () -> effect;
    }

    @Override
    public <T extends LootItemConditionalFunction> Supplier<LootItemFunctionType> registerLootFunction(
            String name, Codec<T> codec) {
        LootItemFunctionType type = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, id(name),
                new LootItemFunctionType(codec));
        return () -> type;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> supplier) {
        CreativeModeTab tab = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id(name), supplier.get());
        return () -> tab;
    }
}
