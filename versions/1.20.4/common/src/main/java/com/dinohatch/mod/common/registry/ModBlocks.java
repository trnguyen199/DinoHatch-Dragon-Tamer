package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.block.FeedingTroughBlock;
import com.dinohatch.mod.common.block.HatchingEggBlock;
import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.platform.Services;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

public class ModBlocks {
    public static final Supplier<Block> FOSSILIFEROUS_STONE = Services.REGISTRY.registerBlock("fossiliferous_stone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final Supplier<Block> DEEPSLATE_FOSSILIFEROUS_STONE = Services.REGISTRY.registerBlock("deepslate_fossiliferous_stone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final Supplier<IncubatorBlock> INCUBATOR = Services.REGISTRY.registerBlock("incubator",
            () -> new IncubatorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(IncubatorBlock.LIT) ? 13 : 0)));

    public static final Supplier<HatchingEggBlock> HATCHING_EGG = Services.REGISTRY.registerBlock("hatching_egg",
            () -> new HatchingEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.BONE_BLOCK)
                    .noOcclusion()));

    public static final Supplier<FeedingTroughBlock> FEEDING_TROUGH = Services.REGISTRY.registerBlock("feeding_trough",
            () -> new FeedingTroughBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static void init() {
    }
}
