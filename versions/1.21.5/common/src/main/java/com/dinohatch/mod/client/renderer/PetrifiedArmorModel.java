package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class PetrifiedArmorModel extends GeoModel<PetrifiedArmorItem> {
    @Override
    public ResourceLocation getModelResource(GeoRenderState renderState) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "item/armor/petrified_armor");
    }

    @Override
    public ResourceLocation getTextureResource(GeoRenderState renderState) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "textures/item/armor/petrified_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(PetrifiedArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "item/armor/petrified_armor");
    }
}
