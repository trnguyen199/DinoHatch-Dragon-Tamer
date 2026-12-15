package com.dinohatch.mod.fabric.client;

import com.dinohatch.mod.client.DinoClientEvents;
import com.dinohatch.mod.client.DinoKeyMappings;
import com.dinohatch.mod.client.DinoVisualShowcase;
import com.dinohatch.mod.client.renderer.DinoGeoRenderer;
import com.dinohatch.mod.client.renderer.HatchingEggBlockEntityRenderer;
import com.dinohatch.mod.client.renderer.IncubatorBlockEntityRenderer;
import com.dinohatch.mod.client.screen.DinoScreen;
import com.dinohatch.mod.client.screen.FeedingTroughScreen;
import com.dinohatch.mod.client.screen.IncubatorScreen;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.network.FriendlyByteBuf;

public class DinoHatchFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DinoClientEvents.init();

        MenuScreens.register(ModMenuTypes.INCUBATOR_MENU.get(), IncubatorScreen::new);
        MenuScreens.register(ModMenuTypes.FEEDING_TROUGH_MENU.get(), FeedingTroughScreen::new);
        MenuScreens.register(ModMenuTypes.DINO_MENU.get(), DinoScreen::new);

        KeyBindingHelper.registerKeyBinding(DinoKeyMappings.DESCEND);
        KeyBindingHelper.registerKeyBinding(DinoKeyMappings.SKILL);

        DinoClientEvents.registerItemColors(ColorProviderRegistry.ITEM::register);

        EntityRendererRegistry.register(ModEntities.IGNIS_WYVERN.get(), DinoGeoRenderer::new);
        EntityRendererRegistry.register(ModEntities.VELOCIRAPTOR.get(), DinoGeoRenderer::new);
        EntityRendererRegistry.register(ModEntities.PLESIOSAUR.get(), DinoGeoRenderer::new);
        EntityRendererRegistry.register(ModEntities.QUETZALCOATLUS.get(), DinoGeoRenderer::new);
        EntityRendererRegistry.register(ModEntities.TYRANNOSAURUS.get(), DinoGeoRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.INCUBATOR.get(), IncubatorBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.HATCHING_EGG.get(), HatchingEggBlockEntityRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            DinoClientEvents.onClientTick();
            DinoVisualShowcase.onClientTick();
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> DinoClientEvents.onRenderHud(guiGraphics));
    }

    public static void sendToServer(Object payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        if (payload instanceof DinoCycleAiPayload p) {
            DinoCycleAiPayload.encode(p, buf);
            ClientPlayNetworking.send(DinoCycleAiPayload.ID, buf);
        } else if (payload instanceof DinoRenamePayload p) {
            DinoRenamePayload.encode(p, buf);
            ClientPlayNetworking.send(DinoRenamePayload.ID, buf);
        } else if (payload instanceof DinoRideInputPayload p) {
            DinoRideInputPayload.encode(p, buf);
            ClientPlayNetworking.send(DinoRideInputPayload.ID, buf);
        }
    }
}
