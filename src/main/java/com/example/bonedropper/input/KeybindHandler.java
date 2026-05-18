package com.example.bonedropper.input;

import com.example.bonedropper.config.BoneDropperConfig;
import com.example.bonedropper.config.BoneDropperConfigManager;
import com.example.bonedropper.drop.DropController;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeybindHandler {
    private static final String KEY_CATEGORY = "category.bonedropper";
    private static final String KEY_DROP_BONES = "key.bonedropper.drop_bones";

    private static KeyBinding dropKey;

    private KeybindHandler() {
    }

    public static void register() {
        dropKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            KEY_DROP_BONES,
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            KEY_CATEGORY
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof HandledScreen<?> handled)) {
                return;
            }

            ScreenKeyboardEvents.afterKeyPress(screen).register((activeScreen, key, scancode, modifiers) -> {
                BoneDropperConfig config = BoneDropperConfigManager.getConfig();
                if (!config.enableKeybind) {
                    return;
                }
                if (dropKey.matchesKey(key, scancode)) {
                    DropController.getInstance().requestDrop(handled);
                }
            });
        });
    }
}
