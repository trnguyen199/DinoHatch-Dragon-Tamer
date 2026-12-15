package com.dinohatch.mod.forge.platform;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.platform.services.IRegistryHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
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
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ForgeRegistryHelper implements IRegistryHelper {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DinoHatchMod.MOD_ID);

    public static void registerAll(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
        MOB_EFFECTS.register(bus);
        ARMOR_MATERIALS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        LOOT_FUNCTIONS.register(bus);
        CREATIVE_TABS.register(bus);
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> supplier) {
        return BLOCKS.register(name, supplier);
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> supplier) {
        return ITEMS.register(name, supplier);
    }

    @Override
    @SafeVarargs
    public final <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(
            String name, BlockEntityFactory<T> factory, Supplier<? extends Block>... blocks) {
        return BLOCK_ENTITIES.register(name, () -> {
            Block[] resolved = Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new);
            return BlockEntityType.Builder.of(factory::create, resolved).build(null);
        });
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> supplier) {
        return ENTITIES.register(name, supplier);
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerPosMenu(String name, PosMenuFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create((id, inv, buf) -> factory.create(id, inv, buf.readBlockPos())));
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create((id, inv, buf) -> factory.create(id, inv, buf.readInt())));
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    @Override
    public Supplier<Holder<MobEffect>> registerMobEffect(String name, Supplier<MobEffect> supplier) {
        RegistryObject<MobEffect> obj = MOB_EFFECTS.register(name, supplier);
        return () -> obj.getHolder().orElseThrow();
    }

    @Override
    public Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> supplier) {
        RegistryObject<ArmorMaterial> obj = ARMOR_MATERIALS.register(name, supplier);
        return () -> obj.getHolder().orElseThrow();
    }

    @Override
    public <T extends LootItemConditionalFunction> Supplier<LootItemFunctionType<T>> registerLootFunction(
            String name, MapCodec<T> codec) {
        return LOOT_FUNCTIONS.register(name, () -> new LootItemFunctionType<>(codec));
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<CreativeModeTab> supplier) {
        return CREATIVE_TABS.register(name, supplier);
    }
}
