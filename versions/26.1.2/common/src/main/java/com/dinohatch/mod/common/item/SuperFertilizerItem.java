package com.dinohatch.mod.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SuperFertilizerItem extends Item {
    public SuperFertilizerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        boolean grewAny = false;

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
                BlockState state = serverLevel.getBlockState(pos);
                if (state.getBlock() instanceof BonemealableBlock bonemealable) {
                    for (int attempt = 0; attempt < 8; attempt++) {
                        state = serverLevel.getBlockState(pos);
                        if (!(state.getBlock() instanceof BonemealableBlock current)) {
                            break;
                        }
                        if (!current.isValidBonemealTarget(serverLevel, pos, state)) {
                            break;
                        }
                        if (current.isBonemealSuccess(serverLevel, serverLevel.getRandom(), pos, state)) {
                            current.performBonemeal(serverLevel, serverLevel.getRandom(), pos, state);
                            grewAny = true;
                        }
                    }
                    if (grewAny) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                                5, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
            }
            if (grewAny) {
                serverLevel.playSound(null, center, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.1F);
                if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }

        return grewAny || level.isClientSide() ? (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME) : InteractionResult.PASS;
    }
}
