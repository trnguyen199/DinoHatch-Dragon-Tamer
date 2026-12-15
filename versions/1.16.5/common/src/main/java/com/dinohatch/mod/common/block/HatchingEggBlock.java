package com.dinohatch.mod.common.block;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import javax.annotation.Nullable;

public class HatchingEggBlock extends ContainerBlock {
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 10.0D, 12.0D);

    public HatchingEggBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void playerDestroy(World level, PlayerEntity player, BlockPos pos, BlockState state,
                              @Nullable TileEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (!level.isClientSide && blockEntity instanceof HatchingEggBlockEntity) {
            HatchingEggBlockEntity eggBe = (HatchingEggBlockEntity) blockEntity;
            ItemStack drop = new ItemStack(ModItems.HATCHING_DRAGON_EGG.get());
            DinoEggData.writeToStack(drop, eggBe.getEggData());
            popResource(level, pos, drop);
        }
    }

    @Nullable
    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new HatchingEggBlockEntity();
    }
}
