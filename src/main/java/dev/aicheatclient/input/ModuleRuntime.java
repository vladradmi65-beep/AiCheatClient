package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.world.World;

public final class ModuleRuntime {
    private static String ambienceMode = "clear";
    private static World overriddenWorld;
    private static float previousRain;
    private static float previousThunder;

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
        if (client.world == null) {
            restoreWeather();
            return;
        }
        runAutoSprint(client.player);
        runAmbience(client.world);
    }

    /** Returns a client-only time-of-day override, or -1 to use the world's time. */
    public static long getVisualTimeOverride() {
        if (!enabled("ambience")) return -1L;
        Module ambience = ModuleManager.get("ambience");
        if (ambience == null) return -1L;
        return switch (ambience.getMode("time", "server")) {
            case "day" -> 6000L;
            case "sunset" -> 12800L;
            case "night" -> 15000L;
            case "midnight" -> 18000L;
            default -> -1L;
        };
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

    private static void runAmbience(World world) {
        if (!enabled("ambience")) {
            restoreWeather();
            return;
        }
        if (overriddenWorld != world) {
            restoreWeather();
            overriddenWorld = world;
            previousRain = world.getRainGradient(1.0F);
            previousThunder = world.getThunderGradient(1.0F);
        }
        Module ambience = ModuleManager.get("ambience");
        if (ambience != null) ambienceMode = ambience.getMode("mode", ambienceMode);
        float rain = ("rain".equals(ambienceMode) || "storm".equals(ambienceMode)) ? 1.0F : 0.0F;
        float thunder = "storm".equals(ambienceMode) ? 1.0F : 0.0F;
        world.setRainGradient(rain);
        world.setThunderGradient(thunder);
    }

    private static void restoreWeather() {
        if (overriddenWorld != null) {
            overriddenWorld.setRainGradient(previousRain);
            overriddenWorld.setThunderGradient(previousThunder);
            overriddenWorld = null;
        }
    }
}
