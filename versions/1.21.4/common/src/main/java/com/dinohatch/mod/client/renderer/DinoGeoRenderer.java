package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.entity.BaseDinoEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class DinoGeoRenderer extends GeoEntityRenderer<BaseDinoEntity> {
    public DinoGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new DinoGeoModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public RenderType getRenderType(BaseDinoEntity animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void extractRenderState(BaseDinoEntity entity, EntityRenderState reusedState, float partialTick) {
        float scale = entity.getGrowthStage().getScale();
        this.shadowRadius = 0.8F * scale;
        super.extractRenderState(entity, reusedState, partialTick);
    }
}
