package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class DinoGeoModel extends GeoModel<BaseDinoEntity> {
    public static final DataTicket<DinoSpecies> SPECIES_TICKET = DataTicket.create("dinohatch_species", DinoSpecies.class);
    public static final DataTicket<GrowthStage> STAGE_TICKET = DataTicket.create("dinohatch_stage", GrowthStage.class);
    public static final DataTicket<Boolean> SADDLED_TICKET = DataTicket.create("dinohatch_saddled", Boolean.class);
    public static final DataTicket<Boolean> ARMORED_TICKET = DataTicket.create("dinohatch_armored", Boolean.class);

    @Override
    public void addAdditionalStateData(BaseDinoEntity animatable, Object relatedObject, GeoRenderState renderState) {
        renderState.addGeckolibData(SPECIES_TICKET, animatable.getSpecies());
        renderState.addGeckolibData(STAGE_TICKET, animatable.getGrowthStage());
        renderState.addGeckolibData(SADDLED_TICKET, animatable.isSaddled());
        renderState.addGeckolibData(ARMORED_TICKET, animatable.isArmored());
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        DinoSpecies species = renderState.getOrDefaultGeckolibData(SPECIES_TICKET, DinoSpecies.IGNIS_WYVERN);
        return Identifier.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "entity/" + species.getId()
        );
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        DinoSpecies species = renderState.getOrDefaultGeckolibData(SPECIES_TICKET, DinoSpecies.IGNIS_WYVERN);
        return Identifier.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "textures/entity/" + species.getId() + ".png"
        );
    }

    @Override
    public Identifier getAnimationResource(BaseDinoEntity animatable) {
        return Identifier.fromNamespaceAndPath(
                DinoHatchMod.MOD_ID,
                "entity/" + animatable.getSpecies().getId()
        );
    }
}
