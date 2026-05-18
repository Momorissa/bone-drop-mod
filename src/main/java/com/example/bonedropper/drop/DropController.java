package com.example.bonedropper.drop;

import com.example.bonedropper.config.BoneDropperConfig;
import com.example.bonedropper.config.BoneDropperConfigManager;
import com.example.bonedropper.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DropController {
    private static final DropController INSTANCE = new DropController();

    private final Deque<Integer> pendingSlots = new ArrayDeque<>();
    private final Set<Integer> attemptedSlots = new HashSet<>();
    private ScreenHandler activeHandler;
    private int activeSyncId = -1;
    private long nextDropAtMs;

    private DropController() {
    }

    public static DropController getInstance() {
        return INSTANCE;
    }

    public static void register() {
        // Fabric tick event keeps all inventory actions on the client thread.
        ClientTickEvents.END_CLIENT_TICK.register(client -> INSTANCE.tick(client));
    }

    public void requestDrop(HandledScreen<?> screen) {
        if (screen == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        ScreenHandler handler = screen.getScreenHandler();
        if (handler == null) {
            return;
        }

        pendingSlots.clear();
        attemptedSlots.clear();
        activeHandler = handler;
        activeSyncId = handler.syncId;
        nextDropAtMs = 0L;

        enqueueBoneSlots(screen, handler, client.player);
    }

    private void tick(MinecraftClient client) {
        if (pendingSlots.isEmpty()) {
            return;
        }
        if (client.player == null || client.interactionManager == null) {
            clear();
            return;
        }
        if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
            clear();
            return;
        }
        ScreenHandler handler = screen.getScreenHandler();
        if (handler == null || handler != activeHandler || handler.syncId != activeSyncId) {
            clear();
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextDropAtMs) {
            return;
        }

        Integer slotIndex = pendingSlots.poll();
        if (slotIndex == null) {
            return;
        }

        attemptedSlots.add(slotIndex);

        Slot slot = handler.slots.get(slotIndex);
        BoneDropperConfig config = BoneDropperConfigManager.getConfig();
        if (slot.hasStack()
            && slot.getStack().getItem() == Items.BONE
            && slot.isEnabled()
            && slot.canTakeItems(client.player)
            && slot.inventory != client.player.getInventory()
            && (!config.dropFullStacksOnly
                || slot.getStack().getCount() == slot.getStack().getMaxCount())) {
            client.interactionManager.clickSlot(
                activeSyncId,
                slotIndex,
                1,
                SlotActionType.THROW,
                client.player
            );
        }

        int delay = Math.max(0, config.dropDelayMs);
        if (pendingSlots.isEmpty()) {
            boolean added = enqueueBoneSlots(screen, handler, client.player);
            if (!added) {
                clear();
                return;
            }
        }

        nextDropAtMs = now + delay;
    }

    private void clear() {
        pendingSlots.clear();
        attemptedSlots.clear();
        activeHandler = null;
        activeSyncId = -1;
        nextDropAtMs = 0L;
    }

    private boolean enqueueBoneSlots(HandledScreen<?> screen, ScreenHandler handler, PlayerEntity player) {
        if (!(screen instanceof HandledScreen<?>)) {
            return false;
        }
        HandledScreenAccessor accessor = (HandledScreenAccessor) screen;
        List<Slot> slots = handler.slots;
        boolean added = false;

        BoneDropperConfig config = BoneDropperConfigManager.getConfig();

        for (int i = 0; i < slots.size(); i++) {
            if (attemptedSlots.contains(i)) {
                continue;
            }
            Slot slot = slots.get(i);
            if (!slot.hasStack() || !slot.isEnabled() || !slot.canTakeItems(player)) {
                continue;
            }
            if (slot.inventory == player.getInventory()) {
                continue;
            }
            if (!isSlotVisible(accessor, slot)) {
                continue;
            }
            ItemStack stack = slot.getStack();
            if (config.dropFullStacksOnly && stack.getCount() < stack.getMaxCount()) {
                continue;
            }
            if (stack.getItem() == Items.BONE) {
                pendingSlots.add(i);
                added = true;
            }
        }

        return added;
    }

    private boolean isSlotVisible(HandledScreenAccessor accessor, Slot slot) {
        int x = slot.x;
        int y = slot.y;
        return x >= 0
            && y >= 0
            && x < accessor.bonedropper$getBackgroundWidth()
            && y < accessor.bonedropper$getBackgroundHeight();
    }
}
