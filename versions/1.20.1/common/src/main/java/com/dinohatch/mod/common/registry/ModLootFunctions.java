package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.loot.RandomEggSpeciesLootFunction;
import com.dinohatch.mod.platform.Services;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.function.Supplier;

public class ModLootFunctions {
    public static final Supplier<LootItemFunctionType> RANDOM_EGG_SPECIES =
            Services.REGISTRY.registerLootFunction("random_egg_species",
                    () -> new LootItemFunctionType(new RandomEggSpeciesLootFunction.Serializer()));

    public static void init() {
    }
}
