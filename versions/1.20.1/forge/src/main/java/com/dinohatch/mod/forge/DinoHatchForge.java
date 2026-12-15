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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(DinoHatchMod.MOD_ID)
public class DinoHatchForge {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DinoHatchMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public DinoHatchForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        DinoHatchMod.init();
        ForgeRegistryHelper.registerAll(modBus);

        registerNetworking();

        modBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingAttack);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            DinoHatchForgeClient.register(modBus);
        }
    }

    private void registerNetworking() {
        int id = 0;
        CHANNEL.registerMessage(id++, DinoCycleAiPayload.class,
                DinoCycleAiPayload::encode,
                DinoCycleAiPayload::decode,
                (payload, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer sender = ctx.get().getSender();
                        if (sender != null) {
                            DinoCycleAiPayload.handle(payload, sender);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                });

        CHANNEL.registerMessage(id++, DinoRenamePayload.class,
                DinoRenamePayload::encode,
                DinoRenamePayload::decode,
                (payload, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer sender = ctx.get().getSender();
                        if (sender != null) {
                            DinoRenamePayload.handle(payload, sender);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                });

        CHANNEL.registerMessage(id++, DinoRideInputPayload.class,
                DinoRideInputPayload::encode,
                DinoRideInputPayload::decode,
                (payload, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer sender = ctx.get().getSender();
                        if (sender != null) {
                            DinoRideInputPayload.handle(payload, sender);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                });
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes((type, attrs) -> event.put(type, attrs));
    }

    private void onLivingAttack(LivingAttackEvent event) {
        if (DinoEvents.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount()) < 0.0F) {
            event.setCanceled(true);
        }
    }

    private void onLivingHurt(LivingHurtEvent event) {
        float updated = DinoEvents.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount());
        if (updated < 0.0F) {
            event.setCanceled(true);
        } else {
            event.setAmount(updated);
        }
    }
}
