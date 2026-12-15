package com.dinohatch.mod.forge.client;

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
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class DinoHatchForgeClient {
    public static void register(BusGroup modBus) {
        DinoClientEvents.init();
        ItemTintSources.ID_MAPPER.put(DinoEggTintSource.ID, DinoEggTintSource.MAP_CODEC);
        FMLClientSetupEvent.getBus(modBus).addListener(DinoHatchForgeClient::onClientSetup);
        RegisterKeyMappingsEvent.getBus(modBus).addListener(DinoHatchForgeClient::registerKeyMappings);
        EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(DinoHatchForgeClient::registerRenderers);

        TickEvent.ClientTickEvent.Post.BUS.addListener((TickEvent.ClientTickEvent.Post e) -> {
            DinoClientEvents.onClientTick();
            DinoVisualShowcase.onClientTick();
        });
        CustomizeGuiOverlayEvent.Chat.BUS.addListener((CustomizeGuiOverlayEvent.Chat e) -> {
            DinoClientEvents.onRenderHud(e.getGuiGraphics());
        });
        TickEvent.RenderTickEvent.Post.BUS.addListener((TickEvent.RenderTickEvent.Post e) -> {
            DinoVisualShowcase.onRenderFramePost();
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
