package com.dinohatch.mod.fabric;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.network.DinoCycleAiPayload;
import com.dinohatch.mod.common.network.DinoRenamePayload;
import com.dinohatch.mod.common.network.DinoRideInputPayload;
import com.dinohatch.mod.common.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class DinoHatchFabric implements ModInitializer {
    private static final TagKey<Biome> FOSSIL_RICH_BIOMES = TagKey.create(
            Registries.BIOME, new ResourceLocation(DinoHatchMod.MOD_ID, "fossil_rich_biomes"));

    @Override
    public void onInitialize() {
        DinoHatchMod.init();

        ModEntities.registerAttributes(FabricDefaultAttributeRegistry::register);
        registerNetworking();
        registerWorldgen();
    }

    private static void registerNetworking() {
        ServerPlayNetworking.registerGlobalReceiver(DinoCycleAiPayload.ID, (server, player, handler, buf, responseSender) -> {
            DinoCycleAiPayload payload = DinoCycleAiPayload.decode(buf);
            server.execute(() -> DinoCycleAiPayload.handle(payload, player));
        });
        ServerPlayNetworking.registerGlobalReceiver(DinoRenamePayload.ID, (server, player, handler, buf, responseSender) -> {
            DinoRenamePayload payload = DinoRenamePayload.decode(buf);
            server.execute(() -> DinoRenamePayload.handle(payload, player));
        });
        ServerPlayNetworking.registerGlobalReceiver(DinoRideInputPayload.ID, (server, player, handler, buf, responseSender) -> {
            DinoRideInputPayload payload = DinoRideInputPayload.decode(buf);
            server.execute(() -> DinoRideInputPayload.handle(payload, player));
        });
    }

    private static void registerWorldgen() {
        ResourceKey<PlacedFeature> baseOre = ResourceKey.create(
                Registries.PLACED_FEATURE, new ResourceLocation(DinoHatchMod.MOD_ID, "fossiliferous_ore_base"));
        ResourceKey<PlacedFeature> richOre = ResourceKey.create(
                Registries.PLACED_FEATURE, new ResourceLocation(DinoHatchMod.MOD_ID, "fossiliferous_ore_rich"));

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, baseOre);
        BiomeModifications.addFeature(BiomeSelectors.tag(FOSSIL_RICH_BIOMES), GenerationStep.Decoration.UNDERGROUND_ORES, richOre);
    }
}
