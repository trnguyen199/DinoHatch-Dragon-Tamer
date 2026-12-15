package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.block.FeedingTroughBlock;
import com.dinohatch.mod.common.block.HatchingEggBlock;
import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.platform.Services;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraftforge.common.ToolType;

import java.util.function.Supplier;

public class ModBlocks {
    public static final Supplier<Block> FOSSILIFEROUS_STONE = Services.REGISTRY.registerBlock("fossiliferous_stone",
            () -> new Block(AbstractBlock.Properties.copy(Blocks.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .harvestTool(ToolType.PICKAXE)
                    .harvestLevel(2)
                    .sound(SoundType.STONE)));

    public static final Supplier<Block> DEEPSLATE_FOSSILIFEROUS_STONE = Services.REGISTRY.registerBlock("deepslate_fossiliferous_stone",
            () -> new Block(AbstractBlock.Properties.copy(Blocks.STONE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .harvestTool(ToolType.PICKAXE)
                    .harvestLevel(2)
                    .sound(SoundType.STONE)));

    public static final Supplier<IncubatorBlock> INCUBATOR = Services.REGISTRY.registerBlock("incubator",
            () -> new IncubatorBlock(AbstractBlock.Properties.of(Material.METAL, MaterialColor.METAL)
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .harvestTool(ToolType.PICKAXE)
                    .harvestLevel(2)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(IncubatorBlock.LIT) ? 13 : 0)));

    public static final Supplier<HatchingEggBlock> HATCHING_EGG = Services.REGISTRY.registerBlock("hatching_egg",
            () -> new HatchingEggBlock(AbstractBlock.Properties.of(Material.EGG, MaterialColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.BONE_BLOCK)
                    .noOcclusion()));

    public static final Supplier<FeedingTroughBlock> FEEDING_TROUGH = Services.REGISTRY.registerBlock("feeding_trough",
            () -> new FeedingTroughBlock(AbstractBlock.Properties.of(Material.WOOD, MaterialColor.WOOD)
                    .strength(2.0F)
                    .harvestTool(ToolType.AXE)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static void init() {
    }
}
