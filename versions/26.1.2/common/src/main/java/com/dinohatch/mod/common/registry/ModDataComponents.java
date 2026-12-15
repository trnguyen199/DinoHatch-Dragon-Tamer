package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.platform.Services;
import net.minecraft.core.component.DataComponentType;

import java.util.function.Supplier;

public class ModDataComponents {
    public static final Supplier<DataComponentType<DinoEggData>> EGG_DATA =
            Services.REGISTRY.registerDataComponent("egg_data", builder -> builder
                    .persistent(DinoEggData.CODEC)
                    .networkSynchronized(DinoEggData.STREAM_CODEC));

    public static void init() {
    }
}
