package ru.xuipenic.minevisuals;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Hold-to-click helper for the left and right mouse buttons. */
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
        long window = client.getWindow().getHandle();

        if (VisualSettings.isEnabled("auto_clicker_left", false)
                && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) {
            if (now >= nextLeftClick) {
                client.doAttack();
                nextLeftClick = now + CLICK_INTERVAL_NS;
            }
        } else {
            nextLeftClick = 0L;
        }

        if (VisualSettings.isEnabled("auto_clicker_right", false)
                && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS) {
            if (now >= nextRightClick) {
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
