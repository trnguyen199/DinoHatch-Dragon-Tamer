package com.dinohatch.mod.neoforge;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.event.DinoEvents;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModBlockEntities;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.neoforge.client.DinoHatchNeoForgeClient;
import com.dinohatch.mod.neoforge.platform.NeoForgeRegistryHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@Mod(DinoHatchMod.MOD_ID)
public class DinoHatchNeoForge {
    public DinoHatchNeoForge(IEventBus modEventBus) {
        DinoHatchMod.init();
        NeoForgeRegistryHelper.registerAll(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerNetworking);
        modEventBus.addListener(this::registerCapabilities);

        NeoForge.EVENT_BUS.addListener(this::onLivingIncomingDamage);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            DinoHatchNeoForgeClient.register(modEventBus);
        }
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes((type, attrs) -> event.put(type, attrs));
    }

    private void registerNetworking(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(DinoCycleAiPayload.TYPE, DinoCycleAiPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> DinoCycleAiPayload.handle(payload, ctx.player())));
        registrar.playToServer(DinoRenamePayload.TYPE, DinoRenamePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> DinoRenamePayload.handle(payload, ctx.player())));
        registrar.playToServer(DinoRideInputPayload.TYPE, DinoRideInputPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> DinoRideInputPayload.handle(payload, ctx.player())));
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.INCUBATOR.get(),
                (be, side) -> side == null ? VanillaContainerWrapper.of(be) : new WorldlyContainerWrapper(be, side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FEEDING_TROUGH.get(),
                (be, side) -> VanillaContainerWrapper.of(be));
    }

    private void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        float updated = DinoEvents.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount());
        if (updated < 0.0F) {
            event.setCanceled(true);
        } else {
            event.setAmount(updated);
        }
    }
}
