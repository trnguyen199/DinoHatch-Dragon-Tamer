package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.layer.LayerGlowingAreasGeo;

public class DinoGeoRenderer extends GeoEntityRenderer<BaseDinoEntity> {
    public DinoGeoRenderer(EntityRendererManager renderManager) {
        super(renderManager, new DinoGeoModel());
        addLayer(new LayerGlowingAreasGeo<>(
                this,
                entity -> getGeoModelProvider().getTextureLocation(entity),
                entity -> getGeoModelProvider().getModelLocation(entity),
                RenderType::eyes
        ));
    }

    @Override
    public RenderType getRenderType(BaseDinoEntity animatable, float partialTick, MatrixStack stack,
                                    IRenderTypeBuffer renderTypeBuffer, com.mojang.blaze3d.vertex.IVertexBuilder vertexBuilder,
                                    int packedLightIn, ResourceLocation textureLocation) {
        return RenderType.entityCutoutNoCull(textureLocation);
    }

    @Override
    public void render(BaseDinoEntity entity, float entityYaw, float partialTick, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight) {
        float scale = entity.getGrowthStage().getScale();
        this.shadowRadius = 0.8F * scale;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
