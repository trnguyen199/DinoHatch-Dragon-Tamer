package com.dinohatch.mod.forge.platform;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.platform.services.IRegistryHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.loot.LootFunctionType;
import net.minecraft.potion.Effect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class ForgeRegistryHelper implements IRegistryHelper {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, DinoHatchMod.MOD_ID);
    public static final DeferredRegister<Effect> EFFECTS = DeferredRegister.create(ForgeRegistries.POTIONS, DinoHatchMod.MOD_ID);

    private static final List<Runnable> LOOT_FUNCTION_REGISTRATIONS = new ArrayList<>();

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TILE_ENTITIES.register(modBus);
        ENTITIES.register(modBus);
        CONTAINERS.register(modBus);
        EFFECTS.register(modBus);
    }

    public static void registerLootFunctions() {
        for (Runnable r : LOOT_FUNCTION_REGISTRATIONS) {
            r.run();
        }
        LOOT_FUNCTION_REGISTRATIONS.clear();
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> supplier) {
        return BLOCKS.register(name, supplier);
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> supplier) {
        return ITEMS.register(name, supplier);
    }

    @SafeVarargs
    @Override
    public final <T extends TileEntity> Supplier<TileEntityType<T>> registerBlockEntity(
            String name, BlockEntityFactory<T> factory, Supplier<? extends Block>... blocks) {
        return TILE_ENTITIES.register(name, () -> {
            Block[] resolved = new Block[blocks.length];
            for (int i = 0; i < blocks.length; i++) {
                resolved[i] = blocks[i].get();
            }
            return TileEntityType.Builder.of(() -> factory.create(null, null), resolved).build(null);
        });
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, Supplier<EntityType<T>> supplier) {
        return ENTITIES.register(name, supplier);
    }

    @Override
    public <T extends Container> Supplier<ContainerType<T>> registerPosMenu(String name, PosMenuFactory<T> factory) {
        return CONTAINERS.register(name, () -> IForgeContainerType.create((windowId, inv, buf) ->
                factory.create(windowId, inv, buf.readBlockPos())));
    }

    @Override
    public <T extends Container> Supplier<ContainerType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
        return CONTAINERS.register(name, () -> IForgeContainerType.create((windowId, inv, buf) ->
                factory.create(windowId, inv, buf.readInt())));
    }

    @Override
    public Supplier<Effect> registerMobEffect(String name, Supplier<Effect> supplier) {
        return EFFECTS.register(name, supplier);
    }

    @Override
    public Supplier<LootFunctionType> registerLootFunction(String name, Supplier<LootFunctionType> supplier) {
        AtomicReference<LootFunctionType> ref = new AtomicReference<>();
        LOOT_FUNCTION_REGISTRATIONS.add(() -> {
            LootFunctionType registered = Registry.register(
                    Registry.LOOT_FUNCTION_TYPE,
                    new ResourceLocation(DinoHatchMod.MOD_ID, name),
                    supplier.get()
            );
            ref.set(registered);
        });
        return ref::get;
    }
}
