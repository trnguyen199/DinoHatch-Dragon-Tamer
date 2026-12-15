package com.dinohatch.mod.forge;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.event.DinoEvents;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.forge.client.DinoHatchForgeClient;
import com.dinohatch.mod.forge.platform.ForgeRegistryHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

@Mod(DinoHatchMod.MOD_ID)
public class DinoHatchForge {
    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public DinoHatchForge(FMLJavaModLoadingContext context) {
        BusGroup modBus = context.getModBusGroup();
        DinoHatchMod.init();
        ForgeRegistryHelper.registerAll(modBus);

        registerNetworking();

        EntityAttributeCreationEvent.getBus(modBus).addListener(this::registerAttributes);
        LivingAttackEvent.BUS.addListener(this::onLivingAttack);
        LivingHurtEvent.BUS.addListener(this::onLivingHurt);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            DinoHatchForgeClient.register(modBus);
        }
    }

    private void registerNetworking() {
        CHANNEL.messageBuilder(DinoCycleAiPayload.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(DinoCycleAiPayload.STREAM_CODEC)
                .consumerMainThread((payload, ctx) -> {
                    ServerPlayer sender = ctx.getSender();
                    if (sender != null) {
                        DinoCycleAiPayload.handle(payload, sender);
                    }
                })
                .add();

        CHANNEL.messageBuilder(DinoRenamePayload.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(DinoRenamePayload.STREAM_CODEC)
                .consumerMainThread((payload, ctx) -> {
                    ServerPlayer sender = ctx.getSender();
                    if (sender != null) {
                        DinoRenamePayload.handle(payload, sender);
                    }
                })
                .add();

        CHANNEL.messageBuilder(DinoRideInputPayload.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(DinoRideInputPayload.STREAM_CODEC)
                .consumerMainThread((payload, ctx) -> {
                    ServerPlayer sender = ctx.getSender();
                    if (sender != null) {
                        DinoRideInputPayload.handle(payload, sender);
                    }
                })
                .add();
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes((type, attrs) -> event.put(type, attrs));
    }

    private boolean onLivingAttack(LivingAttackEvent event) {
        return DinoEvents.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount()) < 0.0F;
    }

    private boolean onLivingHurt(LivingHurtEvent event) {
        float updated = DinoEvents.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount());
        if (updated < 0.0F) {
            return true;
        }
        event.setAmount(updated);
        return false;
    }
}
