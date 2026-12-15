package com.dinohatch.mod.common.loot;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModDataComponents;
import com.dinohatch.mod.common.registry.ModLootFunctions;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class RandomEggSpeciesLootFunction extends LootItemConditionalFunction {
    public static final MapCodec<RandomEggSpeciesLootFunction> CODEC = RecordCodecBuilder.mapCodec(
            instance -> commonFields(instance).apply(instance, RandomEggSpeciesLootFunction::new)
    );

    public RandomEggSpeciesLootFunction(List<LootItemCondition> predicates) {
        super(predicates);
    }

    @Override
    public LootItemFunctionType<? extends LootItemConditionalFunction> getType() {
        return ModLootFunctions.RANDOM_EGG_SPECIES.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        DinoSpecies species = DinoSpecies.randomWeighted(context.getRandom());
        stack.set(ModDataComponents.EGG_DATA.get(), DinoEggData.of(species));
        return stack;
    }

    public static Builder<?> randomSpecies() {
        return simpleBuilder(RandomEggSpeciesLootFunction::new);
    }
}
