package com.dinohatch.mod.fabric;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class DinoHatchFabric implements ModInitializer {
    private static final TagKey<Biome> FOSSIL_RICH_BIOMES = TagKey.create(
            Registries.BIOME, Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "fossil_rich_biomes"));

    @Override
    public void onInitialize() {
        DinoHatchMod.init();

        ModEntities.registerAttributes(FabricDefaultAttributeRegistry::register);
        registerNetworking();
        registerWorldgen();
    }

    private static void registerNetworking() {
        PayloadTypeRegistry.serverboundPlay().register(DinoCycleAiPayload.TYPE, DinoCycleAiPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DinoRenamePayload.TYPE, DinoRenamePayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DinoRideInputPayload.TYPE, DinoRideInputPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DinoCycleAiPayload.TYPE, (payload, context) ->
                context.server().execute(() -> DinoCycleAiPayload.handle(payload, context.player())));
        ServerPlayNetworking.registerGlobalReceiver(DinoRenamePayload.TYPE, (payload, context) ->
                context.server().execute(() -> DinoRenamePayload.handle(payload, context.player())));
        ServerPlayNetworking.registerGlobalReceiver(DinoRideInputPayload.TYPE, (payload, context) ->
                context.server().execute(() -> DinoRideInputPayload.handle(payload, context.player())));
    }

    private static void registerWorldgen() {
        ResourceKey<PlacedFeature> baseOre = ResourceKey.create(
                Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "fossiliferous_ore_base"));
        ResourceKey<PlacedFeature> richOre = ResourceKey.create(
                Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "fossiliferous_ore_rich"));

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, baseOre);
        BiomeModifications.addFeature(BiomeSelectors.tag(FOSSIL_RICH_BIOMES), GenerationStep.Decoration.UNDERGROUND_ORES, richOre);
    }
}
