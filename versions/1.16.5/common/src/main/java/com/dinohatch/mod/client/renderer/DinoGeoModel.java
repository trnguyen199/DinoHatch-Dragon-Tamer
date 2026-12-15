package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class DinoGeoModel extends AnimatedGeoModel<BaseDinoEntity> {
    @Override
    public ResourceLocation getModelLocation(BaseDinoEntity animatable) {
        return new ResourceLocation(
                DinoHatchMod.MOD_ID,
                "geo/entity/" + animatable.getSpecies().getId() + ".geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureLocation(BaseDinoEntity animatable) {
        return new ResourceLocation(
                DinoHatchMod.MOD_ID,
                "textures/entity/" + animatable.getSpecies().getId() + ".png"
        );
    }

    @Override
    public ResourceLocation getAnimationFileLocation(BaseDinoEntity animatable) {
        return new ResourceLocation(
                DinoHatchMod.MOD_ID,
                "animations/entity/" + animatable.getSpecies().getId() + ".animation.json"
        );
    }

    @Override
    public void setLivingAnimations(BaseDinoEntity animatable, Integer uniqueID, AnimationEvent customPredicate) {
        super.setLivingAnimations(animatable, uniqueID, customPredicate);
        GrowthStage stage = animatable.getGrowthStage();
        boolean saddled = animatable.isSaddled();
        boolean armored = animatable.isArmored();

        for (Object obj : getAnimationProcessor().getModelRendererList()) {
            IBone bone = (IBone) obj;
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
