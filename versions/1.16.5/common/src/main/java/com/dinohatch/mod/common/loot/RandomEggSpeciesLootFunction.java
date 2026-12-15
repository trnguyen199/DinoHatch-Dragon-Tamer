package com.dinohatch.mod.common.loot;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModLootFunctions;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootFunction;
import net.minecraft.loot.LootFunctionType;
import net.minecraft.loot.conditions.ILootCondition;

public class RandomEggSpeciesLootFunction extends LootFunction {
    public RandomEggSpeciesLootFunction(ILootCondition[] predicates) {
        super(predicates);
    }

    @Override
    public LootFunctionType getType() {
        return ModLootFunctions.RANDOM_EGG_SPECIES.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        DinoSpecies species = DinoSpecies.randomWeighted(context.getRandom());
        DinoEggData.writeToStack(stack, DinoEggData.of(species));
        return stack;
    }

    public static LootFunction.Builder<?> randomSpecies() {
        return simpleBuilder(RandomEggSpeciesLootFunction::new);
    }

    public static class Serializer extends LootFunction.Serializer<RandomEggSpeciesLootFunction> {
        @Override
        public RandomEggSpeciesLootFunction deserialize(JsonObject object, JsonDeserializationContext context,
                                                        ILootCondition[] conditions) {
            return new RandomEggSpeciesLootFunction(conditions);
        }
    }
}
