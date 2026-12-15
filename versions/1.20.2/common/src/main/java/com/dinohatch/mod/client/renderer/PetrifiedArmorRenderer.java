package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class PetrifiedArmorRenderer extends GeoArmorRenderer<PetrifiedArmorItem> {
    public PetrifiedArmorRenderer() {
        super(new PetrifiedArmorModel());
    }

    @Override
    public RenderType getRenderType(PetrifiedArmorItem animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
