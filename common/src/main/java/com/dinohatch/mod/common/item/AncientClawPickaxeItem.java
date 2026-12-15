package com.dinohatch.mod.common.item;

import com.dinohatch.mod.common.registry.ModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

public class AncientClawPickaxeItem extends PickaxeItem {
    public AncientClawPickaxeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        target.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING.get(), 80, 0));
    }
}
