package com.dinohatch.mod.client.renderer;

import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.registry.ModDataComponents;
import com.dinohatch.mod.common.registry.ModItems;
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

public class HatchingEggBlockEntityRenderer implements BlockEntityRenderer<HatchingEggBlockEntity> {
    public HatchingEggBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(HatchingEggBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay, Vec3 cameraPos) {
        ItemStack stack = new ItemStack(ModItems.HATCHING_DRAGON_EGG.get());
        stack.set(ModDataComponents.EGG_DATA.get(), be.getEggData());

        poseStack.pushPose();
        long time = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float t = time + partialTick;
        float wobbleZ = (float) Math.sin(t * 0.72F) * 9.0F;
        float wobbleX = (float) Math.cos(t * 0.54F) * 5.0F;
        float pulse = 1.0F + (float) Math.sin(t * 0.30F) * 0.05F;

        poseStack.translate(0.5D, 0.34D, 0.5D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobbleZ));
        poseStack.mulPose(Axis.XP.rotationDegrees(wobbleX));
        poseStack.scale(1.15F * pulse, 1.15F * pulse, 1.15F * pulse);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, bufferSource, be.getLevel(), 0);
        poseStack.popPose();
    }
}
