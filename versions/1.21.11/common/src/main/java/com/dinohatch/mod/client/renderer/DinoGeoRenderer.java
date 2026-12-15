package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

public class DinoGeoRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<BaseDinoEntity, R> {
    public DinoGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new DinoGeoModel());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        R renderState = renderPassInfo.renderState();
        GrowthStage stage = renderState.getOrDefaultGeckolibData(DinoGeoModel.STAGE_TICKET, GrowthStage.HATCHLING);
        boolean saddled = Boolean.TRUE.equals(renderState.getOrDefaultGeckolibData(DinoGeoModel.SADDLED_TICKET, false));
        boolean armored = Boolean.TRUE.equals(renderState.getOrDefaultGeckolibData(DinoGeoModel.ARMORED_TICKET, false));
        for (GeoBone bone : renderPassInfo.model().topLevelBones()) {
            applyBoneVisibility(bone, snapshots, stage, saddled, armored);
        }
    }

    private void applyBoneVisibility(GeoBone bone, BoneSnapshots snapshots, GrowthStage stage, boolean saddled, boolean armored) {
        String name = bone.name();
        boolean hide = false;
        if (name.startsWith("evo_juvenile")) {
            hide = !stage.isAtLeast(GrowthStage.JUVENILE);
        } else if (name.startsWith("evo_sub_adult")) {
            hide = !stage.isAtLeast(GrowthStage.SUB_ADULT);
        } else if (name.startsWith("evo_adult")) {
            hide = !stage.isAtLeast(GrowthStage.ADULT);
        } else if (name.startsWith("evo_elder")) {
            hide = !stage.isAtLeast(GrowthStage.ELDER);
        } else if (name.startsWith("evo_apex")) {
            hide = !stage.isAtLeast(GrowthStage.APEX_ANCIENT);
        } else if (name.startsWith("equip_saddle")) {
            hide = !saddled;
        } else if (name.startsWith("equip_armor")) {
            hide = !armored;
        }
        if (hide) {
            snapshots.get(bone).skipRender(true).skipChildrenRender(true);
        }
        for (GeoBone child : bone.children()) {
            applyBoneVisibility(child, snapshots, stage, saddled, armored);
        }
    }

    @Override
    public RenderType getRenderType(R renderState, Identifier texture) {
        return RenderTypes.entityCutoutNoCull(texture);
    }

    @Override
    protected float getShadowRadius(R renderState) {
        GrowthStage stage = renderState.getOrDefaultGeckolibData(DinoGeoModel.STAGE_TICKET, GrowthStage.HATCHLING);
        return 0.8F * stage.getScale();
    }
}
