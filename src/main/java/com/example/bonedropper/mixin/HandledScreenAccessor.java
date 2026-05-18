package com.example.bonedropper.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x")
    int bonedropper$getX();

    @Accessor("y")
    int bonedropper$getY();

    @Accessor("backgroundWidth")
    int bonedropper$getBackgroundWidth();

    @Accessor("backgroundHeight")
    int bonedropper$getBackgroundHeight();

    @Accessor("playerInventoryTitleY")
    int bonedropper$getPlayerInventoryTitleY();
}
