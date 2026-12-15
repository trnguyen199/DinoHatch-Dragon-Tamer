package com.dinohatch.mod.fabric.platform;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.platform.services.IRegistryHelper;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class FabricRegistryHelper implements IRegistryHelper {
    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, name);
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
                new ExtendedScreenHandlerType<>(factory::create, BlockPos.STREAM_CODEC));
        return () -> menu;
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
        MenuType<T> menu = Registry.register(BuiltInRegistries.MENU, id(name),
                new ExtendedScreenHandlerType<>(factory::create, ByteBufCodecs.INT));
        return () -> menu;
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DataComponentType<T> type = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id(name),
                builder.apply(DataComponentType.builder()).build());
        return () -> type;
    }

    @Override
    public Supplier<Holder<MobEffect>> registerMobEffect(String name, Supplier<MobEffect> supplier) {
        Holder<MobEffect> holder = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id(name), supplier.get());
        return () -> holder;
    }

    @Override
    public Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> supplier) {
        Holder<ArmorMaterial> holder = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, id(name), supplier.get());
        return () -> holder;
    }

    @Override
    public <T extends LootItemConditionalFunction> Supplier<LootItemFunctionType<T>> registerLootFunction(
            String name, MapCodec<T> codec) {
        LootItemFunctionType<T> type = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, id(name),
                new LootItemFunctionType<>(codec));
        return () -> type;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> supplier) {
        CreativeModeTab tab = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id(name), supplier.get());
        return () -> tab;
    }
}
