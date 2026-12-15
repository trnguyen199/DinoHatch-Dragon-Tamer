package com.dinohatch.mod.neoforge.client;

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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

public class DinoHatchNeoForgeClient {
    public static void register(IEventBus modEventBus) {
        DinoClientEvents.init();
        modEventBus.addListener(DinoHatchNeoForgeClient::registerScreens);
        modEventBus.addListener(DinoHatchNeoForgeClient::registerKeyMappings);
        modEventBus.addListener(DinoHatchNeoForgeClient::registerTintSources);
        modEventBus.addListener(DinoHatchNeoForgeClient::registerRenderers);

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            DinoClientEvents.onClientTick();
            DinoVisualShowcase.onClientTick();
        });
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Post e) -> {
            if (e.getName().equals(VanillaGuiLayers.HOTBAR)) {
                DinoClientEvents.onRenderHud(e.getGuiGraphics());
            }
        });
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Post e) -> DinoVisualShowcase.onRenderFramePost());
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.INCUBATOR_MENU.get(), IncubatorScreen::new);
        event.register(ModMenuTypes.FEEDING_TROUGH_MENU.get(), FeedingTroughScreen::new);
        event.register(ModMenuTypes.DINO_MENU.get(), DinoScreen::new);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(DinoKeyMappings.DESCEND);
        event.register(DinoKeyMappings.SKILL);
    }

    private static void registerTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(DinoEggTintSource.ID, DinoEggTintSource.MAP_CODEC);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.IGNIS_WYVERN.get(), DinoGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.VELOCIRAPTOR.get(), DinoGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.PLESIOSAUR.get(), DinoGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.QUETZALCOATLUS.get(), DinoGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.TYRANNOSAURUS.get(), DinoGeoRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.INCUBATOR.get(), IncubatorBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.HATCHING_EGG.get(), HatchingEggBlockEntityRenderer::new);
    }
}
