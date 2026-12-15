package com.dinohatch.mod.forge.client;

import com.dinohatch.mod.client.DinoClientEvents;
import com.dinohatch.mod.client.DinoKeyMappings;
import com.dinohatch.mod.client.renderer.DinoGeoRenderer;
import com.dinohatch.mod.client.renderer.HatchingEggBlockEntityRenderer;
import com.dinohatch.mod.client.renderer.IncubatorBlockEntityRenderer;
import com.dinohatch.mod.client.renderer.PetrifiedArmorRenderer;
import com.dinohatch.mod.client.screen.DinoScreen;
import com.dinohatch.mod.client.screen.FeedingTroughScreen;
import com.dinohatch.mod.client.screen.IncubatorScreen;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModMenuTypes;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

public class DinoHatchForgeClient {
    public static void init(IEventBus modBus) {
        modBus.addListener(DinoHatchForgeClient::clientSetup);
        modBus.addListener(DinoHatchForgeClient::registerItemColors);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                DinoClientEvents.onClientTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RenderGameOverlayEvent.Post e) -> {
            if (e.getType() == RenderGameOverlayEvent.ElementType.HOTBAR) {
                DinoClientEvents.onRenderHud(e.getMatrixStack());
            }
        });
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        DinoClientEvents.init();
        event.enqueueWork(() -> {
            RenderTypeLookup.setRenderLayer(ModBlocks.INCUBATOR.get(), RenderType.cutout());
            RenderTypeLookup.setRenderLayer(ModBlocks.HATCHING_EGG.get(), RenderType.cutout());
            RenderTypeLookup.setRenderLayer(ModBlocks.FEEDING_TROUGH.get(), RenderType.cutout());

            ScreenManager.register(ModMenuTypes.INCUBATOR_MENU.get(), IncubatorScreen::new);
            ScreenManager.register(ModMenuTypes.FEEDING_TROUGH_MENU.get(), FeedingTroughScreen::new);
            ScreenManager.register(ModMenuTypes.DINO_MENU.get(), DinoScreen::new);

            RenderingRegistry.registerEntityRenderingHandler(ModEntities.IGNIS_WYVERN.get(), DinoGeoRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntities.VELOCIRAPTOR.get(), DinoGeoRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntities.PLESIOSAUR.get(), DinoGeoRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntities.QUETZALCOATLUS.get(), DinoGeoRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntities.TYRANNOSAURUS.get(), DinoGeoRenderer::new);

            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.INCUBATOR.get(), IncubatorBlockEntityRenderer::new);
            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.HATCHING_EGG.get(), HatchingEggBlockEntityRenderer::new);

            ClientRegistry.registerKeyBinding(DinoKeyMappings.DESCEND);
            ClientRegistry.registerKeyBinding(DinoKeyMappings.SKILL);

            GeoArmorRenderer.registerArmorRenderer(PetrifiedArmorItem.class, PetrifiedArmorRenderer::new);
        });
    }

    private static void registerItemColors(ColorHandlerEvent.Item event) {
        DinoClientEvents.registerItemColors((color, item) -> event.getItemColors().register(color, item));
    }
}
