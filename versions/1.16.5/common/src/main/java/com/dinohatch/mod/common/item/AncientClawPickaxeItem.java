package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.registry.ModMobEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.potion.EffectInstance;

public class AncientClawPickaxeItem extends PickaxeItem {
    public AncientClawPickaxeItem(IItemTier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        target.addEffect(new EffectInstance(ModMobEffects.BLEEDING.get(), 80, 0));
        return result;
    }
}
