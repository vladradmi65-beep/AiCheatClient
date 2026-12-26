package dev.aicheatclient.hud;

import dev.aicheatclient.input.ClickStats;
import dev.aicheatclient.input.CombatRuntime;
import dev.aicheatclient.input.IdleReminderRuntime;
import dev.aicheatclient.input.HitInfoRuntime;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private static final int PANEL = 0xD9151B2B;
    private static final int ACCENT = 0xFF69B7FF;
    private static final int TEXT = 0xFFF4F7FF;
    private static long fpsWindowStart = System.nanoTime();
    private static int framesInWindow;
    private static int currentFps;

    private HudRenderer() { }

    public static void register() {
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private static int updateFpsCounter() {
        framesInWindow++;
        long now = System.nanoTime();
        long elapsed = now - fpsWindowStart;
        if (elapsed >= 1_000_000_000L) {
            currentFps = Math.round(framesInWindow * 1_000_000_000.0f / elapsed);
            framesInWindow = 0;
            fpsWindowStart = now;
        }
        return currentFps;
    }

    private static void render(MatrixStack matrices, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int fpsValue = updateFpsCounter();
        if (client.player == null) return;

        if (enabled("watermark")) {
            int ping = -1;
            if (client.getNetworkHandler() != null) {
                var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            drawCard(matrices, "watermark",
                    "AiCheatClient  |  1.19.2  |  " + fpsValue + " FPS  |  "
                            + (ping < 0 ? "--" : ping + " ms"), client);
        }
        if (enabled("coordinates")) {
            BlockPos pos = client.player.getBlockPos();
            String direction = client.player.getHorizontalFacing().asString().toUpperCase();
            drawCard(matrices, "coordinates",
                    "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ() + "  " + direction, client);
        }
        if (enabled("fps")) drawCard(matrices, "fps", "FPS  " + fpsValue, client);
        if (enabled("cps")) drawCard(matrices, "cps", "CPS  " + ClickStats.getCps(), client);
        if (enabled("keystrokes")) drawKeystrokes(matrices, client);
        if (enabled("speedometer")) drawSpeedometer(matrices, client);
        if (enabled("targethud")) drawTargetHud(matrices, client);
        if (enabled("armorhud")) drawArmorHud(matrices, client);
        if (enabled("potionhud")) drawPotionHud(matrices, client);
        if (enabled("totemcounter")) drawTotemCounter(matrices, client);
        if (enabled("cooldownhud")) drawCooldownHud(matrices, client);
        if (enabled("hitinfohud")) drawHitInfoHud(matrices, client);
        if (enabled("antiafk")) drawIdleReminder(matrices);
        if (enabled("customcrosshair")) drawCustomCrosshair(matrices, client);
        if (isAmbienceSnowEnabled()) drawSnow(matrices, client);
        if (enabled("wintertheme")) drawWinterTheme(matrices, client);
    }

    private static boolean enabled(String id) {
        Module module = ModuleManager.get(id);
        return module != null && module.isEnabled();
    }

    private static void drawSpeedometer(MatrixStack matrices, MinecraftClient client) {
        double vx = client.player.getVelocity().x;
        double vz = client.player.getVelocity().z;
        double speed = Math.sqrt(vx * vx + vz * vz) * 20.0;
        String label = String.format(java.util.Locale.ROOT, "SPEED  %.2f b/s", speed);
        drawCard(matrices, "speedometer", label, client);
    }

    private static void drawKeystrokes(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("keystrokes");
        int y = HudLayout.getY("keystrokes");
        int size = 20;
        int gap = 3;
        boolean forward = client.options.forwardKey.isPressed();
        boolean left = client.options.leftKey.isPressed();
        boolean back = client.options.backKey.isPressed();
        boolean right = client.options.rightKey.isPressed();
        boolean jump = client.options.jumpKey.isPressed();
        drawKey(matrices, x + size + gap, y, size, "W", forward);
        drawKey(matrices, x, y + size + gap, size, "A", left);
        drawKey(matrices, x + size + gap, y + size + gap, size, "S", back);
        drawKey(matrices, x + (size + gap) * 2, y + size + gap, size, "D", right);
        drawKey(matrices, x, y + (size + gap) * 2, size * 3 + gap * 2, "SPACE", jump);
    }

    private static void drawKey(MatrixStack matrices, int x, int y, int width, String label, boolean pressed) {
        int background = pressed ? 0xC94B86B4 : 0xA9162435;
        int foreground = pressed ? 0xFFFFFFFF : 0xFFB8C6D8;
        Render2D.glassPanel(matrices, x, y, width, 20, pressed ? 0xFF82CEFF : 0xFF46617D);
        Render2D.rect(matrices, x, y + 1, width, 1, pressed ? 0xFFB8E5FF : 0x556E8DAA);
        Render2D.centeredText(matrices, label, x + width / 2, y + 7, foreground);
    }

    private static void drawTargetHud(MatrixStack matrices, MinecraftClient client) {
        LivingEntity target = CombatRuntime.getHudTarget();
        if (target == null || client.player == null) return;
        int x = HudLayout.getX("targethud");
        int y = HudLayout.getY("targethud");
        int width = 180;
        Render2D.glassPanel(matrices, x, y, width, 42, ACCENT);
        Render2D.rect(matrices, x, y, 2, 42, ACCENT);
        String name = target.getDisplayName().getString();
        if (name.length() > 22) name = name.substring(0, 22);
        Render2D.text(matrices, name, x + 9, y + 6, TEXT);
        float maxHealth = Math.max(1.0F, target.getMaxHealth());
        float health = Math.max(0.0F, Math.min(maxHealth, target.getHealth()));
        Render2D.rect(matrices, x + 9, y + 22, 160, 5, 0xFF354154);
        Render2D.rect(matrices, x + 9, y + 22,
                Math.round(160.0F * health / maxHealth), 5, 0xFF6BD49A);
        double distance = Math.sqrt(client.player.getPos().squaredDistanceTo(target.getPos()));
        String status = String.format(java.util.Locale.ROOT, "%.1f HP  |  %.1fm", health, distance);
        Render2D.text(matrices, status, x + 9, y + 30, 0xFFB8C6D8);
    }

    private static void drawArmorHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("armorhud");
        int y = HudLayout.getY("armorhud");
        Render2D.glassPanel(matrices, x, y, 104, 28, ACCENT);
        Render2D.rect(matrices, x, y, 2, 28, ACCENT);
        Module armorModule = ModuleManager.get("armorhud");
        boolean durability = armorModule == null || armorModule.getBoolean("durability", true);
        for (int slot = 0; slot < client.player.getInventory().armor.size(); slot++) {
            ItemStack stack = client.player.getInventory().armor.get(slot);
            int itemX = x + 7 + slot * 24;
            if (!stack.isEmpty()) {
                client.getItemRenderer().renderInGui(stack, itemX, y + 3);
                if (durability && stack.isDamageable()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                    String value = Integer.toString(Math.round(remaining * 100.0F / stack.getMaxDamage()));
                    Render2D.text(matrices, value, itemX + 2, y + 19,
                            remaining * 100.0F / stack.getMaxDamage() < 25.0F ? 0xFFFF8B80 : 0xFFB8C6D8);
                }
            }
        }
    }

    private static void drawPotionHud(MatrixStack matrices, MinecraftClient client) {
        List<StatusEffectInstance> effects = new ArrayList<>(client.player.getStatusEffects());
        if (effects.isEmpty()) return;
        int x = HudLayout.getX("potionhud");
        int y = HudLayout.getY("potionhud");
        Module potionModule = ModuleManager.get("potionhud");
        int visible = Math.min((int) potionModule.getNumber("maxeffects", 5), effects.size());
        boolean showDuration = potionModule.getBoolean("duration", true);
        int panelWidth = showDuration ? 220 : 188;
        Render2D.glassPanel(matrices, x, y, panelWidth, 16 + visible * 13, ACCENT);
        Render2D.rect(matrices, x, y, 2, 16 + visible * 13, ACCENT);
        Render2D.text(matrices, "EFFECTS", x + 8, y + 5, ACCENT);
        for (int i = 0; i < visible; i++) {
            StatusEffectInstance effect = effects.get(i);
            String name = effect.getEffectType().getName().getString();
            int amplifier = effect.getAmplifier() + 1;
            String line = name + "  " + amplifier;
            Render2D.text(matrices, line, x + 8, y + 17 + i * 13, TEXT);
            if (showDuration) {
                Render2D.text(matrices, formatDuration(effect.getDuration()),
                        x + 150, y + 17 + i * 13, 0xFF9FB2C9);
            }
        }
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0) return "∞";
        int seconds = ticks / 20;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    private static void drawTotemCounter(MatrixStack matrices, MinecraftClient client) {
        int count = 0;
        for (ItemStack stack : client.player.getInventory().main) {
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        Module totemModule = ModuleManager.get("totemcounter");
        if (totemModule == null || totemModule.getBoolean("offhand", true)) {
            ItemStack offhand = client.player.getOffHandStack();
            if (offhand.isOf(Items.TOTEM_OF_UNDYING)) count += offhand.getCount();
        }

        int x = HudLayout.getX("totemcounter");
        int y = HudLayout.getY("totemcounter");
        Render2D.glassPanel(matrices, x, y, 84, 24, 0xFF73D6A2);
        Render2D.rect(matrices, x, y, 2, 24, 0xFF73D6A2);
        client.getItemRenderer().renderInGui(new ItemStack(Items.TOTEM_OF_UNDYING), x + 5, y + 4);
        Render2D.text(matrices, "x" + count, x + 30, y + 8, TEXT);
    }

    private static void drawCooldownHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("cooldownhud");
        int y = HudLayout.getY("cooldownhud");
        int row = 0;
        int panelWidth = 202;
        int panelHeight = 18;
        net.minecraft.client.network.ClientPlayerEntity player = client.player;
        net.minecraft.item.Item[] tracked = {Items.ENDER_PEARL, Items.CHORUS_FRUIT};
        String[] labels = {"ENDER PEARL", "CHORUS FRUIT"};
        float[] progress = new float[tracked.length];
        for (int i = 0; i < tracked.length; i++) {
            if (player.getItemCooldownManager().isCoolingDown(tracked[i])) {
                progress[i] = player.getItemCooldownManager().getCooldownProgress(tracked[i], 0.0F);
                row++;
            }
        }
        if (row == 0) return;
        panelHeight = 8 + row * 22;
        Render2D.glassPanel(matrices, x, y, panelWidth, panelHeight, 0xFF70C7FF);
        Render2D.rect(matrices, x, y, 2, panelHeight, 0xFF70C7FF);
        Render2D.text(matrices, "ITEM COOLDOWNS", x + 8, y + 5, 0xFF9FD9FF);
        int line = 0;
        for (int i = 0; i < tracked.length; i++) {
            if (progress[i] <= 0.0F) continue;
            int lineY = y + 19 + line * 22;
            String label = labels[i];
            Render2D.text(matrices, label, x + 8, lineY + 2, TEXT);
            int barX = x + 116;
            int barY = lineY + 3;
            int barWidth = 48;
            Render2D.rect(matrices, barX, barY, barWidth, 5, 0xFF354154);
            int remaining = Math.max(0, Math.min(barWidth, Math.round(barWidth * progress[i])));
            Render2D.rect(matrices, barX, barY, remaining, 5, 0xFF70C7FF);
            Render2D.text(matrices, Math.round(progress[i] * 100) + "%", x + 168, lineY + 2, 0xFFB8C6D8);
            line++;
        }
    }

    private static void drawHitInfoHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("hitinfohud");
        int y = HudLayout.getY("hitinfohud");
        LivingEntity aimed = HitInfoRuntime.getAimedTarget(client);
        LivingEntity hit = HitInfoRuntime.getLastHitTarget();
        long age = HitInfoRuntime.getLastHitAgeMillis();
        boolean showHit = hit != null && age < 2600L;
        if (aimed == null && !showHit) return;

        int rows = (aimed != null ? 1 : 0) + (showHit ? 1 : 0);
        int panelHeight = 20 + rows * 22;
        Render2D.glassPanel(matrices, x, y, 220, panelHeight, 0xFFFFC56E);
        Render2D.rect(matrices, x, y, 2, panelHeight, 0xFFFFC56E);
        Render2D.text(matrices, "HIT INFORMATION", x + 9, y + 6, 0xFFFFD98A);
        int rowY = y + 20;

        if (aimed != null) {
            float hp = Math.max(0.0F, aimed.getHealth());
            float maxHp = Math.max(1.0F, aimed.getMaxHealth());
            int hits = HitInfoRuntime.estimateHitsToDefeat(hp);
            String estimate = hits < 0 ? "HITS: --" : "HITS: " + hits;
            String name = aimed.getDisplayName().getString();
            if (name.length() > 13) name = name.substring(0, 13);
            Render2D.text(matrices, "AIM  " + name + "  " + String.format(java.util.Locale.ROOT, "%.1f HP", hp),
                    x + 9, rowY, TEXT);
            Render2D.text(matrices, estimate, x + 9, rowY + 10, 0xFF9FD9FF);
            rowY += 22;
        }

        if (showHit) {
            String name = hit.getDisplayName().getString();
            if (name.length() > 12) name = name.substring(0, 12);
            String line = String.format(java.util.Locale.ROOT, "HIT  %s  -%.1f HP  |  %.1f left",
                    name, HitInfoRuntime.getLastDamage(), Math.max(0.0F, hit.getHealth()));
            Render2D.text(matrices, line, x + 9, rowY, 0xFFFFD98A);
        }
    }

    private static void drawIdleReminder(MatrixStack matrices) {
        long idleSeconds = IdleReminderRuntime.getIdleSeconds();
        Module reminder = ModuleManager.get("antiafk");
        long threshold = reminder == null ? 60L
                : Math.round(reminder.getNumber("threshold", 1) * 60L);
        if (idleSeconds < threshold) return;
        int x = HudLayout.getX("idle");
        int y = HudLayout.getY("idle");
        String message = "IDLE  " + (idleSeconds / 60L) + "m";
        Render2D.glassPanel(matrices, x, y, 100, 20, 0xFFE6B56A);
        Render2D.rect(matrices, x, y, 2, 20, 0xFFE6B56A);
        Render2D.text(matrices, message, x + 8, y + 6, 0xFFFFD69B);
    }

    private static void drawCustomCrosshair(MatrixStack matrices, MinecraftClient client) {
        Module module = ModuleManager.get("customcrosshair");
        int size = (int) module.getNumber("size", 5);
        int gap = (int) module.getNumber("gap", 3);
        int thickness = (int) module.getNumber("thickness", 1);
        int color = switch (module.getMode("color", "Blue")) {
            case "White" -> 0xFFF4F7FF;
            case "Green" -> 0xFF71E5A5;
            case "Red" -> 0xFFFF7777;
            default -> 0xFF70C7FF;
        };
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        Render2D.rect(matrices, cx - size - gap, cy - thickness / 2, size, thickness, color);
        Render2D.rect(matrices, cx + gap + 1, cy - thickness / 2, size, thickness, color);
        Render2D.rect(matrices, cx - thickness / 2, cy - size - gap, thickness, size, color);
        Render2D.rect(matrices, cx - thickness / 2, cy + gap + 1, thickness, size, color);
    }

    private static boolean isAmbienceSnowEnabled() {
        Module ambience = ModuleManager.get("ambience");
        return ambience != null && ambience.isEnabled()
                && "snow".equals(ModuleRuntime.getAmbienceMode());
    }

    private static void drawSnow(MatrixStack matrices, MinecraftClient client) {
        long tick = client.world == null ? 0L : client.world.getTime();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        for (int i = 0; i < 36; i++) {
            int x = Math.floorMod(i * 83 + (int) (tick * (i % 3 + 1)), Math.max(1, screenWidth));
            int y = Math.floorMod(i * 47 + (int) (tick * (i % 2 + 1)), Math.max(1, screenHeight));
            Render2D.rect(matrices, x, y, 2, 2, 0xDDEAF6FF);
        }
    }


    private static void drawWinterTheme(MatrixStack matrices, MinecraftClient client) {
        Module winter = ModuleManager.get("wintertheme");
        int intensity = (int) winter.getNumber("intensity", 2);
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        long tick = client.world == null ? 0L : client.world.getTime();

        // Light, deterministic snow particles; no textures or expensive post-processing.
        int flakes = 18 + intensity * 14;
        for (int i = 0; i < flakes; i++) {
            int x = Math.floorMod(i * 97 + (int) (tick * (i % 3 + 1)), Math.max(1, screenWidth));
            int y = Math.floorMod(i * 53 + (int) (tick * (i % 2 + 1)), Math.max(1, screenHeight));
            int alpha = 0x88 + (i % 4) * 0x18;
            Render2D.rect(matrices, x, y, 2, 2, (alpha << 24) | 0x00EAF5FF);
        }

        if (winter.getBoolean("garland", true)) {
            int[] lights = {0xFFFF6B6B, 0xFF70D99A, 0xFFFFD477};
            Render2D.rect(matrices, 0, 0, screenWidth, 2, 0xAA1C332B);
            for (int x = 12, i = 0; x < screenWidth - 8; x += 28, i++) {
                int color = lights[i % lights.length];
                Render2D.rect(matrices, x, 2 + (i % 2), 5, 5, color);
                Render2D.rect(matrices, x + 1, 3 + (i % 2), 2, 2, 0x99FFFFFF);
            }
        }

        String greeting = "HAPPY NEW YEAR  •  AiCheatClient";
        int greetingWidth = client.textRenderer.getWidth(greeting);
        Render2D.text(matrices, greeting, Math.max(4, (screenWidth - greetingWidth) / 2),
                10, 0xFFFFD98A);
    }

    private static void drawCard(MatrixStack matrices, String id, String label, MinecraftClient client) {
        int x = HudLayout.getX(id);
        int y = HudLayout.getY(id);
        int width = client.textRenderer.getWidth(label) + 16;
        Render2D.glassPanel(matrices, x, y, width, 18, ACCENT);
        Render2D.rect(matrices, x, y, 2, 18, ACCENT);
        Render2D.text(matrices, label, x + 8, y + 5, TEXT);
    }
}
