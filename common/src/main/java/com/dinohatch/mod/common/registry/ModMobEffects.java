package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.effect.BleedingEffect;
import com.dinohatch.mod.common.effect.PrehistoricFearEffect;
import com.dinohatch.mod.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

import java.util.function.Supplier;

public class ModMobEffects {
    public static final Supplier<Holder<MobEffect>> BLEEDING =
            Services.REGISTRY.registerMobEffect("bleeding", BleedingEffect::new);

    public static final Supplier<Holder<MobEffect>> PREHISTORIC_FEAR =
            Services.REGISTRY.registerMobEffect("prehistoric_fear", PrehistoricFearEffect::new);

    public static void init() {
    }
}
