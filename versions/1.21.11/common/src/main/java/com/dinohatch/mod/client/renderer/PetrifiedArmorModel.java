package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class PetrifiedArmorModel extends GeoModel<PetrifiedArmorItem> {
    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "item/armor/petrified_armor");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "textures/item/armor/petrified_armor.png");
    }

    @Override
    public Identifier getAnimationResource(PetrifiedArmorItem animatable) {
        return Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "item/armor/petrified_armor");
    }
}
