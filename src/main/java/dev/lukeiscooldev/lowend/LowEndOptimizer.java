package dev.lukeiscooldev.lowend;

import dev.lukeiscooldev.lowend.gui.LowEndOptionsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LowEndOptimizer implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("LowEndOptimizer");

    private static KeyBinding openOptionsKey;
    private int tickCounter = 0;
    private long lastGc = 0L;

    @Override
    public void onInitializeClient() {
        LowEndConfig.load();

        openOptionsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.lowendoptimizer.options",
            InputUtil.Type.KEYSYM,
           GLFW.GLFW_KEY_O,
            "category.lowendoptimizer"
        ));

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> applyPreset(client, false));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openOptionsKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new LowEndOptionsScreen(null));
                }
            }
            memoryGuard(client);
        });
        LOGGER.info("LowEnd Optimizer loaded");
    }

    /** Low-spec video preset: fewer chunks, no fancy stuff. force=true ignores the applyPreset toggle. */
    public static void applyPreset(MinecraftClient client, boolean force) {
        if (!force && !LowEndConfig.applyPreset) return;
        try {
            GameOptions o = client.options;
            o.getViewDistance().setValue(LowEndConfig.viewDistance);
            o.getSimulationDistance().setValue(Math.max(5, LowEndConfig.simulationDistance));
            o.getEntityDistanceScaling().setValue(LowEndConfig.entityDistanceScaling);
            o.getMaxFps().setValue(LowEndConfig.maxFps);
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityShadows().setValue(false);
            o.getAo().setValue(false);
            o.getBiomeBlendRadius().setValue(0);
            o.getMipmapLevels().setValue(0);
            o.write();
            LOGGER.info("Low-end preset applied");
        } catch (Exception e) {
            LOGGER.warn("Failed to apply preset", e);
        }
    }

    /** Every ~10s: if heap is nearly full, ask for a GC (max once per 2 min). */
    private void memoryGuard(MinecraftClient client) {
        if (!LowEndConfig.memoryGuard || ++tickCounter < 200) return;
        tickCounter = 0;
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        if (used * 100L > rt.maxMemory() * LowEndConfig.memoryThresholdPercent) {
            long now = System.currentTimeMillis();
            if (now - lastGc > 120_000L) {
                lastGc = now;
                LOGGER.info("Heap above {}%, requesting GC", LowEndConfig.memoryThresholdPercent);
                System.gc();
            }
        }
    }
}
