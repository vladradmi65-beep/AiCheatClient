package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class ModuleRuntime {
    private static String ambienceMode = "clear";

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
            return;
        }
        runAutoSprint(client.player);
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
