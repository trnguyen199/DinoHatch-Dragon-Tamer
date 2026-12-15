package com.dinohatch.mod;

import com.dinohatch.mod.platform.Services;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class DinoHatchConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final IntValue INCUBATION_TICKS = new IntValue(21600, 100, 720000);
    public static final DoubleValue AMBER_SPEED_MULTIPLIER = new DoubleValue(1.43D, 1.0D, 10.0D);
    public static final IntValue HATCHING_GROUND_TICKS = new IntValue(140, 20, 2400);
    public static final DoubleValue HUNGER_DRAIN_PER_SECOND = new DoubleValue(0.04D, 0.0D, 5.0D);

    public static void load() {
        Path configDir = Services.PLATFORM.getConfigDir();
        if (configDir == null) {
            return;
        }
        Path file = configDir.resolve("dinohatch.json");
        Data data = new Data();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                Data loaded = GSON.fromJson(reader, Data.class);
                if (loaded != null) {
                    data = loaded;
                }
            } catch (Exception e) {
                DinoHatchMod.LOGGER.warn("Failed to read dinohatch.json, using defaults", e);
            }
        }
        INCUBATION_TICKS.set(data.incubationTicks);
        AMBER_SPEED_MULTIPLIER.set(data.amberSpeedMultiplier);
        HATCHING_GROUND_TICKS.set(data.hatchingGroundTicks);
        HUNGER_DRAIN_PER_SECOND.set(data.hungerDrainPerSecond);

        data.incubationTicks = INCUBATION_TICKS.get();
        data.amberSpeedMultiplier = AMBER_SPEED_MULTIPLIER.get();
        data.hatchingGroundTicks = HATCHING_GROUND_TICKS.get();
        data.hungerDrainPerSecond = HUNGER_DRAIN_PER_SECOND.get();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            DinoHatchMod.LOGGER.warn("Failed to write dinohatch.json", e);
        }
    }

    private static class Data {
        int incubationTicks = 21600;
        double amberSpeedMultiplier = 1.43D;
        int hatchingGroundTicks = 140;
        double hungerDrainPerSecond = 0.04D;
    }

    public static class IntValue {
        private int value;
        private final int min;
        private final int max;

        IntValue(int def, int min, int max) {
            this.value = def;
            this.min = min;
            this.max = max;
        }

        public int get() {
            return value;
        }

        public void set(int val) {
            this.value = Math.max(min, Math.min(max, val));
        }
    }

    public static class DoubleValue {
        private double value;
        private final double min;
        private final double max;

        DoubleValue(double def, double min, double max) {
            this.value = def;
            this.min = min;
            this.max = max;
        }

        public double get() {
            return value;
        }

        public void set(double val) {
            this.value = Math.max(min, Math.min(max, val));
        }
    }
}
