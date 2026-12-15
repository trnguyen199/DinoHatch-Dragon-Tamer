package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class IncubatorBlockEntityRenderer implements BlockEntityRenderer<IncubatorBlockEntity> {
    public IncubatorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(IncubatorBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
        ItemStack egg = be.getDisplayedEgg();
        if (egg.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float t = gameTime + partialTick;
        boolean lit = be.getBlockState().getValue(IncubatorBlock.LIT);
        float bob = lit ? (float) Math.sin(t * 0.14F) * 0.035F : 0.0F;
        float shake = lit ? (float) Math.sin(t * 0.9F) * 3.5F : 0.0F;
        float pulse = lit ? 1.0F + (float) Math.sin(t * 0.22F) * 0.045F : 1.0F;

        poseStack.translate(0.5D, 0.70D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * (lit ? 2.8F : 0.8F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(shake));
        poseStack.scale(0.68F * pulse, 0.68F * pulse, 0.68F * pulse);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        itemRenderer.renderStatic(egg, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, bufferSource, be.getLevel(), 0);
        poseStack.popPose();
    }
}
