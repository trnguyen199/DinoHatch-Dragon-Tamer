package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class DinoGeoRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<BaseDinoEntity, R> {
    public DinoGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new DinoGeoModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    @SuppressWarnings("unchecked")
    public R createRenderState() {
        return (R) (Object) new LivingEntityRenderState();
    }

    @Override
    public void render(R renderState, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (!renderState.hasGeckolibData(DataTickets.PACKED_LIGHT)) {
            renderState.addGeckolibData(DataTickets.PACKED_LIGHT, packedLight);
        }
        super.render(renderState, poseStack, bufferSource, packedLight);
    }

    @Override
    public RenderType getRenderType(R renderState, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    protected float getShadowRadius(R renderState) {
        GrowthStage stage = renderState.getOrDefaultGeckolibData(DinoGeoModel.STAGE_TICKET, GrowthStage.HATCHLING);
        return 0.8F * stage.getScale();
    }
}
