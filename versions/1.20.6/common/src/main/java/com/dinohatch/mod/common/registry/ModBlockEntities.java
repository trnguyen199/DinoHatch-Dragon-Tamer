package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.dinohatch.mod.platform.Services;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {
    @SuppressWarnings("unchecked")
    public static final Supplier<BlockEntityType<IncubatorBlockEntity>> INCUBATOR =
            Services.REGISTRY.registerBlockEntity("incubator", IncubatorBlockEntity::new, ModBlocks.INCUBATOR);

    @SuppressWarnings("unchecked")
    public static final Supplier<BlockEntityType<HatchingEggBlockEntity>> HATCHING_EGG =
            Services.REGISTRY.registerBlockEntity("hatching_egg", HatchingEggBlockEntity::new, ModBlocks.HATCHING_EGG);

    @SuppressWarnings("unchecked")
    public static final Supplier<BlockEntityType<FeedingTroughBlockEntity>> FEEDING_TROUGH =
            Services.REGISTRY.registerBlockEntity("feeding_trough", FeedingTroughBlockEntity::new, ModBlocks.FEEDING_TROUGH);

    public static void init() {
    }
}
