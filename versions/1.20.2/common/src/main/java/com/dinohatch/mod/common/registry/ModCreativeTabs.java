package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import java.util.function.Supplier;

public class ModCreativeTabs {
    public static final Supplier<CreativeModeTab> DINOHATCH_TAB =
            Services.REGISTRY.registerCreativeTab("dinohatch_tab", () -> Services.PLATFORM.createCreativeTabBuilder()
                    .title(Component.translatable("itemGroup.dinohatch"))
                    .icon(() -> DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.FOSSILIFEROUS_STONE.get());
                        output.accept(ModItems.DEEPSLATE_FOSSILIFEROUS_STONE.get());
                        output.accept(ModItems.INCUBATOR.get());
                        output.accept(ModItems.FEEDING_TROUGH.get());

                        output.accept(ModItems.CRUSHED_FOSSIL.get());
                        output.accept(ModItems.FOSSIL_BONE.get());
                        output.accept(ModItems.SUPER_FERTILIZER.get());
                        output.accept(ModItems.AMBER_SHARD.get());
                        output.accept(ModItems.ANCIENT_CLAW.get());
                        output.accept(ModItems.PETRIFIED_SCALE.get());
                        output.accept(ModItems.ANCIENT_HEART.get());

                        output.accept(ModItems.ANCIENT_CLAW_SWORD.get());
                        output.accept(ModItems.ANCIENT_CLAW_PICKAXE.get());
                        output.accept(ModItems.PETRIFIED_HELMET.get());
                        output.accept(ModItems.PETRIFIED_CHESTPLATE.get());
                        output.accept(ModItems.PETRIFIED_LEGGINGS.get());
                        output.accept(ModItems.PETRIFIED_BOOTS.get());

                        output.accept(ModItems.PREHISTORIC_SADDLE.get());
                        output.accept(ModItems.PREHISTORIC_ARMOR.get());
                        output.accept(ModItems.DINO_COMPENDIUM.get());

                        for (DinoSpecies species : DinoSpecies.values()) {
                            output.accept(DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), species));
                        }
                        for (DinoSpecies species : DinoSpecies.values()) {
                            output.accept(HatchingEggItem.createWithSpecies(ModItems.HATCHING_DRAGON_EGG.get(), species));
                        }
                    })
                    .build());

    public static void init() {
    }
}
