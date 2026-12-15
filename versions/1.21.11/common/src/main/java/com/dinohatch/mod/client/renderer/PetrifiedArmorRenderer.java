package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class PetrifiedArmorRenderer<R extends HumanoidRenderState & GeoRenderState> extends GeoArmorRenderer<PetrifiedArmorItem, R> {
    public PetrifiedArmorRenderer() {
        super(new PetrifiedArmorModel());
    }

    @Override
    public RenderType getRenderType(R renderState, Identifier texture) {
        return RenderTypes.entityCutoutNoCull(texture);
    }
}
