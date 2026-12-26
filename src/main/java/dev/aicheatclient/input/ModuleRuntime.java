package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class ModuleRuntime {
    private static String ambienceMode = "clear";
    private static World overriddenWorld;
    private static float previousRain;
    private static float previousThunder;
    private static int originalMiningSlot = -1;
    private static int autoMiningSlot = -1;

    private ModuleRuntime() { }

    public static boolean setAmbienceMode(String mode) {
        if (!"clear".equals(mode) && !"rain".equals(mode)
                && !"storm".equals(mode) && !"snow".equals(mode)) return false;
        ambienceMode = mode;
        return true;
    }

    public static String getAmbienceMode() { return ambienceMode; }

    public static void tick(MinecraftClient client) {
        CombatRuntime.tick(client);
        IdleReminderRuntime.tick(client);
        if (client.world == null) {
            restoreWeather();
            restoreMiningSlot(client);
            return;
        }
        runAutoSprint(client.player);
        runAmbience(client.world);
        runAutoMine(client);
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

    private static void runAutoMine(MinecraftClient client) {
        if (!enabled("automine") || client.player == null || client.currentScreen != null
                || !client.options.attackKey.isPressed()
                || !(client.crosshairTarget instanceof BlockHitResult hit)) {
            restoreMiningSlot(client);
            return;
        }

        BlockState state = client.world.getBlockState(hit.getBlockPos());
        int selected = client.player.getInventory().selectedSlot;
        if (originalMiningSlot < 0) originalMiningSlot = selected;

        float bestSpeed = 1.0F;
        int bestSlot = selected;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = client.player.getInventory().main.get(slot);
            float speed = stack.isEmpty() ? 1.0F
                    : stack.getItem().getMiningSpeedMultiplier(stack, state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (bestSlot != selected) {
            autoMiningSlot = bestSlot;
            client.player.getInventory().selectedSlot = bestSlot;
        }
    }

    private static void restoreMiningSlot(MinecraftClient client) {
        Module module = ModuleManager.get("automine");
        boolean restore = module == null || module.getBoolean("restore", true);
        if (restore && client.player != null && originalMiningSlot >= 0
                && autoMiningSlot >= 0
                && client.player.getInventory().selectedSlot == autoMiningSlot) {
            client.player.getInventory().selectedSlot = originalMiningSlot;
        }
        originalMiningSlot = -1;
        autoMiningSlot = -1;
    }

    private static void restoreWeather() {
        if (overriddenWorld != null) {
            overriddenWorld.setRainGradient(previousRain);
            overriddenWorld.setThunderGradient(previousThunder);
            overriddenWorld = null;
        }
    }
}
