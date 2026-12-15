package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import javax.annotation.Nullable;

import java.util.List;

public class HatchingEggItem extends Item {
    public HatchingEggItem(Properties properties) {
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
        World level = context.getLevel();
        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        BlockState existing = level.getBlockState(placePos);
        if (!existing.canBeReplaced(new BlockItemUseContext(context))) {
            return ActionResultType.FAIL;
        }

        if (!level.isClientSide) {
            BlockState eggState = ModBlocks.HATCHING_EGG.get().defaultBlockState();
            level.setBlock(placePos, eggState, 3);
            TileEntity te = level.getBlockEntity(placePos);
            if (te instanceof HatchingEggBlockEntity) {
                HatchingEggBlockEntity eggBe = (HatchingEggBlockEntity) te;
                DinoEggData data = getEggData(context.getItemInHand());
                PlayerEntity player = context.getPlayer();
                eggBe.initialize(data, player != null ? player.getUUID() : null);
            }
            level.playSound(null, placePos, SoundEvents.TURTLE_EGG_CRACK, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (context.getPlayer() == null || !context.getPlayer().abilities.instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltipComponents, ITooltipFlag tooltipFlag) {
        DinoEggData data = getEggData(stack);
        DinoSpecies sp = data.species();
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.species",
                new TranslationTextComponent("species.dinohatch." + sp.getId()))
                .withStyle(TextFormatting.GREEN));
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.rarity",
                new TranslationTextComponent("rarity.dinohatch." + sp.getRarity().getId())
                        .withStyle(sp.getRarity().getChatColor())));
        tooltipComponents.add(new TranslationTextComponent("tooltip.dinohatch.hatching_egg_hint")
                .withStyle(TextFormatting.GRAY));
    }
}
