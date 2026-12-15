package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.platform.Services;
import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;

public class ModToolTiers {
    public static final IItemTier ANCIENT_CLAW = Services.PLATFORM.createToolTier(
            3,
            950,
            9.5F,
            3.5F,
            16,
            () -> Ingredient.of(ModItems.ANCIENT_CLAW.get())
    );
}
