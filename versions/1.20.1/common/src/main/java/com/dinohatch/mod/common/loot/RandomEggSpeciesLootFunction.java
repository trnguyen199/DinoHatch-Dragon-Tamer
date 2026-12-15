package com.dinohatch.mod.common.loot;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModLootFunctions;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class RandomEggSpeciesLootFunction extends LootItemConditionalFunction {
    public RandomEggSpeciesLootFunction(LootItemCondition[] predicates) {
        super(predicates);
    }

    @Override
    public LootItemFunctionType getType() {
        return ModLootFunctions.RANDOM_EGG_SPECIES.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        DinoSpecies species = DinoSpecies.randomWeighted(context.getRandom());
        DinoEggData.writeToStack(stack, DinoEggData.of(species));
        return stack;
    }

    public static Builder<?> randomSpecies() {
        return simpleBuilder(RandomEggSpeciesLootFunction::new);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<RandomEggSpeciesLootFunction> {
        @Override
        public RandomEggSpeciesLootFunction deserialize(JsonObject object, JsonDeserializationContext context,
                                                        LootItemCondition[] conditions) {
            return new RandomEggSpeciesLootFunction(conditions);
        }
    }
}
