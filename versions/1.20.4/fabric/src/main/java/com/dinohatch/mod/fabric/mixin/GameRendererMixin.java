package com.dinohatch.mod.fabric.mixin;

import com.dinohatch.mod.client.DinoVisualShowcase;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void dinohatch$onRenderFramePost(float partialTicks, long nanoTime, boolean renderLevel, CallbackInfo ci) {
        DinoVisualShowcase.onRenderFramePost();
    }
}
