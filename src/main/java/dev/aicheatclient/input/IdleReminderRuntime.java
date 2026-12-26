package dev.aicheatclient.input;

import net.minecraft.client.MinecraftClient;

public final class IdleReminderRuntime {
    private static long lastActivity = System.currentTimeMillis();
    private static double lastX;
    private static double lastY;
    private static double lastZ;
    private static float lastYaw;
    private static float lastPitch;
    private static boolean initialized;

    private IdleReminderRuntime() { }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;

        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();

        if (!initialized || Math.abs(x - lastX) > 0.015
                || Math.abs(y - lastY) > 0.015 || Math.abs(z - lastZ) > 0.015
                || Math.abs(yaw - lastYaw) > 0.5F
                || Math.abs(pitch - lastPitch) > 0.5F) {
            lastActivity = System.currentTimeMillis();
            initialized = true;
        }

        lastX = x;
        lastY = y;
        lastZ = z;
        lastYaw = yaw;
        lastPitch = pitch;
    }

    public static long getIdleSeconds() {
        if (!initialized) return 0L;
        return Math.max(0L, (System.currentTimeMillis() - lastActivity) / 1000L);
    }
}
