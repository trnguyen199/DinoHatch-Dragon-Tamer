package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3f;

public class IncubatorBlockEntityRenderer extends TileEntityRenderer<IncubatorBlockEntity> {
    public IncubatorBlockEntityRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(IncubatorBlockEntity be, float partialTick, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight, int packedOverlay) {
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
        poseStack.mulPose(Vector3f.YP.rotationDegrees(t * (lit ? 2.8F : 0.8F)));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(shake));
        poseStack.scale(0.68F * pulse, 0.68F * pulse, 0.68F * pulse);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        itemRenderer.renderStatic(egg, ItemCameraTransforms.TransformType.FIXED, packedLight, packedOverlay,
                poseStack, bufferSource);
        poseStack.popPose();
    }
}
