package dev.aicheatclient.input;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public final class ClickStats {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static boolean previousLeft;

    private ClickStats() { }

    public static void tick(MinecraftClient client) {
        if (client.getWindow() == null || client.currentScreen != null) {
            previousLeft = false;
            return;
        }

        boolean pressed = GLFW.glfwGetMouseButton(
                client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (pressed && !previousLeft) LEFT_CLICKS.addLast(now);
        previousLeft = pressed;
        prune(now);
    }

    private static void prune(long now) {
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) {
            LEFT_CLICKS.removeFirst();
        }
    }

    public static int getCps() {
        long now = System.currentTimeMillis();
        prune(now);
        return LEFT_CLICKS.size();
    }
}
