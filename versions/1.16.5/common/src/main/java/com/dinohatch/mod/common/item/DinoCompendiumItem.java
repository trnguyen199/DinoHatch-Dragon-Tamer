package com.dinohatch.mod.common.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import javax.annotation.Nullable;

import java.util.List;

public class DinoCompendiumItem extends Item {
    public static Runnable clientOpenHook = () -> {};

    public DinoCompendiumItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        if (level.isClientSide) {
            clientOpenHook.run();
        }
        return ActionResult.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltipComponents, ITooltipFlag tooltipFlag) {
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.compendium_hint")
                .withStyle(TextFormatting.GOLD));
    }
}
