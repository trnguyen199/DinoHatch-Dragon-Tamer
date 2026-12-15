package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class PetrifiedArmorModel extends AnimatedGeoModel<PetrifiedArmorItem> {
    @Override
    public ResourceLocation getModelLocation(PetrifiedArmorItem animatable) {
        return new ResourceLocation(DinoHatchMod.MOD_ID, "geo/item/armor/petrified_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(PetrifiedArmorItem animatable) {
        return new ResourceLocation(DinoHatchMod.MOD_ID, "textures/item/armor/petrified_armor.png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(PetrifiedArmorItem animatable) {
        return new ResourceLocation(DinoHatchMod.MOD_ID, "animations/item/armor/petrified_armor.animation.json");
    }
}
