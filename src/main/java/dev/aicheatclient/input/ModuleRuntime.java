package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class ModuleRuntime {
    private static String ambienceMode = "clear";
    private static Integer originalFov;
    private static Double originalGamma;
    private static boolean zoomWasActive;
    private static boolean fullbrightWasActive;

    private ModuleRuntime() { }

    public static boolean setAmbienceMode(String mode) {
        if (!"clear".equals(mode) && !"rain".equals(mode)
                && !"storm".equals(mode) && !"snow".equals(mode)) return false;
        ambienceMode = mode;
        // Иначе команда /aichud ambience перетиралась настройкой на следующем тике.
        Module ambience = ModuleManager.get("ambience");
        if (ambience != null && ambience.getSetting("mode") != null) {
            ambience.getSetting("mode").load(mode);
            ModuleSettingsConfig.save();
        }
        return true;
    }

    public static String getAmbienceMode() { return ambienceMode; }

    public static void tick(MinecraftClient client) {
        ClickStats.tick(client);
        applyZoom(client);
        applyFullbright(client);
        if (client.world == null) {
            return;
        }
        runAutoSprint(client.player);
    }

    private static void applyZoom(MinecraftClient client) {
        Module zoom = ModuleManager.get("zoom");
        boolean active = zoom != null && zoom.isImplemented() && zoom.isEnabled()
                && client.player != null;
        if (active) {
            if (!zoomWasActive) {
                originalFov = client.options.getFov().getValue();
                zoomWasActive = true;
            }
            int desired = (int) Math.round(zoom.getNumber("fov", 30));
            client.options.getFov().setValue(Math.max(20, Math.min(70, desired)));
        } else if (zoomWasActive) {
            if (originalFov != null) client.options.getFov().setValue(originalFov);
            originalFov = null;
            zoomWasActive = false;
        }
    }

    private static void applyFullbright(MinecraftClient client) {
        Module fullbright = ModuleManager.get("fullbright");
        boolean active = fullbright != null && fullbright.isImplemented() && fullbright.isEnabled()
                && client.world != null;
        if (active) {
            if (!fullbrightWasActive) {
                originalGamma = client.options.getGamma().getValue();
                fullbrightWasActive = true;
            }
            double desired = fullbright.getNumber("gamma", 16.0D);
            client.options.getGamma().setValue(Math.max(1.0D, Math.min(16.0D, desired)));
        } else if (fullbrightWasActive) {
            if (originalGamma != null) client.options.getGamma().setValue(originalGamma);
            originalGamma = null;
            fullbrightWasActive = false;
        }
    }

    private static boolean enabled(String id) {
        Module module = ModuleManager.get(id);
        return module != null && module.isImplemented() && module.isEnabled();
    }

    private static void runAutoSprint(ClientPlayerEntity player) {
        if (player == null || !enabled("autosprint")) return;
        Module sprint = ModuleManager.get("autosprint");
        boolean moving = player.input.movementForward > 0.0F
                || ("Omni".equalsIgnoreCase(sprint.getMode("direction", "Forward"))
                && Math.abs(player.input.movementSideways) > 0.01F);
        boolean canSprint = moving && !player.isSneaking()
                && !player.isUsingItem() && player.getHungerManager().getFoodLevel() > 6;
        player.setSprinting(canSprint);
    }


}
