package com.dinohatch.mod.common.effect;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;

public class PrehistoricFearEffect extends Effect {
    public PrehistoricFearEffect() {
        super(EffectType.HARMFUL, 0x5C2C1E);
        this.addAttributeModifier(
                Attributes.ARMOR,
                "a2f4b1d0-6e81-4b92-8a11-000000000001",
                -0.30D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                "a2f4b1d0-6e81-4b92-8a11-000000000002",
                -0.25D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}
