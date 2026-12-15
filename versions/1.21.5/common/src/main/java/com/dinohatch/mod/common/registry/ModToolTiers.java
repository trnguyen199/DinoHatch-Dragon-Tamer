package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.DinoHatchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModToolTiers {
    public static final TagKey<Item> ANCIENT_CLAW_REPAIR = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "ancient_claw_repair"));

    public static final ToolMaterial ANCIENT_CLAW = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            950,
            9.5F,
            3.5F,
            16,
            ANCIENT_CLAW_REPAIR
    );
}
