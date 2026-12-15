package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

import java.util.function.Consumer;

public class DormantEggItem extends Item {
    public DormantEggItem(Properties properties) {
        super(properties);
    }

    public static DinoEggData getEggData(ItemStack stack) {
        DinoEggData data = stack.get(ModDataComponents.EGG_DATA.get());
        return data != null ? data : DinoEggData.of(DinoSpecies.VELOCIRAPTOR);
    }

    public static ItemStack createWithSpecies(Item item, DinoSpecies species) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.EGG_DATA.get(), DinoEggData.of(species));
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
            context.getPlayer().displayClientMessage(
                    Component.translatable("message.dinohatch.dormant_egg_needs_incubator")
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay,
                                Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        DinoEggData data = getEggData(stack);
        DinoSpecies sp = data.species();
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.species",
                Component.translatable("species.dinohatch." + sp.getId()))
                .withStyle(ChatFormatting.AQUA));
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.rarity",
                Component.translatable("rarity.dinohatch." + sp.getRarity().getId())
                        .withStyle(sp.getRarity().getChatColor()))
                .append(Component.literal(" (" + sp.getDropWeight() + "% | " + sp.getIncubationMultiplier() + "x)")
                        .withStyle(ChatFormatting.GRAY)));
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.dormant_egg_hint")
                .withStyle(ChatFormatting.GRAY));
    }
}
