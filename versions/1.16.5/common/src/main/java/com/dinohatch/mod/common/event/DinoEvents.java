package com.dinohatch.mod.common.event;

import com.dinohatch.mod.common.registry.ModItems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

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

        if (source.isFire()) {
            if (petrifiedPieces >= 4) {
                entity.clearFire();
                return -1.0F;
            }
            return amount * (1.0F - petrifiedPieces * 0.20F);
        } else if (source == DamageSource.FALL) {
            float reduction = Math.min(0.85F, petrifiedPieces * 0.20F);
            return amount * (1.0F - reduction);
        }
        return amount;
    }

    private static int countPetrifiedArmorPieces(LivingEntity entity) {
        int count = 0;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlotType.HEAD))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlotType.CHEST))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlotType.LEGS))) count++;
        if (isPetrifiedPiece(entity.getItemBySlot(EquipmentSlotType.FEET))) count++;
        return count;
    }

    private static boolean isPetrifiedPiece(ItemStack stack) {
        return stack.getItem() == ModItems.PETRIFIED_HELMET.get()
                || stack.getItem() == ModItems.PETRIFIED_CHESTPLATE.get()
                || stack.getItem() == ModItems.PETRIFIED_LEGGINGS.get()
                || stack.getItem() == ModItems.PETRIFIED_BOOTS.get();
    }
}
