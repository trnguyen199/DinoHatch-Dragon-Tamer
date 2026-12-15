package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.loot.RandomEggSpeciesLootFunction;
import com.dinohatch.mod.platform.Services;
import net.minecraft.loot.LootFunctionType;

import java.util.function.Supplier;

public class ModLootFunctions {
    public static final Supplier<LootFunctionType> RANDOM_EGG_SPECIES =
            Services.REGISTRY.registerLootFunction("random_egg_species",
                    () -> new LootFunctionType(new RandomEggSpeciesLootFunction.Serializer()));

    public static void init() {
    }
}
