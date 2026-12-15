package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

public class PetrifiedArmorModel extends GeoModel<PetrifiedArmorItem> {
    @Override
    public ResourceLocation getModelResource(PetrifiedArmorItem animatable, @Nullable GeoRenderer<PetrifiedArmorItem> renderer) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "geo/item/armor/petrified_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(PetrifiedArmorItem animatable, @Nullable GeoRenderer<PetrifiedArmorItem> renderer) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "textures/item/armor/petrified_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(PetrifiedArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "animations/item/armor/petrified_armor.animation.json");
    }
}
