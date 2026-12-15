package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.entity.IgnisWyvernEntity;
import com.dinohatch.mod.common.entity.PlesiosaurEntity;
import com.dinohatch.mod.common.entity.QuetzalcoatlusEntity;
import com.dinohatch.mod.common.entity.TyrannosaurusEntity;
import com.dinohatch.mod.common.entity.VelociraptorEntity;
import com.dinohatch.mod.platform.Services;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ModEntities {
    public static final Supplier<EntityType<IgnisWyvernEntity>> IGNIS_WYVERN =
            Services.REGISTRY.registerEntity("ignis_wyvern", () -> EntityType.Builder.of(IgnisWyvernEntity::new, EntityClassification.CREATURE)
                    .sized(1.8F, 1.8F)
                    .fireImmune()
                    .build("ignis_wyvern"));

    public static final Supplier<EntityType<VelociraptorEntity>> VELOCIRAPTOR =
            Services.REGISTRY.registerEntity("velociraptor", () -> EntityType.Builder.of(VelociraptorEntity::new, EntityClassification.CREATURE)
                    .sized(1.1F, 1.2F)
                    .build("velociraptor"));

    public static final Supplier<EntityType<PlesiosaurEntity>> PLESIOSAUR =
            Services.REGISTRY.registerEntity("plesiosaur", () -> EntityType.Builder.of(PlesiosaurEntity::new, EntityClassification.WATER_CREATURE)
                    .sized(1.7F, 1.3F)
                    .build("plesiosaur"));

    public static final Supplier<EntityType<QuetzalcoatlusEntity>> QUETZALCOATLUS =
            Services.REGISTRY.registerEntity("quetzalcoatlus", () -> EntityType.Builder.of(QuetzalcoatlusEntity::new, EntityClassification.CREATURE)
                    .sized(1.8F, 1.6F)
                    .build("quetzalcoatlus"));

    public static final Supplier<EntityType<TyrannosaurusEntity>> TYRANNOSAURUS =
            Services.REGISTRY.registerEntity("tyrannosaurus", () -> EntityType.Builder.of(TyrannosaurusEntity::new, EntityClassification.CREATURE)
                    .sized(2.1F, 2.5F)
                    .build("tyrannosaurus"));

    public static EntityType<? extends BaseDinoEntity> getEntityType(DinoSpecies species) {
        switch (species) {
            case IGNIS_WYVERN:
                return IGNIS_WYVERN.get();
            case VELOCIRAPTOR:
                return VELOCIRAPTOR.get();
            case PLESIOSAUR:
                return PLESIOSAUR.get();
            case QUETZALCOATLUS:
                return QUETZALCOATLUS.get();
            case TYRANNOSAURUS:
            default:
                return TYRANNOSAURUS.get();
        }
    }

    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeModifierMap> consumer) {
        consumer.accept(IGNIS_WYVERN.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.IGNIS_WYVERN).build());
        consumer.accept(VELOCIRAPTOR.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.VELOCIRAPTOR).build());
        consumer.accept(PLESIOSAUR.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.PLESIOSAUR).build());
        consumer.accept(QUETZALCOATLUS.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.QUETZALCOATLUS).build());
        consumer.accept(TYRANNOSAURUS.get(), BaseDinoEntity.createSpeciesAttributes(DinoSpecies.TYRANNOSAURUS).build());
    }

    public static void init() {
    }
}
