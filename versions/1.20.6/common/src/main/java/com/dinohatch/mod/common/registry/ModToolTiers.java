package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.platform.Services;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class ModToolTiers {
    public static final Tier ANCIENT_CLAW = Services.PLATFORM.createToolTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            950,
            9.5F,
            3.5F,
            16,
            () -> Ingredient.of(ModItems.ANCIENT_CLAW.get())
    );
}
