package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.DinoHatchMod;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

public class ModArmorMaterials {
    public static final TagKey<Item> PETRIFIED_REPAIR = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "petrified_repair"));

    public static final ArmorMaterial PETRIFIED = new ArmorMaterial(
            30,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 3);
                map.put(ArmorType.LEGGINGS, 6);
                map.put(ArmorType.CHESTPLATE, 8);
                map.put(ArmorType.HELMET, 3);
                map.put(ArmorType.BODY, 10);
            }),
            14,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            2.0F,
            0.05F,
            PETRIFIED_REPAIR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, "petrified"))
    );

    public static void init() {
    }
}
