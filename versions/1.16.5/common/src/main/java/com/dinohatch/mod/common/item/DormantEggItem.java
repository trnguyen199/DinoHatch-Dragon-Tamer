package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import javax.annotation.Nullable;

import java.util.List;

public class DormantEggItem extends Item {
    public DormantEggItem(Properties properties) {
        super(properties);
    }

    public static DinoEggData getEggData(ItemStack stack) {
        return DinoEggData.readFromStack(stack);
    }

    public static ItemStack createWithSpecies(Item item, DinoSpecies species) {
        ItemStack stack = new ItemStack(item);
        DinoEggData.writeToStack(stack, DinoEggData.of(species));
        return stack;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide) {
            context.getPlayer().displayClientMessage(
                    new TranslationTextComponent("message.dinohatch.dormant_egg_needs_incubator")
                            .withStyle(TextFormatting.GOLD),
                    true
            );
        }
        return ActionResultType.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltipComponents, ITooltipFlag tooltipFlag) {
        DinoEggData data = getEggData(stack);
        DinoSpecies sp = data.species();
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.species",
                new TranslationTextComponent("species.dinohatch." + sp.getId()))
                .withStyle(TextFormatting.AQUA));
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.rarity",
                new TranslationTextComponent("rarity.dinohatch." + sp.getRarity().getId())
                        .withStyle(sp.getRarity().getChatColor()))
                .append(new StringTextComponent(" (" + sp.getDropWeight() + "% | " + sp.getIncubationMultiplier() + "x)")
                        .withStyle(TextFormatting.GRAY)));
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.dormant_egg_hint")
                .withStyle(TextFormatting.GRAY));
    }
}
