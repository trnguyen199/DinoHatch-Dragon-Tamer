package com.dinohatch.mod.common.effect;

import com.dinohatch.mod.DinoHatchMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class PrehistoricFearEffect extends MobEffect {
    public PrehistoricFearEffect() {
        super(MobEffectCategory.HARMFUL, 0x5C2C1E);
        this.addAttributeModifier(
                Attributes.ARMOR,
                ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "fear_armor_reduction"),
                -0.30D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "fear_damage_reduction"),
                -0.25D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}
