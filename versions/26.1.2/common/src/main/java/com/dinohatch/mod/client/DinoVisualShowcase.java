package com.dinohatch.mod.client;

import com.dinohatch.mod.client.screen.DinoGuideScreen;
import com.dinohatch.mod.common.block.FeedingTroughBlockEntity;
import com.dinohatch.mod.common.block.HatchingEggBlockEntity;
import com.dinohatch.mod.common.block.IncubatorBlock;
import com.dinohatch.mod.common.block.IncubatorBlockEntity;
import com.dinohatch.mod.common.component.DinoEggData;
import com.dinohatch.mod.common.data.DinoAiMode;
import com.dinohatch.mod.common.data.DinoSpecies;
import com.dinohatch.mod.common.data.GrowthStage;
import com.dinohatch.mod.common.entity.BaseDinoEntity;
import com.dinohatch.mod.common.item.DormantEggItem;
import com.dinohatch.mod.common.item.HatchingEggItem;
import com.dinohatch.mod.common.registry.ModBlocks;
import com.dinohatch.mod.common.registry.ModEntities;
import com.dinohatch.mod.common.registry.ModItems;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.List;

/**
 * Automated showcase runner (-Ddinohatch.visual_test=true):
 * Captures items/blocks, all 5 dragons & dinosaurs, all 3 mod GUIs, and live riding HUD.
 */
public class DinoVisualShowcase {
    private static boolean started = false;
    private static boolean prepared = false;
    private static int ticks = 0;
    private static int lastCaptureTick = -1;

    private static BlockPos incubatorPos;
    private static BlockPos troughPos;
    private static BaseDinoEntity showcaseQuetzal;
    private static BaseDinoEntity showcaseWyvern;

    public static boolean isEnabled() {
        return "true".equalsIgnoreCase(System.getProperty("dinohatch.visual_test"));
    }

    public static void onClientTick() {
        if (!isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!started && mc.getOverlay() == null && mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) {
            mc.options.onboardAccessibility = false;
            mc.options.save();
            mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            return;
        }
        if (!started && mc.getOverlay() == null && mc.screen != null) {
            started = true;
            mc.options.onboardAccessibility = false;
            mc.options.tutorialStep = TutorialSteps.NONE;
            mc.options.pauseOnLostFocus = false;
            mc.options.hideGui = true;
            mc.options.renderDistance().set(8);
            mc.options.fov().set(62);
            mc.getWindow().setWindowed(1600, 900);

            LevelSettings levelSettings = new LevelSettings(
                    "DinoHatch Showcase",
                    GameType.CREATIVE,
                    new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, true),
                    true,
                    WorldDataConfiguration.DEFAULT
            );
            mc.createWorldOpenFlows().createFreshLevel(
                    "dinohatch-showcase-" + System.currentTimeMillis(),
                    levelSettings,
                    new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                            .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.screen
            );
        }

        if (!started || mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            return;
        }

        if (!prepared) {
            prepared = true;
            mc.setScreen(null);
            mc.getSingleplayerServer().execute(() -> buildShowcase(mc.getSingleplayerServer()));
        }

        ticks++;

        if (ticks == 25) {
            // Shot 1 camera: Items, Eggs, Ores, Incubators, Hatching Eggs & Trough
            teleportCamera(mc, 0.5, -56.4, 10.2, 180.0F, 18.0F, true, GameType.SPECTATOR);
        } else if (ticks == 52) {
            // Shot 1B: Close-up of 32x32 Fossiliferous Ores, 3D Armor, 3D Eggs in Incubator & Ground
            teleportCamera(mc, -1.6, -58.6, 6.8, 175.0F, 14.0F, true, GameType.SPECTATOR);
        } else if (ticks == 78) {
            // 6-Stage Evolution Lineup (Ignis Wyvern: Hatchling 0.45x -> Apex Ancient 2.50x)
            teleportCamera(mc, 4.0, -54.0, 41.0, 180.0F, 13.0F, true, GameType.SPECTATOR);
        } else if (ticks == 102) {
            // Apex Ancient Group Shot: All 5 Apex Ancient (2.50x) Dragons & Dinos
            teleportCamera(mc, 32.5, -52.5, 22.0, 180.0F, 16.0F, true, GameType.SPECTATOR);
        } else if (ticks == 126) {
            // Apex Close-up 1: Ignis Wyvern (2.50x)
            teleportCamera(mc, 27.5, -54.8, 12.2, 140.0F, 12.0F, true, GameType.SPECTATOR);
        } else if (ticks == 150) {
            // Apex Close-up 2: Tyrannosaurus (2.50x) + ArmorStand scale reference
            teleportCamera(mc, 25.0, -54.2, 8.8, -125.0F, 10.0F, true, GameType.SPECTATOR);
        } else if (ticks == 174) {
            // Apex Close-up 3: Quetzalcoatlus (2.50x)
            teleportCamera(mc, 36.2, -54.5, 13.0, -140.0F, 12.0F, true, GameType.SPECTATOR);
        } else if (ticks == 198) {
            // Apex Close-up 4: Velociraptor (2.50x) + Baby Raptor comparison
            teleportCamera(mc, 28.8, -56.4, 15.2, 135.0F, 16.0F, true, GameType.SPECTATOR);
        } else if (ticks == 222) {
            // Apex Close-up 5: Plesiosaur (2.50x)
            teleportCamera(mc, 36.8, -56.0, 15.4, 138.0F, 16.0F, true, GameType.SPECTATOR);
        } else if (ticks == 248) {
            // Shot 3: Open Incubator GUI
            mc.options.hideGui = false;
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer player = getPlayer(mc.getSingleplayerServer());
                player.setGameMode(GameType.CREATIVE);
                player.teleportTo(mc.getSingleplayerServer().overworld(), 0.5, -59.0, 5.5, Set.of(), 180.0F, 10.0F, false);
                if (mc.getSingleplayerServer().overworld().getBlockEntity(incubatorPos) instanceof IncubatorBlockEntity inc) {
                    inc.setProgressTicks(inc.getMaxProgressTicks() / 2);
                    com.dinohatch.mod.platform.Services.PLATFORM.openPosMenu(player, inc, incubatorPos);
                }
            });
        } else if (ticks == 276) {
            // Shot 4: Open Entity Management GUI (Apex Quetzalcoatlus)
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer player = getPlayer(mc.getSingleplayerServer());
                player.closeContainer();
                if (showcaseQuetzal != null) {
                    player.teleportTo(mc.getSingleplayerServer().overworld(),
                            showcaseQuetzal.getX(), showcaseQuetzal.getY(), showcaseQuetzal.getZ() + 4.0D, Set.of(), 180.0F, 10.0F, false);
                    showcaseQuetzal.openCustomInventoryScreen(player);
                }
            });
        } else if (ticks == 304) {
            // Shot 5: Open Feeding Trough GUI
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer player = getPlayer(mc.getSingleplayerServer());
                player.closeContainer();
                player.teleportTo(mc.getSingleplayerServer().overworld(),
                        troughPos.getX() + 0.5D, troughPos.getY(), troughPos.getZ() + 2.0D, Set.of(), 180.0F, 15.0F, false);
                if (mc.getSingleplayerServer().overworld().getBlockEntity(troughPos) instanceof FeedingTroughBlockEntity trough) {
                    com.dinohatch.mod.platform.Services.PLATFORM.openPosMenu(player, trough, troughPos);
                }
            });
        } else if (ticks == 332) {
            // Shot 7: Open Ancient Compendium Book (Overview / Mining & Egg Rarity Odds)
            mc.execute(() -> {
                if (mc.player != null) mc.player.closeContainer();
                mc.setScreen(new DinoGuideScreen());
            });
        } else if (ticks == 358) {
            // Shot 8: Open Ancient Compendium Book (Mythic Ignis Wyvern Page)
            mc.execute(() -> mc.setScreen(new DinoGuideScreen(DinoSpecies.IGNIS_WYVERN)));
        } else if (ticks == 384) {
            // Shot 6: Riding Apex Ancient Ignis Wyvern with Live HUD
            mc.execute(() -> mc.setScreen(null));
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer player = getPlayer(mc.getSingleplayerServer());
                player.closeContainer();
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PETRIFIED_HELMET.get()));
                player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()));
                player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()));
                player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.PETRIFIED_BOOTS.get()));
                if (showcaseWyvern != null) {
                    showcaseWyvern.setNoAi(false);
                    showcaseWyvern.setFlying(true);
                    showcaseWyvern.setNoGravity(true);
                    showcaseWyvern.setPos(showcaseWyvern.getX(), -52.0D, showcaseWyvern.getZ());
                    player.startRiding(showcaseWyvern, true, true);
                }
            });
        } else if (ticks >= 415) {
            System.out.println("DINOHATCH SHOWCASE COMPLETE: All Apex, Evolution & Compendium screenshots captured!");
            mc.stop();
        }
    }

    public static void onRenderFramePost() {
        if (!isEnabled() || !prepared) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ticks == lastCaptureTick) {
            return;
        }

        String fileName = switch (ticks) {
            case 46 -> "1_items_and_blocks.png";
            case 70 -> "1b_armor_3d_closeup.png";
            case 96 -> "evolution_lineup.png";
            case 120 -> "elder_1_all_5.png";
            case 144 -> "elder_2_ignis_wyvern.png";
            case 168 -> "elder_3_tyrannosaurus.png";
            case 192 -> "elder_4_quetzalcoatlus.png";
            case 216 -> "elder_5_velociraptor.png";
            case 240 -> "elder_6_plesiosaur.png";
            case 266 -> "3_gui_incubator.png";
            case 294 -> "4_gui_dino_management.png";
            case 322 -> "5_gui_feeding_trough.png";
            case 350 -> "7_gui_compendium_overview.png";
            case 376 -> "8_gui_compendium_wyvern.png";
            case 404 -> "6_riding_wyvern_hud.png";
            default -> null;
        };
        if (fileName == null) {
            return;
        }
        lastCaptureTick = ticks;

        String testDir = System.getProperty("dinohatch.test_dir");
        String visualTag = System.getProperty("dinohatch.visual_tag", com.dinohatch.mod.platform.Services.PLATFORM.getPlatformName().toLowerCase());
        Path out = testDir != null && !testDir.isBlank()
                ? Path.of(testDir).resolve(visualTag).resolve(fileName)
                : mc.gameDirectory.toPath().resolve("captures").resolve(fileName);
        try {
            Files.createDirectories(out.getParent());
            Screenshot.takeScreenshot(mc.getMainRenderTarget(), img -> {
                try (img) {
                    img.writeToFile(out);
                    System.out.println("Saved showcase screenshot: " + out.toAbsolutePath());
                } catch (IOException e) {
                    throw new RuntimeException("Failed saving screenshot " + fileName, e);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Failed saving screenshot " + fileName, e);
        }
    }

    private static void teleportCamera(Minecraft mc, double x, double y, double z, float yaw, float pitch,
                                       boolean hideHud, GameType mode) {
        mc.options.hideGui = hideHud;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.getSingleplayerServer().execute(() -> {
            ServerPlayer player = getPlayer(mc.getSingleplayerServer());
            player.setGameMode(mode);
            player.teleportTo(mc.getSingleplayerServer().overworld(), x, y, z, Set.of(), yaw, pitch, false);
        });
    }

    private static ServerPlayer getPlayer(MinecraftServer server) {
        return server.getPlayerList().getPlayers().get(0);
    }

    private static void buildShowcase(MinecraftServer server) {
        ServerLevel level = server.overworld();
        level.clockManager().setTotalTicks(
                server.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD),
                5500L
        );
        level.getGameRules().set(GameRules.ADVANCE_TIME, false, server);
        level.getGameRules().set(GameRules.SPAWN_MOBS, false, server);
        level.getWeatherData().setClearWeatherTime(100000);
        level.getWeatherData().setRainTime(0);
        level.getWeatherData().setRaining(false);
        level.getWeatherData().setThundering(false);

        ServerPlayer player = getPlayer(server);
        int floorY = -61;

        // ===========================
        // ZONE 1: ITEMS & BLOCKS PLAZA (x = -9..10, z = -2..10)
        // ===========================
        for (int x = -10; x <= 11; x++) {
            for (int z = -2; z <= 11; z++) {
                level.setBlockAndUpdate(new BlockPos(x, floorY, z),
                        ((x + z) & 1) == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }

        // Display wall behind ItemFrames (z = 0, y = -60..-57)
        for (int x = -8; x <= 9; x++) {
            for (int y = floorY + 1; y <= floorY + 4; y++) {
                level.setBlockAndUpdate(new BlockPos(x, y, 0), Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
        }

        // Row 1 (y = -58): Materials, Tools, Saddle & Dino Armor
        List<ItemStack> row1Items = List.of(
                new ItemStack(ModItems.CRUSHED_FOSSIL.get()),
                new ItemStack(ModItems.FOSSIL_BONE.get()),
                new ItemStack(ModItems.SUPER_FERTILIZER.get()),
                new ItemStack(ModItems.AMBER_SHARD.get()),
                new ItemStack(ModItems.ANCIENT_CLAW.get()),
                new ItemStack(ModItems.PETRIFIED_SCALE.get()),
                new ItemStack(ModItems.ANCIENT_HEART.get()),
                new ItemStack(ModItems.ANCIENT_CLAW_SWORD.get()),
                new ItemStack(ModItems.ANCIENT_CLAW_PICKAXE.get()),
                new ItemStack(ModItems.PREHISTORIC_SADDLE.get()),
                new ItemStack(ModItems.PREHISTORIC_ARMOR.get()),
                new ItemStack(ModItems.DINO_COMPENDIUM.get())
        );
        for (int i = 0; i < row1Items.size(); i++) {
            placeItemFrame(level, new BlockPos(-5 + i, floorY + 3, 1), row1Items.get(i));
        }

        // Row 2 (y = -59): Petrified Armor + 5 Dormant Eggs + 3 Hatching Eggs
        List<ItemStack> row2Items = List.of(
                new ItemStack(ModItems.PETRIFIED_HELMET.get()),
                new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()),
                new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()),
                new ItemStack(ModItems.PETRIFIED_BOOTS.get()),
                DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN),
                DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.VELOCIRAPTOR),
                DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.PLESIOSAUR),
                DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.QUETZALCOATLUS),
                DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.TYRANNOSAURUS),
                HatchingEggItem.createWithSpecies(ModItems.HATCHING_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN),
                HatchingEggItem.createWithSpecies(ModItems.HATCHING_DRAGON_EGG.get(), DinoSpecies.PLESIOSAUR)
        );
        for (int i = 0; i < row2Items.size(); i++) {
            placeItemFrame(level, new BlockPos(-5 + i, floorY + 2, 1), row2Items.get(i));
        }

        // Armor stand with Petrified Armor + Sword at (-6, -60, 3)
        ArmorStand stand = new ArmorStand(EntityType.ARMOR_STAND, level);
        stand.snapTo(-5.5D, floorY + 1, 3.0D, 0.0F, 0.0F);
        stand.setShowArms(true);
        stand.setNoBasePlate(false);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PETRIFIED_HELMET.get()));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.PETRIFIED_BOOTS.get()));
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.ANCIENT_CLAW_SWORD.get()));
        level.addFreshEntity(stand);

        // Ores & Blocks showcase in front (z = 3..4)
        level.setBlockAndUpdate(new BlockPos(-3, floorY + 1, 3), ModBlocks.FOSSILIFEROUS_STONE.get().defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(-2, floorY + 1, 3), ModBlocks.DEEPSLATE_FOSSILIFEROUS_STONE.get().defaultBlockState());

        // Active Incubator with Ignis Wyvern egg + Amber Shard fuel
        incubatorPos = new BlockPos(0, floorY + 1, 3);
        level.setBlockAndUpdate(incubatorPos, ModBlocks.INCUBATOR.get().defaultBlockState()
                .setValue(IncubatorBlock.FACING, Direction.SOUTH)
                .setValue(IncubatorBlock.LIT, true));
        if (level.getBlockEntity(incubatorPos) instanceof IncubatorBlockEntity inc) {
            inc.setItem(IncubatorBlockEntity.SLOT_EGG,
                    DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.IGNIS_WYVERN));
            inc.setItem(IncubatorBlockEntity.SLOT_FUEL,
                    new ItemStack(ModItems.AMBER_SHARD.get(), 16));
        }

        // Second Incubator with Plesiosaur egg
        BlockPos inc2Pos = new BlockPos(2, floorY + 1, 3);
        level.setBlockAndUpdate(inc2Pos, ModBlocks.INCUBATOR.get().defaultBlockState()
                .setValue(IncubatorBlock.FACING, Direction.SOUTH)
                .setValue(IncubatorBlock.LIT, true));
        if (level.getBlockEntity(inc2Pos) instanceof IncubatorBlockEntity inc2) {
            inc2.setItem(IncubatorBlockEntity.SLOT_EGG,
                    DormantEggItem.createWithSpecies(ModItems.DORMANT_DRAGON_EGG.get(), DinoSpecies.PLESIOSAUR));
            inc2.setItem(IncubatorBlockEntity.SLOT_FUEL,
                    new ItemStack(Items.COAL, 12));
        }

        // Feeding Trough stocked with food
        troughPos = new BlockPos(4, floorY + 1, 3);
        level.setBlockAndUpdate(troughPos, ModBlocks.FEEDING_TROUGH.get().defaultBlockState());
        if (level.getBlockEntity(troughPos) instanceof FeedingTroughBlockEntity trough) {
            trough.setItem(0, new ItemStack(Items.BEEF, 16));
            trough.setItem(1, new ItemStack(Items.COD, 16));
            trough.setItem(2, new ItemStack(Items.SALMON, 12));
            trough.setItem(3, new ItemStack(Items.CHICKEN, 12));
            trough.setItem(4, new ItemStack(Items.APPLE, 8));
        }

        // Placed Hatching Eggs on the ground (z = 5)
        DinoSpecies[] eggSpecies = {DinoSpecies.IGNIS_WYVERN, DinoSpecies.VELOCIRAPTOR, DinoSpecies.QUETZALCOATLUS};
        for (int i = 0; i < eggSpecies.length; i++) {
            BlockPos epos = new BlockPos(-1 + i * 2, floorY + 1, 5);
            level.setBlockAndUpdate(epos, ModBlocks.HATCHING_EGG.get().defaultBlockState());
            if (level.getBlockEntity(epos) instanceof HatchingEggBlockEntity ebe) {
                ebe.initialize(DinoEggData.of(eggSpecies[i]), player.getUUID());
            }
        }

        // ===========================
        // ZONE 2: ALL 5 APEX ANCIENT (2.50x) DRAGONS & DINOSAURS SANCTUARY
        // ===========================
        for (int x = 16; x <= 50; x++) {
            for (int z = -2; z <= 18; z++) {
                boolean isPool = (x >= 27 && x <= 38 && z >= 6 && z <= 14);
                if (isPool) {
                    level.setBlockAndUpdate(new BlockPos(x, floorY - 1, z), Blocks.PRISMARINE.defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x, floorY, z), Blocks.WATER.defaultBlockState());
                } else {
                    level.setBlockAndUpdate(new BlockPos(x, floorY, z), Blocks.GRASS_BLOCK.defaultBlockState());
                }
            }
        }

        // Spawn ALL 5 species at max APEX_ANCIENT growth stage (2.50x)
        showcaseWyvern = spawnShowcaseDino(level, ModEntities.IGNIS_WYVERN.get(), player, 21.5D, floorY + 1, 5.5D,
                -30.0F, GrowthStage.APEX_ANCIENT.getMinTicks(), true, true, "Apex Ignis Wyvern");

        spawnShowcaseDino(level, ModEntities.TYRANNOSAURUS.get(), player, 32.0D, floorY + 1, 2.5D,
                -28.0F, GrowthStage.APEX_ANCIENT.getMinTicks(), true, true, "Apex Tyrannosaurus");

        // Scale reference human-sized armor stand next to Apex Tyrannosaurus
        ArmorStand refStand = new ArmorStand(EntityType.ARMOR_STAND, level);
        refStand.snapTo(29.0D, floorY + 1, 4.0D, 0.0F, 0.0F);
        refStand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PETRIFIED_HELMET.get()));
        refStand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.PETRIFIED_CHESTPLATE.get()));
        refStand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.PETRIFIED_LEGGINGS.get()));
        refStand.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.PETRIFIED_BOOTS.get()));
        level.addFreshEntity(refStand);

        showcaseQuetzal = spawnShowcaseDino(level, ModEntities.QUETZALCOATLUS.get(), player, 42.5D, floorY + 1, 5.5D,
                30.0F, GrowthStage.APEX_ANCIENT.getMinTicks(), true, true, "Apex Quetzalcoatlus");
        showcaseQuetzal.getInventory().setItem(2, new ItemStack(ModItems.AMBER_SHARD.get(), 8));
        showcaseQuetzal.getInventory().setItem(3, new ItemStack(ModItems.ANCIENT_HEART.get(), 2));
        showcaseQuetzal.getInventory().setItem(4, new ItemStack(Items.COOKED_BEEF, 16));

        spawnShowcaseDino(level, ModEntities.VELOCIRAPTOR.get(), player, 23.0D, floorY + 1, 11.0D,
                -35.0F, GrowthStage.APEX_ANCIENT.getMinTicks(), true, false, "Apex Velociraptor");

        // Baby Velociraptor Hatchling for scale comparison
        spawnShowcaseDino(level, ModEntities.VELOCIRAPTOR.get(), player, 20.5D, floorY + 1, 12.2D,
                -25.0F, 0, false, false, "Baby Raptor");

        // Apex Plesiosaur floating at water surface
        spawnShowcaseDino(level, ModEntities.PLESIOSAUR.get(), player, 32.5D, floorY + 0.65D, 10.5D,
                25.0F, GrowthStage.APEX_ANCIENT.getMinTicks(), true, false, "Apex Plesiosaur");

        // ===========================
        // ZONE 3: 6-STAGE EVOLUTION LINEUP (Ignis Wyvern Hatchling -> Apex Ancient)
        // ===========================
        GrowthStage[] stages = GrowthStage.values();
        double[] lineX = {-13.0D, -8.5D, -3.5D, 2.5D, 9.5D, 18.0D};
        for (int i = 0; i < stages.length; i++) {
            spawnShowcaseDino(level, ModEntities.IGNIS_WYVERN.get(), player, lineX[i], floorY + 1, 25.5D,
                    -20.0F, stages[i].getMinTicks(), i >= 3, i >= 4, stages[i].getDisplayName());
        }
    }

    private static void placeItemFrame(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemFrame frame = new ItemFrame(level, pos, Direction.SOUTH);
        frame.setItem(stack, false);
        frame.setInvulnerable(true);
        level.addFreshEntity(frame);
    }

    private static BaseDinoEntity spawnShowcaseDino(ServerLevel level, EntityType<? extends BaseDinoEntity> type,
                                                    ServerPlayer owner, double x, double y, double z, float yaw,
                                                    int ageTicks, boolean saddled, boolean armored, String name) {
        BaseDinoEntity dino = type.create(level, EntitySpawnReason.COMMAND);
        dino.snapTo(x, y, z, yaw, 0.0F);
        dino.setYBodyRot(yaw);
        dino.setYHeadRot(yaw);
        dino.initializeHatchling(owner.getUUID());
        dino.setAgeTicks(ageTicks);
        if (ageTicks >= GrowthStage.ELDER.getMinTicks()) {
            dino.setElderEligible(true);
        }
        dino.setHunger(78.0F);
        dino.setAiMode(DinoAiMode.STAY);
        dino.setCustomName(Component.literal(name));
        if (saddled) {
            dino.getInventory().setItem(BaseDinoEntity.SLOT_SADDLE, new ItemStack(ModItems.PREHISTORIC_SADDLE.get()));
        }
        if (armored) {
            dino.getInventory().setItem(BaseDinoEntity.SLOT_ARMOR, new ItemStack(ModItems.PREHISTORIC_ARMOR.get()));
        }
        dino.refreshGrowthAndModifiers();
        dino.setHealth(dino.getMaxHealth());
        dino.setNoAi(true);
        level.addFreshEntity(dino);
        return dino;
    }
}
