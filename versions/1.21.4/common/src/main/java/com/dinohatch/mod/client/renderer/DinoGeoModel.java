package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

public class DinoGeoModel extends GeoModel<BaseDinoEntity> {
    @Override
    public ResourceLocation getModelResource(BaseDinoEntity animatable, @Nullable GeoRenderer<BaseDinoEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "geo/entity/" + animatable.getSpecies().getId() + ".geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureResource(BaseDinoEntity animatable, @Nullable GeoRenderer<BaseDinoEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "textures/entity/" + animatable.getSpecies().getId() + ".png"
        );
    }

    @Override
    public ResourceLocation getAnimationResource(BaseDinoEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "animations/entity/" + animatable.getSpecies().getId() + ".animation.json"
        );
    }

    @Override
    public void setCustomAnimations(BaseDinoEntity animatable, long instanceId, AnimationState<BaseDinoEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        GrowthStage stage = animatable.getGrowthStage();
        boolean saddled = animatable.isSaddled();
        boolean armored = animatable.isArmored();

        for (GeoBone bone : getAnimationProcessor().getRegisteredBones()) {
            String name = bone.getName();
            if (name.startsWith("evo_juvenile")) {
                bone.setHidden(!stage.isAtLeast(GrowthStage.JUVENILE));
            } else if (name.startsWith("evo_sub_adult")) {
                bone.setHidden(!stage.isAtLeast(GrowthStage.SUB_ADULT));
            } else if (name.startsWith("evo_adult")) {
                bone.setHidden(!stage.isAtLeast(GrowthStage.ADULT));
            } else if (name.startsWith("evo_elder")) {
                bone.setHidden(!stage.isAtLeast(GrowthStage.ELDER));
            } else if (name.startsWith("evo_apex")) {
                bone.setHidden(!stage.isAtLeast(GrowthStage.APEX_ANCIENT));
            } else if (name.startsWith("equip_saddle")) {
                bone.setHidden(!saddled);
            } else if (name.startsWith("equip_armor")) {
                bone.setHidden(!armored);
            }
        }
    }
}
