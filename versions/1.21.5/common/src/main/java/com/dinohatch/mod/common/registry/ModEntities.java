package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.entity.IgnisWyvernEntity;
import com.dinohatch.mod.common.entity.PlesiosaurEntity;
import com.dinohatch.mod.common.entity.QuetzalcoatlusEntity;
import com.dinohatch.mod.common.entity.TyrannosaurusEntity;
import com.dinohatch.mod.common.entity.VelociraptorEntity;
import com.dinohatch.mod.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ModEntities {
    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, name));
    }

    public static final Supplier<EntityType<IgnisWyvernEntity>> IGNIS_WYVERN =
            Services.REGISTRY.registerEntity("ignis_wyvern", () -> EntityType.Builder.of(IgnisWyvernEntity::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.8F)
                    .fireImmune()
                    .build(key("ignis_wyvern")));

    public static final Supplier<EntityType<VelociraptorEntity>> VELOCIRAPTOR =
            Services.REGISTRY.registerEntity("velociraptor", () -> EntityType.Builder.of(VelociraptorEntity::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.2F)
                    .build(key("velociraptor")));

    public static final Supplier<EntityType<PlesiosaurEntity>> PLESIOSAUR =
            Services.REGISTRY.registerEntity("plesiosaur", () -> EntityType.Builder.of(PlesiosaurEntity::new, MobCategory.WATER_CREATURE)
                    .sized(1.7F, 1.3F)
                    .build(key("plesiosaur")));

    public static final Supplier<EntityType<QuetzalcoatlusEntity>> QUETZALCOATLUS =
            Services.REGISTRY.registerEntity("quetzalcoatlus", () -> EntityType.Builder.of(QuetzalcoatlusEntity::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.6F)
                    .build(key("quetzalcoatlus")));

    public static final Supplier<EntityType<TyrannosaurusEntity>> TYRANNOSAURUS =
            Services.REGISTRY.registerEntity("tyrannosaurus", () -> EntityType.Builder.of(TyrannosaurusEntity::new, MobCategory.CREATURE)
                    .sized(2.1F, 2.5F)
                    .build(key("tyrannosaurus")));

    public static EntityType<? extends BaseDinoEntity> getEntityType(DinoSpecies species) {
        return switch (species) {
            case IGNIS_WYVERN -> IGNIS_WYVERN.get();
            case VELOCIRAPTOR -> VELOCIRAPTOR.get();
            case PLESIOSAUR -> PLESIOSAUR.get();
            case QUETZALCOATLUS -> QUETZALCOATLUS.get();
            case TYRANNOSAURUS -> TYRANNOSAURUS.get();
        };
    }

    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> consumer) {
        consumer.accept(IGNIS_WYVERN.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.IGNIS_WYVERN).build());
        consumer.accept(VELOCIRAPTOR.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.VELOCIRAPTOR).build());
        consumer.accept(PLESIOSAUR.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.PLESIOSAUR).build());
        consumer.accept(QUETZALCOATLUS.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.QUETZALCOATLUS).build());
        consumer.accept(TYRANNOSAURUS.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.TYRANNOSAURUS).build());
    }

    public static void init() {
    }
}
