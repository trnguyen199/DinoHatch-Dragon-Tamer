package com.dinohatch.mod.forge;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.event.DinoEvents;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.forge.client.DinoHatchForgeClient;
import com.dinohatch.mod.forge.platform.ForgeRegistryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import software.bernie.geckolib3.GeckoLib;

@Mod(DinoHatchMod.MOD_ID)
public class DinoHatchForge {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DinoHatchMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static ConfiguredFeature<?, ?> fossilOreBase;
    private static ConfiguredFeature<?, ?> fossilOreRich;
    private static ConfiguredFeature<?, ?> deepFossilOre;

    public DinoHatchForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        GeckoLib.initialize();
        DinoHatchMod.init();
        ForgeRegistryHelper.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingAttack);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, this::onBiomeLoading);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            DinoHatchForgeClient.init(modBus);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        int id = 0;
        CHANNEL.registerMessage(id++, DinoCycleAiPayload.class,
                DinoCycleAiPayload::encode,
                DinoCycleAiPayload::decode,
                (payload, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayerEntity sender = ctx.get().getSender();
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
                        ServerPlayerEntity sender = ctx.get().getSender();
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
                        ServerPlayerEntity sender = ctx.get().getSender();
                        if (sender != null) {
                            DinoRideInputPayload.handle(payload, sender);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                });

        event.enqueueWork(() -> {
            ForgeRegistryHelper.registerLootFunctions();
            fossilOreBase = Registry.register(
                    WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(DinoHatchMod.MOD_ID, "fossiliferous_ore_base"),
                    Feature.ORE.configured(new OreFeatureConfig(
                                    OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                                    ModBlocks.FOSSILIFEROUS_STONE.get().defaultBlockState(), 7))
                            .range(45).squared().count(10));
            fossilOreRich = Registry.register(
                    WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(DinoHatchMod.MOD_ID, "fossiliferous_ore_rich"),
                    Feature.ORE.configured(new OreFeatureConfig(
                                    OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                                    ModBlocks.FOSSILIFEROUS_STONE.get().defaultBlockState(), 8))
                            .range(45).squared().count(18));
            deepFossilOre = Registry.register(
                    WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(DinoHatchMod.MOD_ID, "deepslate_fossiliferous_ore"),
                    Feature.ORE.configured(new OreFeatureConfig(
                                    OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                                    ModBlocks.DEEPSLATE_FOSSILIFEROUS_STONE.get().defaultBlockState(), 6))
                            .range(16).squared().count(6));
        });
    }

    private void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category cat = event.getCategory();
        if (cat == Biome.Category.NETHER || cat == Biome.Category.THEEND) {
            return;
        }
        if (fossilOreBase == null || fossilOreRich == null || deepFossilOre == null) {
            return;
        }
        boolean isRich = cat == Biome.Category.JUNGLE
                || cat == Biome.Category.SWAMP
                || cat == Biome.Category.DESERT
                || cat == Biome.Category.OCEAN
                || cat == Biome.Category.MESA;
        event.getGeneration().addFeature(
                GenerationStage.Decoration.UNDERGROUND_ORES,
                isRich ? fossilOreRich : fossilOreBase
        );
        event.getGeneration().addFeature(
                GenerationStage.Decoration.UNDERGROUND_ORES,
                deepFossilOre
        );
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes(event::put);
    }

    private void onLivingAttack(LivingAttackEvent event) {
        float modified = DinoEvents.modifyIncomingDamage(event.getEntityLiving(), event.getSource(), event.getAmount());
        if (modified < 0.0F) {
            event.setCanceled(true);
        }
    }

    private void onLivingHurt(LivingHurtEvent event) {
        float modified = DinoEvents.modifyIncomingDamage(event.getEntityLiving(), event.getSource(), event.getAmount());
        if (modified < 0.0F) {
            event.setCanceled(true);
        } else {
            event.setAmount(modified);
        }
    }
}
