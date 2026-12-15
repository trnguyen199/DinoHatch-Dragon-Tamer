package com.dinohatch.mod.common.event;

import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class DinoEvents {
    /**
     * Adjusts incoming fire/fall damage for entities wearing Petrified Armor.
     * Returns -1.0F if the damage should be completely canceled.
     */
    public static float modifyIncomingDamage(LivingEntity entity, DamageSource source, float amount) {
        int petrifiedPieces = countPetrifiedArmorPieces(entity);
        if (petrifiedPieces <= 0) {
            return amount;
        }

        if (source.is(DamageTypeTags.IS_FIRE)) {
            if (petrifiedPieces >= 4) {
                entity.clearFire();
                return -1.0F;
            }
            return amount * (1.0F - petrifiedPieces * 0.20F);
        } else if (source.is(DamageTypeTags.IS_FALL)) {
            float reduction = Math.min(0.85F, petrifiedPieces * 0.20F);
            return amount * (1.0F - reduction);
        }
        return amount;
    }

    private static int countPetrifiedArmorPieces(LivingEntity entity) {
        int count = 0;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlot.HEAD))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlot.CHEST))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlot.LEGS))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlot.FEET))) count++;
        return count;
    }

    private static boolean isPetrifiedPiece(ItemStack stack) {
        return stack.is(ModItems.PETRIFIED_HELMET.get())
                || stack.is(ModItems.PETRIFIED_CHESTPLATE.get())
                || stack.is(ModItems.PETRIFIED_LEGGINGS.get())
                || stack.is(ModItems.PETRIFIED_BOOTS.get());
    }
}
