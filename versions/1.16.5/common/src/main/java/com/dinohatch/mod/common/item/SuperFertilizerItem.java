package com.dinohatch.mod.common.item;

import net.minecraft.block.BlockState;
import net.minecraft.block.IGrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class SuperFertilizerItem extends Item {
    public SuperFertilizerItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        World level = context.getLevel();
        BlockPos center = context.getClickedPos();
        boolean grewAny = false;

        if (!level.isClientSide && level instanceof ServerWorld) {
            ServerWorld serverLevel = (ServerWorld) level;
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
                BlockState state = serverLevel.getBlockState(pos);
                if (state.getBlock() instanceof IGrowable) {
                    boolean grewThis = false;
                    for (int attempt = 0; attempt < 8; attempt++) {
                        state = serverLevel.getBlockState(pos);
                        if (!(state.getBlock() instanceof IGrowable)) {
                            break;
                        }
                        IGrowable current = (IGrowable) state.getBlock();
                        if (!current.isValidBonemealTarget(serverLevel, pos, state, false)) {
                            break;
                        }
                        if (current.isBonemealSuccess(serverLevel, serverLevel.random, pos, state)) {
                            current.performBonemeal(serverLevel, serverLevel.random, pos, state);
                            grewAny = true;
                            grewThis = true;
                        }
                    }
                    if (grewThis) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                                5, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
            }
            if (grewAny) {
                serverLevel.playSound(null, center, SoundEvents.GRASS_BREAK, SoundCategory.BLOCKS, 1.0F, 1.2F);
                if (context.getPlayer() == null || !context.getPlayer().abilities.instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }

        return grewAny || level.isClientSide ? ActionResultType.sidedSuccess(level.isClientSide) : ActionResultType.PASS;
    }
}
