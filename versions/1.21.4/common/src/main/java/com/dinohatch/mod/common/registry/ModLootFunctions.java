package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.loot.RandomEggSpeciesLootFunction;
import com.dinohatch.mod.platform.Services;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.function.Supplier;

public class ModLootFunctions {
    public static final Supplier<LootItemFunctionType<RandomEggSpeciesLootFunction>> RANDOM_EGG_SPECIES =
            Services.REGISTRY.registerLootFunction("random_egg_species", RandomEggSpeciesLootFunction.CODEC);

    public static void init() {
    }
}
