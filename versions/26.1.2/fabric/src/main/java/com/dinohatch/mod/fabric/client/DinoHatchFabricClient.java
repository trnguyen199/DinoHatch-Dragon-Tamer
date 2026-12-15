package com.dinohatch.mod.fabric.client;

import com.dinohatch.mod.client.DinoClientEvents;
import com.dinohatch.mod.client.DinoEggTintSource;
import com.dinohatch.mod.client.DinoKeyMappings;
import com.dinohatch.mod.client.DinoVisualShowcase;
import com.dinohatch.mod.client.renderer.DinoGeoRenderer;
import com.dinohatch.mod.client.renderer.HatchingEggBlockEntityRenderer;
import com.dinohatch.mod.client.renderer.IncubatorBlockEntityRenderer;
import com.dinohatch.mod.client.screen.DinoScreen;
import com.dinohatch.mod.client.screen.FeedingTroughScreen;
import com.dinohatch.mod.client.screen.IncubatorScreen;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public class DinoHatchFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DinoClientEvents.init();
        ItemTintSources.ID_MAPPER.put(DinoEggTintSource.ID, DinoEggTintSource.MAP_CODEC);

        MenuScreens.register(ModMenuTypes.INCUBATOR_MENU.get(), IncubatorScreen::new);
        MenuScreens.register(ModMenuTypes.FEEDING_TROUGH_MENU.get(), FeedingTroughScreen::new);
        MenuScreens.register(ModMenuTypes.DINO_MENU.get(), DinoScreen::new);

        KeyMappingHelper.registerKeyMapping(DinoKeyMappings.DESCEND);
        KeyMappingHelper.registerKeyMapping(DinoKeyMappings.SKILL);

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

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("dinohatch", "riding_hud"),
                (guiGraphics, tickCounter) -> DinoClientEvents.onRenderHud(guiGraphics));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }
}
