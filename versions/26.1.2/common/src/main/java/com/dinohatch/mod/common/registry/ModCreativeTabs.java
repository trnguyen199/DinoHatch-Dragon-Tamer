package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public class ModCreativeTabs {
    public static final Supplier<CreativeModeTab> DINOHATCH_TAB =
            Services.REGISTRY.registerCreativeTab("dinohatch_tab", () -> Services.PLATFORM.createCreativeTab(
                    Component.translatable("itemGroup.dinohatch"),
                    () -> DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN),
                    accept -> {
                        accept.accept(new ItemStack(ModItems.FOSSILIFEROUS_STONE.get()));
                        accept.accept(new ItemStack(ModItems.DEEPSLATE_FOSSILIFEROUS_STONE.get()));
                        accept.accept(new ItemStack(ModItems.INCUBATOR.get()));
                        accept.accept(new ItemStack(ModItems.FEEDING_TROUGH.get()));

                        accept.accept(new ItemStack(ModItems.CRUSHED_FOSSIL.get()));
                        accept.accept(new ItemStack(ModItems.FOSSIL_BONE.get()));
                        accept.accept(new ItemStack(ModItems.SUPER_FERTILIZER.get()));
                        accept.accept(new ItemStack(ModItems.AMBER_SHARD.get()));
                        accept.accept(new ItemStack(ModItems.ANCIENT_CLAW.get()));
                        accept.accept(new ItemStack(ModItems.PETRIFIED_SCALE.get()));
                        accept.accept(new ItemStack(ModItems.ANCIENT_HEART.get()));

                        accept.accept(new ItemStack(ModItems.ANCIENT_CLAW_SWORD.get()));
                        accept.accept(new ItemStack(ModItems.ANCIENT_CLAW_PICKAXE.get()));
                        accept.accept(new ItemStack(ModItems.PETRIFIED_HELMET.get()));
                        accept.accept(new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()));
                        accept.accept(new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()));
                        accept.accept(new ItemStack(ModItems.PETRIFIED_BOOTS.get()));

                        accept.accept(new ItemStack(ModItems.PREHISTORIC_SADDLE.get()));
                        accept.accept(new ItemStack(ModItems.PREHISTORIC_ARMOR.get()));
                        accept.accept(new ItemStack(ModItems.DINO_COMPENDIUM.get()));

                        for (DinoSpecies species : DinoSpecies.values()) {
                            accept.accept(DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), species));
                        }
                        for (DinoSpecies species : DinoSpecies.values()) {
                            accept.accept(HatchingEggItem.createWithSpecies(ModItems.HATCHING_DRAGON_EGG.get(), species));
                        }
                    }));

    public static void init() {
    }
}
