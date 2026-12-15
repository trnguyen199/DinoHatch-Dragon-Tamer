package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.registry.ModDataComponents;
import com.dinohatch.mod.common.registry.ModItems;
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

public class HatchingEggBlockEntityRenderer implements BlockEntityRenderer<HatchingEggBlockEntity, HatchingEggBlockEntityRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public HatchingEggBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HatchingEggBlockEntity be, State state, float partialTick, Vec3 cameraPos,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPos, breakProgress);
        ItemStack stack = new ItemStack(ModItems.HATCHING_DRAGON_EGG.get());
        stack.set(ModDataComponents.EGG_DATA.get(), be.getEggData());
        state.time = (be.getLevel() != null ? be.getLevel().getGameTime() : 0L) + partialTick;
        this.itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();
        float t = state.time;
        float wobbleZ = (float) Math.sin(t * 0.72F) * 9.0F;
        float wobbleX = (float) Math.cos(t * 0.54F) * 5.0F;
        float pulse = 1.0F + (float) Math.sin(t * 0.30F) * 0.05F;

        poseStack.translate(0.5D, 0.34D, 0.5D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobbleZ));
        poseStack.mulPose(Axis.XP.rotationDegrees(wobbleX));
        poseStack.scale(1.15F * pulse, 1.15F * pulse, 1.15F * pulse);

        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float time;
    }
}
