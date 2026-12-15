package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public class ModCreativeTabs {
    public static final ItemGroup DINOHATCH_TAB = new ItemGroup(DinoHatchMod.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN);
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> items) {
            items.add(new ItemStack(ModItems.FOSSILIFEROUS_STONE.get()));
            items.add(new ItemStack(ModItems.DEEPSLATE_FOSSILIFEROUS_STONE.get()));
            items.add(new ItemStack(ModItems.INCUBATOR.get()));
            items.add(new ItemStack(ModItems.FEEDING_TROUGH.get()));

            items.add(new ItemStack(ModItems.CRUSHED_FOSSIL.get()));
            items.add(new ItemStack(ModItems.FOSSIL_BONE.get()));
            items.add(new ItemStack(ModItems.SUPER_FERTILIZER.get()));
            items.add(new ItemStack(ModItems.AMBER_SHARD.get()));
            items.add(new ItemStack(ModItems.ANCIENT_CLAW.get()));
            items.add(new ItemStack(ModItems.PETRIFIED_SCALE.get()));
            items.add(new ItemStack(ModItems.ANCIENT_HEART.get()));

            items.add(new ItemStack(ModItems.ANCIENT_CLAW_SWORD.get()));
            items.add(new ItemStack(ModItems.ANCIENT_CLAW_PICKAXE.get()));
            items.add(new ItemStack(ModItems.PETRIFIED_HELMET.get()));
            items.add(new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()));
            items.add(new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()));
            items.add(new ItemStack(ModItems.PETRIFIED_BOOTS.get()));

            items.add(new ItemStack(ModItems.PREHISTORIC_SADDLE.get()));
            items.add(new ItemStack(ModItems.PREHISTORIC_ARMOR.get()));
            items.add(new ItemStack(ModItems.DINO_COMPENDIUM.get()));

            for (DinoSpecies species : DinoSpecies.values()) {
                items.add(DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), species));
            }
            for (DinoSpecies species : DinoSpecies.values()) {
                items.add(HatchingEggItem.createWithSpecies(ModItems.HATCHING_DRAGON_EGG.get(), species));
            }
        }
    };

    public static void init() {
    }
}
