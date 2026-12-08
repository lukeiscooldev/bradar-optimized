package dev.lukeiscooldev.lowend;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tiny properties-file config. Lives in .minecraft/config/lowend-optimizer.properties */
public final class LowEndConfig {
    public static volatile boolean applyPreset = true;
    public static volatile boolean particleCulling = true;
    public static volatile boolean entityCulling = true;
    public static volatile int viewDistance = 6;
    public static volatile int simulationDistance = 5; // vanilla minimum is 5
    public static volatile double entityDistanceScaling = 0.5;
    public static volatile int maxFps = 60;
    public static volatile double particleMaxDistance = 24.0;
    public static volatile double entityMaxDistance = 48.0;
    public static volatile boolean memoryGuard = true;
    public static volatile int memoryThresholdPercent = 85;

    private LowEndConfig() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("lowend-optimizer.properties");
    }

    public static void load() {
        Properties p = new Properties();
        Path path = path();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                p.load(in);
            } catch (IOException e) {
                LowEndOptimizer.LOGGER.warn("Could not read config, using defaults", e);
            }
        }
        applyPreset = b(p, "applyPreset", true);
        particleCulling = b(p, "particleCulling", true);
        entityCulling = b(p, "entityCulling", true);
        viewDistance = i(p, "viewDistance", 6);
        simulationDistance = i(p, "simulationDistance", 5);
        entityDistanceScaling = d(p, "entityDistanceScaling", 0.5);
        maxFps = i(p, "maxFps", 60);
        particleMaxDistance = d(p, "particleMaxDistance", 24.0);
        entityMaxDistance = d(p, "entityMaxDistance", 48.0);
        memoryGuard = b(p, "memoryGuard", true);
        memoryThresholdPercent = i(p, "memoryThresholdPercent", 85);
        save();
    }

    public static void save() {
        Properties out = new Properties();
        out.setProperty("applyPreset", String.valueOf(applyPreset));
        out.setProperty("particleCulling", String.valueOf(particleCulling));
        out.setProperty("entityCulling", String.valueOf(entityCulling));
        out.setProperty("viewDistance", String.valueOf(viewDistance));
        out.setProperty("simulationDistance", String.valueOf(simulationDistance));
        out.setProperty("entityDistanceScaling", String.valueOf(entityDistanceScaling));
        out.setProperty("maxFps", String.valueOf(maxFps));
        out.setProperty("particleMaxDistance", String.valueOf(particleMaxDistance));
        out.setProperty("entityMaxDistance", String.valueOf(entityMaxDistance));
        out.setProperty("memoryGuard", String.valueOf(memoryGuard));
        out.setProperty("memoryThresholdPercent", String.valueOf(memoryThresholdPercent));
        try (OutputStream os = Files.newOutputStream(path())) {
            out.store(os, "LowEnd Optimizer - set applyPreset=false to stop overriding your video settings on launch");
        } catch (IOException e) {
            LowEndOptimizer.LOGGER.warn("Could not write config", e);
        }
    }

    private static boolean b(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(def)).trim());
    }

    private static int i(Properties p, String key, int def) {
        try { return Integer.parseInt(p.getProperty(key, String.valueOf(def)).trim()); }
        catch (NumberFormatException e) { return def; }
    }

    private static double d(Properties p, String key, double def) {
        try { return Double.parseDouble(p.getProperty(key, String.valueOf(def)).trim()); }
        catch (NumberFormatException e) { return def; }
    }
}
