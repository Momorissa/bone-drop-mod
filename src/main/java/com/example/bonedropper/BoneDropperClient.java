package com.example.bonedropper;

import com.example.bonedropper.config.BoneDropperConfigManager;
import com.example.bonedropper.drop.DropController;
import com.example.bonedropper.input.KeybindHandler;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoneDropperClient implements ClientModInitializer {
    public static final String MOD_ID = "bonedropper";
    public static final Logger LOGGER = LoggerFactory.getLogger("BoneDropper");

    @Override
    public void onInitializeClient() {
        // Fabric client initializer runs once when the client starts.
        BoneDropperConfigManager.load();

        KeybindHandler.register();
        DropController.register();
    }
}
