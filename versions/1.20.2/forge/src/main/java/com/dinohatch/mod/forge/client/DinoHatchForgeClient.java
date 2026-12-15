package com.dinohatch.mod.forge.client;

import com.dinohatch.mod.client.DinoClientEvents;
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
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class DinoHatchForgeClient {
    public static void register(IEventBus modBus) {
        DinoClientEvents.init();
        modBus.addListener(DinoHatchForgeClient::onClientSetup);
        modBus.addListener(DinoHatchForgeClient::registerKeyMappings);
        modBus.addListener(DinoHatchForgeClient::registerItemColors);
        modBus.addListener(DinoHatchForgeClient::registerRenderers);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                DinoClientEvents.onClientTick();
                DinoVisualShowcase.onClientTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((CustomizeGuiOverlayEvent.Chat e) -> {
            DinoClientEvents.onRenderHud(e.getGuiGraphics());
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                DinoVisualShowcase.onRenderFramePost();
            }
        });
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.INCUBATOR_MENU.get(), IncubatorScreen::new);
            MenuScreens.register(ModMenuTypes.FEEDING_TROUGH_MENU.get(), FeedingTroughScreen::new);
            MenuScreens.register(ModMenuTypes.DINO_MENU.get(), DinoScreen::new);
        });
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(DinoKeyMappings.DESCEND);
        event.register(DinoKeyMappings.SKILL);
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        DinoClientEvents.registerItemColors(event::register);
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
