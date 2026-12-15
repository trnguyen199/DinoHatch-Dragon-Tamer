package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.processing.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class DinoGeoModel extends GeoModel<BaseDinoEntity> {
    public static final DataTicket<DinoSpecies> SPECIES_TICKET = DataTicket.create("dinohatch_species", DinoSpecies.class);
    public static final DataTicket<GrowthStage> STAGE_TICKET = DataTicket.create("dinohatch_stage", GrowthStage.class);
    public static final DataTicket<Boolean> SADDLED_TICKET = DataTicket.create("dinohatch_saddled", Boolean.class);
    public static final DataTicket<Boolean> ARMORED_TICKET = DataTicket.create("dinohatch_armored", Boolean.class);

    @Override
    public void addAdditionalStateData(BaseDinoEntity animatable, GeoRenderState renderState) {
        renderState.addGeckolibData(SPECIES_TICKET, animatable.getSpecies());
        renderState.addGeckolibData(STAGE_TICKET, animatable.getGrowthStage());
        renderState.addGeckolibData(SADDLED_TICKET, animatable.isSaddled());
        renderState.addGeckolibData(ARMORED_TICKET, animatable.isArmored());
    }

    @Override
    public ResourceLocation getModelResource(GeoRenderState renderState) {
        DinoSpecies species = renderState.getOrDefaultGeckolibData(SPECIES_TICKET, DinoSpecies.IGNIS_WYVERN);
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "entity/" + species.getId()
        );
    }

    @Override
    public ResourceLocation getTextureResource(GeoRenderState renderState) {
        DinoSpecies species = renderState.getOrDefaultGeckolibData(SPECIES_TICKET, DinoSpecies.IGNIS_WYVERN);
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "textures/entity/" + species.getId() + ".png"
        );
    }

    @Override
    public ResourceLocation getAnimationResource(BaseDinoEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "entity/" + animatable.getSpecies().getId()
        );
    }

    @Override
    public void setCustomAnimations(AnimationState<BaseDinoEntity> animationState) {
        super.setCustomAnimations(animationState);
        GeoRenderState renderState = animationState.renderState();
        GrowthStage stage = renderState.getOrDefaultGeckolibData(STAGE_TICKET, GrowthStage.HATCHLING);
        boolean saddled = Boolean.TRUE.equals(renderState.getOrDefaultGeckolibData(SADDLED_TICKET, false));
        boolean armored = Boolean.TRUE.equals(renderState.getOrDefaultGeckolibData(ARMORED_TICKET, false));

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
