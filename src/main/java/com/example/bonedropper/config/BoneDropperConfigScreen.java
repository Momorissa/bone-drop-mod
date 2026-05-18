package com.example.bonedropper.config;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class BoneDropperConfigScreen extends Screen {
    private static final int SLIDER_MIN_MS = 0;
    private static final int SLIDER_MAX_MS = 2000;

    private final Screen parent;

    private int pendingDropDelayMs;
    private boolean pendingDropFullStacksOnly;
    private boolean pendingEnableKeybind;

    public BoneDropperConfigScreen(Screen parent) {
        super(Text.literal("BoneDropper Config"));
        this.parent = parent;

        BoneDropperConfig config = BoneDropperConfigManager.getConfig();
        this.pendingDropDelayMs = config.dropDelayMs;
        this.pendingDropFullStacksOnly = config.dropFullStacksOnly;
        this.pendingEnableKeybind = config.enableKeybind;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 4;

        DelaySlider slider = new DelaySlider(centerX - 100, y, 200, 20, pendingDropDelayMs);
        addDrawableChild(slider);
        y += 24;

        CyclingButtonWidget<Boolean> fullStacksToggle = CyclingButtonWidget.onOffBuilder(pendingDropFullStacksOnly)
            .build(centerX - 100, y, 200, 20, Text.literal("Drop full stacks only"),
                (button, value) -> pendingDropFullStacksOnly = value);
        addDrawableChild(fullStacksToggle);
        y += 24;

        CyclingButtonWidget<Boolean> keybindToggle = CyclingButtonWidget.onOffBuilder(pendingEnableKeybind)
            .build(centerX - 100, y, 200, 20, Text.literal("Enable keybind"),
                (button, value) -> pendingEnableKeybind = value);
        addDrawableChild(keybindToggle);
        y += 28;

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
            .dimensions(centerX - 100, y, 200, 20)
            .build());
    }

    @Override
    public void close() {
        applyConfig();
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private void applyConfig() {
        BoneDropperConfig config = BoneDropperConfigManager.getConfig();
        config.dropDelayMs = pendingDropDelayMs;
        config.dropFullStacksOnly = pendingDropFullStacksOnly;
        config.enableKeybind = pendingEnableKeybind;
        BoneDropperConfigManager.save();
    }

    private static double toProgressValue(int value) {
        if (SLIDER_MAX_MS <= SLIDER_MIN_MS) {
            return 0.0;
        }
        int clamped = Math.max(SLIDER_MIN_MS, Math.min(SLIDER_MAX_MS, value));
        return (double) (clamped - SLIDER_MIN_MS) / (double) (SLIDER_MAX_MS - SLIDER_MIN_MS);
    }

    private class DelaySlider extends SliderWidget {
        DelaySlider(int x, int y, int width, int height, int initialValue) {
            super(x, y, width, height, Text.literal(""), toProgressValue(initialValue));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Drop delay: " + pendingDropDelayMs + " ms"));
        }

        @Override
        protected void applyValue() {
            pendingDropDelayMs = fromProgress(value);
            updateMessage();
        }

        private int fromProgress(double progress) {
            double clamped = Math.max(0.0, Math.min(1.0, progress));
            int value = (int) Math.round(SLIDER_MIN_MS + clamped * (SLIDER_MAX_MS - SLIDER_MIN_MS));
            return Math.max(SLIDER_MIN_MS, Math.min(SLIDER_MAX_MS, value));
        }
    }
}
