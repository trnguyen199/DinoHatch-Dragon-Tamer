package com.dinohatch.mod.common.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import javax.annotation.Nullable;

import java.util.List;

public class AncientHeartItem extends Item {
    public AncientHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltipComponents, ITooltipFlag tooltipFlag) {
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.ancient_heart_hint")
                .withStyle(TextFormatting.LIGHT_PURPLE));
    }
}
