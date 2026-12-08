package dev.lukeiscooldev.lowend.gui;

import dev.lukeiscooldev.lowend.LowEndConfig;
import dev.lukeiscooldev.lowend.LowEndOptimizer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Self-contained options screen (no Mod Menu needed). Open with the keybind (default: O). */
public class LowEndOptionsScreen extends Screen {
    private final Screen parent;

    public LowEndOptionsScreen(Screen parent) {
        super(Text.literal("LowEnd Optimizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int colW = 150, gap = 10, step = 24;
        int left = width / 2 - colW - gap / 2;
        int right = width / 2 + gap / 2;
        int y = 36;

        addDrawableChild(toggle(left, y, colW, "Preset on launch", LowEndConfig.applyPreset, v -> LowEndConfig.applyPreset = v));
        addDrawableChild(toggle(right, y, colW, "Memory guard", LowEndConfig.memoryGuard, v -> LowEndConfig.memoryGuard = v));
        y += step;

        addDrawableChild(toggle(left, y, colW, "Particle culling", LowEndConfig.particleCulling, v -> LowEndConfig.particleCulling = v));
        addDrawableChild(toggle(right, y, colW, "Entity culling", LowEndConfig.entityCulling, v -> LowEndConfig.entityCulling = v));
        y += step;

        addDrawableChild(new IntSlider(left, y, colW, "Render dist", 2, 12, LowEndConfig.viewDistance, v -> LowEndConfig.viewDistance = v));
        addDrawableChild(new IntSlider(right, y, colW, "Sim dist", 5, 12, LowEndConfig.simulationDistance, v -> LowEndConfig.simulationDistance = v));
        y += step;

        addDrawableChild(new IntSlider(left, y, colW, "Particle range", 8, 64, (int) LowEndConfig.particleMaxDistance, v -> LowEndConfig.particleMaxDistance = v));
        addDrawableChild(new IntSlider(right, y, colW, "Entity range", 16, 128, (int) LowEndConfig.entityMaxDistance, v -> LowEndConfig.entityMaxDistance = v));
        y += step;

        addDrawableChild(new IntSlider(left, y, colW, "GC at heap %", 60, 95, LowEndConfig.memoryThresholdPercent, v -> LowEndConfig.memoryThresholdPercent = v));
        addDrawableChild(new IntSlider(right, y, colW, "Max FPS", 30, 120, LowEndConfig.maxFps, v -> LowEndConfig.maxFps = v));

        int by = height - 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply preset now"), b -> {
            LowEndConfig.save();
            LowEndOptimizer.applyPreset(client, true);
        }).dimensions(left, by, colW, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
            .dimensions(right, by, colW, 20).build());
    }

    private static CyclingButtonWidget<Boolean> toggle(int x, int y, int w, String label, boolean initial, Consumer<Boolean> setter) {
        return CyclingButtonWidget.onOffBuilder(initial)
            .build(x, y, w, 20, Text.literal(label), (button, value) -> setter.accept(value));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
    }

    @Override
    public void close() {
        LowEndConfig.save();
        client.setScreen(parent);
    }

    private static final class IntSlider extends SliderWidget {
        private final String label;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int w, String label, int min, int max, int current, IntConsumer onChange) {
            super(x, y, w, 20, Text.empty(), (Math.max(min, Math.min(max, current)) - min) / (double) (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int current() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + current()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(current());
        }
    }
}
