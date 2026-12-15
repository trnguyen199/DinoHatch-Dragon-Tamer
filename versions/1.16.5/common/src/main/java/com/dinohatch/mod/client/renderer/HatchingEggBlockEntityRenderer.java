package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.registry.ModItems;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.vector.Vector3f;

public class HatchingEggBlockEntityRenderer extends TileEntityRenderer<HatchingEggBlockEntity> {
    public HatchingEggBlockEntityRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(HatchingEggBlockEntity be, float partialTick, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight, int packedOverlay) {
        ItemStack stack = new ItemStack(ModItems.HATCHING_DRAGON_EGG.get());
        DinoEggData.writeToStack(stack, be.getEggData());

        poseStack.pushPose();
        long time = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float t = time + partialTick;
        float wobbleZ = (float) Math.sin(t * 0.72F) * 9.0F;
        float wobbleX = (float) Math.cos(t * 0.54F) * 5.0F;
        float pulse = 1.0F + (float) Math.sin(t * 0.30F) * 0.05F;

        poseStack.translate(0.5D, 0.34D, 0.5D);
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(wobbleZ));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(wobbleX));
        poseStack.scale(1.15F * pulse, 1.15F * pulse, 1.15F * pulse);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        itemRenderer.renderStatic(stack, ItemCameraTransforms.TransformType.FIXED, packedLight, packedOverlay,
                poseStack, bufferSource);
        poseStack.popPose();
    }
}
