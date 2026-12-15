package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.dinohatch.mod.platform.Services;
import net.minecraft.tileentity.TileEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {
    @SuppressWarnings("unchecked")
    public static final Supplier<TileEntityType<IncubatorBlockEntity>> INCUBATOR =
            Services.REGISTRY.registerBlockEntity("incubator", (pos, state) -> new IncubatorBlockEntity(), ModBlocks.INCUBATOR);

    @SuppressWarnings("unchecked")
    public static final Supplier<TileEntityType<HatchingEggBlockEntity>> HATCHING_EGG =
            Services.REGISTRY.registerBlockEntity("hatching_egg", (pos, state) -> new HatchingEggBlockEntity(), ModBlocks.HATCHING_EGG);

    @SuppressWarnings("unchecked")
    public static final Supplier<TileEntityType<FeedingTroughBlockEntity>> FEEDING_TROUGH =
            Services.REGISTRY.registerBlockEntity("feeding_trough", (pos, state) -> new FeedingTroughBlockEntity(), ModBlocks.FEEDING_TROUGH);

    public static void init() {
    }
}
