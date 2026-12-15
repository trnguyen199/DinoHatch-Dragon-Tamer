package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class HatchingEggItem extends Item {
    public HatchingEggItem(Properties properties) {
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
        Level level = context.getLevel();
        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        BlockState existing = level.getBlockState(placePos);
        if (!existing.canBeReplaced()) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            BlockState eggState = ModBlocks.HATCHING_EGG.get().defaultBlockState();
            level.setBlock(placePos, eggState, 3);
            if (level.getBlockEntity(placePos) instanceof HatchingEggBlockEntity eggBe) {
                DinoEggData data = getEggData(context.getItemInHand());
                Player player = context.getPlayer();
                eggBe.initialize(data, player != null ? player.getUUID() : null);
            }
            level.playSound(null, placePos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay tooltipDisplay,
                                java.util.function.Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        DinoEggData data = getEggData(stack);
        DinoSpecies sp = data.species();
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.species",
                Component.translatable("species.dinohatch." + sp.getId()))
                .withStyle(ChatFormatting.GREEN));
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.rarity",
                Component.translatable("rarity.dinohatch." + sp.getRarity().getId())
                        .withStyle(sp.getRarity().getChatColor())));
        tooltipAdder.accept(Component.translatable("tooltip.dinohatch.hatching_egg_hint")
                .withStyle(ChatFormatting.GRAY));
    }
}
