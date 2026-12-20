package ru.xuipenic.minevisuals;

import net.minecraft.client.MinecraftClient;

/**
 * Automatic clicker: enabled buttons repeat without holding the physical mouse button.
 * Clicking is paused while a GUI is open or the game window is unfocused.
 */
public final class AutoClicker {
    private static final int CLICKS_PER_SECOND = 8;
    private static final long CLICK_INTERVAL_NS = 1_000_000_000L / CLICKS_PER_SECOND;
    private static long nextLeftClick;
    private static long nextRightClick;

    private AutoClicker() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null
                || client.currentScreen != null || !client.isWindowFocused()) {
            resetTimers();
            return;
        }

        long now = System.nanoTime();

        if (VisualSettings.isEnabled("auto_clicker_left", false)) {
            if (nextLeftClick == 0L || now >= nextLeftClick) {
                client.doAttack();
                nextLeftClick = now + CLICK_INTERVAL_NS;
            }
        } else {
            nextLeftClick = 0L;
        }

        if (VisualSettings.isEnabled("auto_clicker_right", false)) {
            if (nextRightClick == 0L || now >= nextRightClick) {
                client.doItemUse();
                nextRightClick = now + CLICK_INTERVAL_NS;
            }
        } else {
            nextRightClick = 0L;
        }
    }

    private static void resetTimers() {
        nextLeftClick = 0L;
        nextRightClick = 0L;
    }
}
