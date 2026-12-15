package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class IncubatorBlockEntityRenderer implements BlockEntityRenderer<IncubatorBlockEntity, IncubatorBlockEntityRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public IncubatorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(IncubatorBlockEntity be, State state, float partialTick, Vec3 cameraPos,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, breakProgress);
        ItemStack egg = be.getDisplayedEgg();
        if (egg.isEmpty()) {
            state.item.clear();
            return;
        }
        state.time = (be.getLevel() != null ? be.getLevel().getGameTime() : 0L) + partialTick;
        state.lit = be.getBlockState().getValue(IncubatorBlock.LIT);
        this.itemModelResolver.updateForTopItem(state.item, egg, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.item.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        float t = state.time;
        float bob = state.lit ? (float) Math.sin(t * 0.14F) * 0.035F : 0.0F;
        float shake = state.lit ? (float) Math.sin(t * 0.9F) * 3.5F : 0.0F;
        float pulse = state.lit ? 1.0F + (float) Math.sin(t * 0.22F) * 0.045F : 1.0F;

        poseStack.translate(0.5D, 0.70D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * (state.lit ? 2.8F : 0.8F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(shake));
        poseStack.scale(0.68F * pulse, 0.68F * pulse, 0.68F * pulse);

        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float time;
        public boolean lit;
    }
}
