package dev.aicheatclient.hud;

import dev.aicheatclient.input.ClickStats;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.Palette;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class HudRenderer {
    private static final int PANEL = 0xD9151B2B;
    private static int accent(String id) { return Palette.forModule(ModuleManager.get(id)); }
    private static final int TEXT = 0xFFF4F7FF;
    private static long fpsWindowStart = System.nanoTime();
    private static int framesInWindow;
    private static int currentFps;
    private static float targetHudAlpha;
    private static float targetHudHealth;
    private static float targetHudHealthTrail;
    private static float targetHudTargetHealth;
    private static float targetHudMaxHealth = 20.0F;
    private static UUID targetHudUuid;
    private static String targetHudName = "";
    private static String targetHudStatus = "";
    private static long targetHudTextAt;
    private static long targetHudFrameAt;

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

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        float tickDelta = tickCounter.getTickDelta(false);
        MatrixStack matrices = context.getMatrices();
        MinecraftClient client = MinecraftClient.getInstance();
        int fpsValue = updateFpsCounter();
        if (client.player == null) return;

        if (enabled("ambiencehud")) AmbienceHud.render(matrices, client);
        if (enabled("watermark")) {
            int ping = getPing(client);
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
        if (enabled("directionhud")) drawDirectionHud(matrices, client);
        if (enabled("biomehud")) drawBiomeHud(matrices, client);
        if (enabled("worldtimehud")) drawWorldTimeHud(matrices, client);
        if (enabled("pinghud")) drawPingHud(matrices, client);
        if (enabled("fps")) drawCard(matrices, "fps", "FPS  " + fpsValue, client);
        if (enabled("cps")) drawCard(matrices, "cps", "CPS  " + ClickStats.getCps(), client);
        if (enabled("keystrokes")) drawKeystrokes(matrices, client);
        if (enabled("speedometer")) drawSpeedometer(matrices, client);
        drawTargetHud(matrices, client);
        if (enabled("armorhud")) drawArmorHud(context, matrices, client);
        if (enabled("potionhud")) drawPotionHud(matrices, client);
        if (enabled("totemcounter")) drawTotemCounter(context, matrices, client);
        if (enabled("cooldownhud")) drawCooldownHud(matrices, client);
        if (enabled("customcrosshair")) drawCustomCrosshair(matrices, client);
        if (enabled("wintertheme")) drawWinterTheme(matrices, client);
    }

    private static boolean enabled(String id) {
        Module module = ModuleManager.get("interface");
        if (module != null) {
            dev.aicheatclient.module.ModuleSetting setting = module.getSetting(id);
            if (setting != null) return module.isEnabled() && setting.getBoolean();
        }
        Module legacy = ModuleManager.get(id);
        return legacy != null && legacy.isEnabled();
    }

    private static int getPing(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return -1;
        var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }

    private static void drawPingHud(MatrixStack matrices, MinecraftClient client) {
        int ping = getPing(client);
        drawCard(matrices, "pinghud", "ПИНГ  " + (ping < 0 ? "--" : ping + " ms"), client);
    }

    private static void drawDirectionHud(MatrixStack matrices, MinecraftClient client) {
        String direction = client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT);
        String arrow = switch (direction) {
            case "NORTH" -> "↑";
            case "SOUTH" -> "↓";
            case "EAST" -> "→";
            case "WEST" -> "←";
            default -> "•";
        };
        drawCard(matrices, "directionhud", arrow + "  " + direction, client);
    }

    private static void drawBiomeHud(MatrixStack matrices, MinecraftClient client) {
        BlockPos pos = client.player.getBlockPos();
        String biome = client.world.getBiome(pos).getKey()
                .map(key -> key.getValue().getPath().replace('_', ' '))
                .orElse("unknown");
        drawCard(matrices, "biomehud", "БИОМ  " + biome.toUpperCase(java.util.Locale.ROOT), client);
    }

    private static void drawWorldTimeHud(MatrixStack matrices, MinecraftClient client) {
        long dayTime = Math.floorMod(client.world.getTimeOfDay(), 24000L);
        int hours = (int) ((dayTime / 1000L + 6L) % 24L);
        int minutes = (int) ((dayTime % 1000L) * 60L / 1000L);
        long day = Math.max(1L, client.world.getTime() / 24000L + 1L);
        String clock = String.format(java.util.Locale.ROOT, "%02d:%02d", hours, minutes);
        drawCard(matrices, "worldtimehud", "ДЕНЬ " + day + "  " + clock, client);
    }

    private static void drawSpeedometer(MatrixStack matrices, MinecraftClient client) {
        double vx = client.player.getVelocity().x;
        double vz = client.player.getVelocity().z;
        double speed = Math.sqrt(vx * vx + vz * vz) * 20.0;
        String label = String.format(java.util.Locale.ROOT, "СКОРОСТЬ  %.2f b/s", speed);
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
        int foreground = pressed ? 0xFFFFFFFF : 0xFFB8C6D8;
        Render2D.glassPanel(matrices, x, y, width, 20, accent("keystrokes"));
        Render2D.rect(matrices, x, y + 1, width, 1, pressed ? 0xFFB8E5FF : 0x556E8DAA);
        Render2D.centeredText(matrices, label, x + width / 2, y + 7, foreground);
    }

    private static void drawTargetHud(MatrixStack matrices, MinecraftClient client) {
        long now = System.nanoTime();
        float frameSeconds = targetHudFrameAt == 0L ? 1.0F / 60.0F
                : Math.min(0.05F, Math.max(0.0F, (now - targetHudFrameAt) / 1_000_000_000.0F));
        targetHudFrameAt = now;

        LivingEntity target = null;
        if (enabled("targethud") && client.player != null && client.world != null
                && client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != client.player && living.isAlive() && !living.isRemoved()
                && !living.isInvisible() && living.getWorld() == client.world) {
            target = living;
        }

        boolean visible = target != null;
        targetHudAlpha = clamp01(targetHudAlpha + (visible ? frameSeconds * 8.0F : -frameSeconds * 6.0F));
        if (visible) {
            float maxHealth = Math.max(1.0F, target.getMaxHealth());
            float health = Math.max(0.0F, Math.min(maxHealth, target.getHealth()));
            float progress = health / maxHealth;

            if (!target.getUuid().equals(targetHudUuid)) {
                targetHudUuid = target.getUuid();
                targetHudHealth = progress;
                targetHudHealthTrail = progress;
                targetHudTargetHealth = progress;
                targetHudTextAt = 0L;
            }
            targetHudTargetHealth = progress;
            targetHudMaxHealth = maxHealth;
            targetHudHealth += (targetHudTargetHealth - targetHudHealth)
                    * Math.min(1.0F, frameSeconds * 14.0F);
            targetHudHealthTrail += (targetHudTargetHealth - targetHudHealthTrail)
                    * Math.min(1.0F, frameSeconds * 3.2F);

            if (now - targetHudTextAt >= 100_000_000L) {
                String rawName = target.getDisplayName().getString();
                String trimmed = client.textRenderer.trimToWidth(rawName, 154);
                targetHudName = trimmed.equals(rawName) ? trimmed : trimmed + "...";
                double distance = Math.sqrt(client.player.getPos().squaredDistanceTo(target.getPos()));
                targetHudStatus = String.format(java.util.Locale.ROOT,
                        "%.1f / %.1f HP   •   %.1f m", health, maxHealth, distance);
                targetHudTextAt = now;
            }
        }

        if (targetHudAlpha <= 0.01F || client.player == null) return;

        int x = HudLayout.getX("targethud");
        int y = HudLayout.getY("targethud");
        int width = 184;
        int height = 48;
        float scale = 0.94F + targetHudAlpha * 0.06F;
        int accent = accent("targethud");
        int alphaBackground = withAlpha(0xE50D1525, targetHudAlpha);
        int alphaOutline = withAlpha(0x657CCFFF, targetHudAlpha);
        int alphaAccent = withAlpha(accent, targetHudAlpha);
        int alphaText = withAlpha(TEXT, targetHudAlpha);
        int alphaMuted = withAlpha(0xFFB8C6D8, targetHudAlpha);

        matrices.push();
        matrices.translate(x + width / 2.0F, y + height / 2.0F, 0.0F);
        matrices.scale(scale, scale, 1.0F);
        matrices.translate(-(x + width / 2.0F), -(y + height / 2.0F), 0.0F);

        Render2D.roundRect(matrices, x, y, width, height, 6, alphaBackground);
        Render2D.roundOutline(matrices, x, y, width, height, 6, alphaOutline);
        Render2D.roundRect(matrices, x, y + 5, 2, height - 10, 1, alphaAccent);
        Render2D.text(matrices, targetHudName, x + 9, y + 6, alphaText);

        int barX = x + 9;
        int barY = y + 24;
        int barWidth = 166;
        Render2D.roundRect(matrices, barX, barY, barWidth, 5, 2,
                withAlpha(0xFF303B50, targetHudAlpha));
        int trailWidth = Math.max(0, Math.min(barWidth,
                Math.round(barWidth * targetHudHealthTrail)));
        int healthWidth = Math.max(0, Math.min(barWidth,
                Math.round(barWidth * targetHudHealth)));
        Render2D.roundRect(matrices, barX, barY, trailWidth, 5, 2,
                withAlpha(0xFFFFB86B, targetHudAlpha));
        Render2D.roundRect(matrices, barX, barY, healthWidth, 5, 2,
                withAlpha(0xFF70D9A0, targetHudAlpha));
        Render2D.text(matrices, targetHudStatus, x + 9, y + 34, alphaMuted);
        matrices.pop();
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static int withAlpha(int color, float alpha) {
        int original = (color >>> 24) & 0xFF;
        int adjusted = Math.max(0, Math.min(255, Math.round(original * clamp01(alpha))));
        return (color & 0x00FFFFFF) | (adjusted << 24);
    }

    private static void drawArmorHud(DrawContext context, MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("armorhud");
        int y = HudLayout.getY("armorhud");
        Render2D.glassPanel(matrices, x, y, 104, 28, accent("armorhud"));
        Render2D.rect(matrices, x, y, 2, 28, accent("armorhud"));
        Module armorModule = ModuleManager.get("armorhud");
        boolean durability = armorModule == null || armorModule.getBoolean("durability", true);
        for (int slot = 0; slot < client.player.getInventory().armor.size(); slot++) {
            ItemStack stack = client.player.getInventory().armor.get(slot);
            int itemX = x + 7 + slot * 24;
            if (!stack.isEmpty()) {
                context.drawItem(stack, itemX, y + 3);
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
        Render2D.glassPanel(matrices, x, y, panelWidth, 16 + visible * 13, accent("potionhud"));
        Render2D.rect(matrices, x, y, 2, 16 + visible * 13, accent("potionhud"));
        Render2D.text(matrices, "ЭФФЕКТЫ", x + 8, y + 5, accent("potionhud"));
        for (int i = 0; i < visible; i++) {
            StatusEffectInstance effect = effects.get(i);
            String name = effect.getEffectType().value().getName().getString();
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

    private static void drawTotemCounter(DrawContext context, MatrixStack matrices, MinecraftClient client) {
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
        Render2D.glassPanel(matrices, x, y, 84, 24, accent("totemcounter"));
        Render2D.rect(matrices, x, y, 2, 24, accent("totemcounter"));
        context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), x + 5, y + 4);
        Render2D.text(matrices, "x" + count, x + 30, y + 8, TEXT);
    }

    private static void drawCooldownHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("cooldownhud");
        int y = HudLayout.getY("cooldownhud");
        int row = 0;
        int panelWidth = 202;
        int panelHeight = 18;
        net.minecraft.client.network.ClientPlayerEntity player = client.player;
        ItemStack[] tracked = {new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.CHORUS_FRUIT)};
        String[] labels = {"ЭНДЕР-ЖЕМЧУГ", "ПЛОД ХОРУСА"};
        float[] progress = new float[tracked.length];
        for (int i = 0; i < tracked.length; i++) {
            if (player.getItemCooldownManager().isCoolingDown(tracked[i])) {
                progress[i] = player.getItemCooldownManager().getCooldownProgress(tracked[i], 0.0F);
                row++;
            }
        }
        if (row == 0) return;
        panelHeight = 8 + row * 22;
        Render2D.glassPanel(matrices, x, y, panelWidth, panelHeight, accent("cooldownhud"));
        Render2D.rect(matrices, x, y, 2, panelHeight, accent("cooldownhud"));
        Render2D.text(matrices, "ПЕРЕЗАРЯДКА", x + 8, y + 5, accent("cooldownhud"));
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
            Render2D.rect(matrices, barX, barY, remaining, 5, accent("cooldownhud"));
            Render2D.text(matrices, Math.round(progress[i] * 100) + "%", x + 168, lineY + 2, 0xFFB8C6D8);
            line++;
        }
    }

    private static void drawCustomCrosshair(MatrixStack matrices, MinecraftClient client) {
        Module module = ModuleManager.get("customcrosshair");
        int size = (int) module.getNumber("size", 5);
        int gap = (int) module.getNumber("gap", 3);
        int thickness = (int) module.getNumber("thickness", 1);
        int color = Palette.forModule(module);
        int storedX = HudLayout.getX("customcrosshair");
        int storedY = HudLayout.getY("customcrosshair");
        boolean centered = storedX == 8 && storedY == 8;
        int cx = centered ? client.getWindow().getScaledWidth() / 2 : storedX;
        int cy = centered ? client.getWindow().getScaledHeight() / 2 : storedY;
        Render2D.rect(matrices, cx - size - gap, cy - thickness / 2, size, thickness, color);
        Render2D.rect(matrices, cx + gap + 1, cy - thickness / 2, size, thickness, color);
        Render2D.rect(matrices, cx - thickness / 2, cy - size - gap, thickness, size, color);
        Render2D.rect(matrices, cx - thickness / 2, cy + gap + 1, thickness, size, color);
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
            Render2D.rect(matrices, x, y, 2, 2, (alpha << 24) | (accent("wintertheme") & 0x00FFFFFF));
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

        String greeting = "С НОВЫМ ГОДОМ  •  AiCheatClient";
        int greetingWidth = client.textRenderer.getWidth(greeting);
        Render2D.text(matrices, greeting, Math.max(4, (screenWidth - greetingWidth) / 2),
                10, accent("wintertheme"));
    }

    private static void drawCard(MatrixStack matrices, String id, String label, MinecraftClient client) {
        int x = HudLayout.getX(id);
        int y = HudLayout.getY(id);
        int width = client.textRenderer.getWidth(label) + 16;
        Render2D.glassPanel(matrices, x, y, width, 18, accent(id));
        Render2D.rect(matrices, x, y, 2, 18, accent(id));
        Render2D.text(matrices, label, x + 8, y + 5, TEXT);
    }
}
