package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.common.item.AncientClawPickaxeItem;
import com.dinohatch.mod.common.item.AncientClawSwordItem;
import com.dinohatch.mod.common.item.AncientHeartItem;
import com.dinohatch.mod.common.item.DinoCompendiumItem;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import com.dinohatch.mod.common.item.SuperFertilizerItem;
import com.dinohatch.mod.platform.Services;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.function.Supplier;

public class ModItems {
    // Block items
    public static final Supplier<BlockItem> FOSSILIFEROUS_STONE = Services.REGISTRY.registerItem(
            "fossiliferous_stone", () -> new BlockItem(ModBlocks.FOSSILIFEROUS_STONE.get(), new Item.Properties()));
    public static final Supplier<BlockItem> DEEPSLATE_FOSSILIFEROUS_STONE = Services.REGISTRY.registerItem(
            "deepslate_fossiliferous_stone", () -> new BlockItem(ModBlocks.DEEPSLATE_FOSSILIFEROUS_STONE.get(), new Item.Properties()));
    public static final Supplier<BlockItem> INCUBATOR = Services.REGISTRY.registerItem(
            "incubator", () -> new BlockItem(ModBlocks.INCUBATOR.get(), new Item.Properties()));
    public static final Supplier<BlockItem> FEEDING_TROUGH = Services.REGISTRY.registerItem(
            "feeding_trough", () -> new BlockItem(ModBlocks.FEEDING_TROUGH.get(), new Item.Properties()));

    // Mining drops & crafting materials
    public static final Supplier<Item> CRUSHED_FOSSIL = Services.REGISTRY.registerItem("crushed_fossil",
            () -> new Item(new Item.Properties()));
    public static final Supplier<Item> FOSSIL_BONE = Services.REGISTRY.registerItem("fossil_bone",
            () -> new Item(new Item.Properties()));
    public static final Supplier<SuperFertilizerItem> SUPER_FERTILIZER = Services.REGISTRY.registerItem("super_fertilizer",
            () -> new SuperFertilizerItem(new Item.Properties()));
    public static final Supplier<Item> AMBER_SHARD = Services.REGISTRY.registerItem("amber_shard",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> ANCIENT_CLAW = Services.REGISTRY.registerItem("ancient_claw",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> PETRIFIED_SCALE = Services.REGISTRY.registerItem("petrified_scale",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Supplier<AncientHeartItem> ANCIENT_HEART = Services.REGISTRY.registerItem("ancient_heart",
            () -> new AncientHeartItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));

    // Eggs
    public static final Supplier<DormantEggItem> DORMANT_DRAGON_EGG = Services.REGISTRY.registerItem("dormant_dragon_egg",
            () -> new DormantEggItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));

    public static final Supplier<HatchingEggItem> HATCHING_DRAGON_EGG = Services.REGISTRY.registerItem("hatching_dragon_egg",
            () -> new HatchingEggItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));

    // Ancient Claw Tools & Weapons
    public static final Supplier<AncientClawSwordItem> ANCIENT_CLAW_SWORD = Services.REGISTRY.registerItem("ancient_claw_sword",
            () -> new AncientClawSwordItem(ModToolTiers.ANCIENT_CLAW, 3, -2.3F, new Item.Properties()));

    public static final Supplier<AncientClawPickaxeItem> ANCIENT_CLAW_PICKAXE = Services.REGISTRY.registerItem("ancient_claw_pickaxe",
            () -> new AncientClawPickaxeItem(ModToolTiers.ANCIENT_CLAW, 1, -2.6F, new Item.Properties()));

    // Petrified Scale Armor (3D GeckoLib)
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_HELMET = Services.REGISTRY.registerItem("petrified_helmet",
            () -> Services.PLATFORM.createPetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_CHESTPLATE = Services.REGISTRY.registerItem("petrified_chestplate",
            () -> Services.PLATFORM.createPetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_LEGGINGS = Services.REGISTRY.registerItem("petrified_leggings",
            () -> Services.PLATFORM.createPetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_BOOTS = Services.REGISTRY.registerItem("petrified_boots",
            () -> Services.PLATFORM.createPetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Dino Equipment
    public static final Supplier<Item> PREHISTORIC_SADDLE = Services.REGISTRY.registerItem("prehistoric_saddle",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> PREHISTORIC_ARMOR = Services.REGISTRY.registerItem("prehistoric_armor",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Supplier<DinoCompendiumItem> DINO_COMPENDIUM = Services.REGISTRY.registerItem("dino_compendium",
            () -> new DinoCompendiumItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static void init() {
    }
}
