package com.dinohatch.mod.common.registry;

import com.dinohatch.mod.DinoHatchMod;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.item.AncientClawPickaxeItem;
import com.dinohatch.mod.common.item.AncientClawSwordItem;
import com.dinohatch.mod.common.item.AncientHeartItem;
import com.dinohatch.mod.common.item.DinoCompendiumItem;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.item.PetrifiedArmorItem;
import com.dinohatch.mod.common.item.SuperFertilizerItem;
import com.dinohatch.mod.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.function.Supplier;

public class ModItems {
    private static ResourceKey<Item> key(String name) {
        return ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(DinoHatchMod.MOD_ID, name));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(key(name));
    }

    private static Item.Properties blockProps(String name) {
        return new Item.Properties().setId(key(name)).useBlockDescriptionPrefix();
    }

    // Block items
    public static final Supplier<BlockItem> FOSSILIFEROUS_STONE = Services.REGISTRY.registerItem(
            "fossiliferous_stone", () -> new BlockItem(ModBlocks.FOSSILIFEROUS_STONE.get(), blockProps("fossiliferous_stone")));
    public static final Supplier<BlockItem> DEEPSLATE_FOSSILIFEROUS_STONE = Services.REGISTRY.registerItem(
            "deepslate_fossiliferous_stone", () -> new BlockItem(ModBlocks.DEEPSLATE_FOSSILIFEROUS_STONE.get(), blockProps("deepslate_fossiliferous_stone")));
    public static final Supplier<BlockItem> INCUBATOR = Services.REGISTRY.registerItem(
            "incubator", () -> new BlockItem(ModBlocks.INCUBATOR.get(), blockProps("incubator")));
    public static final Supplier<BlockItem> FEEDING_TROUGH = Services.REGISTRY.registerItem(
            "feeding_trough", () -> new BlockItem(ModBlocks.FEEDING_TROUGH.get(), blockProps("feeding_trough")));

    // Mining drops & crafting materials
    public static final Supplier<Item> CRUSHED_FOSSIL = Services.REGISTRY.registerItem("crushed_fossil",
            () -> new Item(props("crushed_fossil")));
    public static final Supplier<Item> FOSSIL_BONE = Services.REGISTRY.registerItem("fossil_bone",
            () -> new Item(props("fossil_bone")));
    public static final Supplier<SuperFertilizerItem> SUPER_FERTILIZER = Services.REGISTRY.registerItem("super_fertilizer",
            () -> new SuperFertilizerItem(props("super_fertilizer")));
    public static final Supplier<Item> AMBER_SHARD = Services.REGISTRY.registerItem("amber_shard",
            () -> new Item(props("amber_shard").rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> ANCIENT_CLAW = Services.REGISTRY.registerItem("ancient_claw",
            () -> new Item(props("ancient_claw").rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> PETRIFIED_SCALE = Services.REGISTRY.registerItem("petrified_scale",
            () -> new Item(props("petrified_scale").rarity(Rarity.UNCOMMON)));
    public static final Supplier<AncientHeartItem> ANCIENT_HEART = Services.REGISTRY.registerItem("ancient_heart",
            () -> new AncientHeartItem(props("ancient_heart").rarity(Rarity.RARE).stacksTo(16)));

    // Eggs
    public static final Supplier<DormantEggItem> DORMANT_DRAGON_EGG = Services.REGISTRY.registerItem("dormant_dragon_egg",
            () -> new DormantEggItem(props("dormant_dragon_egg")
                    .rarity(Rarity.RARE)
                    .stacksTo(1)
                    .component(ModDataComponents.EGG_DATA.get(), DinoEggData.of(DinoSpecies.VELOCIRAPTOR))));

    public static final Supplier<HatchingEggItem> HATCHING_DRAGON_EGG = Services.REGISTRY.registerItem("hatching_dragon_egg",
            () -> new HatchingEggItem(props("hatching_dragon_egg")
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)
                    .component(ModDataComponents.EGG_DATA.get(), DinoEggData.of(DinoSpecies.VELOCIRAPTOR))));

    // Ancient Claw Tools & Weapons
    public static final Supplier<AncientClawSwordItem> ANCIENT_CLAW_SWORD = Services.REGISTRY.registerItem("ancient_claw_sword",
            () -> new AncientClawSwordItem(ModToolTiers.ANCIENT_CLAW, 3.0F, -2.3F, props("ancient_claw_sword")));

    public static final Supplier<AncientClawPickaxeItem> ANCIENT_CLAW_PICKAXE = Services.REGISTRY.registerItem("ancient_claw_pickaxe",
            () -> new AncientClawPickaxeItem(ModToolTiers.ANCIENT_CLAW, 1.0F, -2.6F, props("ancient_claw_pickaxe")));

    // Petrified Scale Armor (3D GeckoLib)
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_HELMET = Services.REGISTRY.registerItem("petrified_helmet",
            () -> new PetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorType.HELMET,
                    props("petrified_helmet").durability(ArmorType.HELMET.getDurability(30))));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_CHESTPLATE = Services.REGISTRY.registerItem("petrified_chestplate",
            () -> new PetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorType.CHESTPLATE,
                    props("petrified_chestplate").durability(ArmorType.CHESTPLATE.getDurability(30))));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_LEGGINGS = Services.REGISTRY.registerItem("petrified_leggings",
            () -> new PetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorType.LEGGINGS,
                    props("petrified_leggings").durability(ArmorType.LEGGINGS.getDurability(30))));
    public static final Supplier<PetrifiedArmorItem> PETRIFIED_BOOTS = Services.REGISTRY.registerItem("petrified_boots",
            () -> new PetrifiedArmorItem(ModArmorMaterials.PETRIFIED, ArmorType.BOOTS,
                    props("petrified_boots").durability(ArmorType.BOOTS.getDurability(30))));

    // Dino Equipment
    public static final Supplier<Item> PREHISTORIC_SADDLE = Services.REGISTRY.registerItem("prehistoric_saddle",
            () -> new Item(props("prehistoric_saddle").stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> PREHISTORIC_ARMOR = Services.REGISTRY.registerItem("prehistoric_armor",
            () -> new Item(props("prehistoric_armor").stacksTo(1).rarity(Rarity.RARE)));
    public static final Supplier<DinoCompendiumItem> DINO_COMPENDIUM = Services.REGISTRY.registerItem("dino_compendium",
            () -> new DinoCompendiumItem(props("dino_compendium").stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static void init() {
    }
}
