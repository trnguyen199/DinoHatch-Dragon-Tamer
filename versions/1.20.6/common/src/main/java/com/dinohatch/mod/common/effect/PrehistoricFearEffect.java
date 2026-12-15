package com.dinohatch.mod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class PrehistoricFearEffect extends MobEffect {
    public PrehistoricFearEffect() {
        super(MobEffectCategory.HARMFUL, 0x5C2C1E);
        this.addAttributeModifier(
                Attributes.ARMOR,
                "a2f4b1d0-6e81-4b92-8a11-000000000001",
                -0.30D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                "a2f4b1d0-6e81-4b92-8a11-000000000002",
                -0.25D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}
