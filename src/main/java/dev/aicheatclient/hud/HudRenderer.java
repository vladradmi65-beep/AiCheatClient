package dev.aicheatclient.hud;

import dev.aicheatclient.input.ClickStats;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.HudPanel;
import dev.aicheatclient.render.Theme;
import dev.aicheatclient.render.TargetTracker;
import dev.aicheatclient.render.Palette;
import dev.aicheatclient.render.SnowEngine;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.BlockPos;


/**
 * Performance/UI refactor: common panel styling is delegated to HudPanel;
 * the watermark is compacted to a single 20px status strip.
 */
public final class HudRenderer {
    private static final ItemStack TOTEM_ICON = new ItemStack(Items.TOTEM_OF_UNDYING);
    private static final net.minecraft.item.Item[] COOLDOWN_ITEMS = {Items.ENDER_PEARL, Items.CHORUS_FRUIT};
    private static final String[] COOLDOWN_LABELS = {"ЭНДЕР-ЖЕМЧУГ", "ПЛОД ХОРУСА"};
    private static final int PANEL = 0xD9151B2B;
    private static int accent(String id) { return Palette.forModule(ModuleManager.get(id)); }
    private static final int TEXT = 0xFFF4F7FF;
    private static long fpsWindowStart = System.nanoTime();
    private static int framesInWindow;
    private static int currentFps;
    private static java.util.UUID targetHudEntity;
    private static java.util.UUID targetTextEntity;
    private static float targetHudDamageTrail = 1.0F;
    private static long targetHudBarTime = System.nanoTime();
    private static long displayCacheAt, targetTextCacheAt;
    private static int cachedPing = -1;
    private static String cachedFpsText = "FPS  --", cachedFpsValue = "--", cachedPingText = "--";
    private static String cachedCoordinates = "XYZ  --", cachedPingHud = "ПИНГ  --", targetHudName = "", targetHudStatus = "";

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
        Render2D.beginBatch();
        try {
        MinecraftClient client = MinecraftClient.getInstance();
        int fpsValue = updateFpsCounter();
        if (client.player == null) return;
        refreshDisplayCache(client, fpsValue);

        if (enabled("ambiencehud")) AmbienceHud.render(matrices, client);
        if (enabled("watermark")) {
            drawWatermark(matrices, client, fpsValue, cachedPing);
        }
        if (enabled("coordinates")) {
            drawCard(matrices, "coordinates", cachedCoordinates, client);
        }
        if (enabled("directionhud")) drawDirectionHud(matrices, client);
        if (enabled("biomehud")) drawBiomeHud(matrices, client);
        if (enabled("worldtimehud")) drawWorldTimeHud(matrices, client);
        if (enabled("pinghud")) drawPingHud(matrices, client);
        if (enabled("fps")) drawCard(matrices, "fps", cachedFpsText, client);
        if (enabled("cps")) drawCard(matrices, "cps", "CPS  " + ClickStats.getCps(), client);
        if (enabled("keystrokes")) drawKeystrokes(matrices, client);
        if (enabled("speedometer")) drawSpeedometer(matrices, client);
        if (enabled("targethud")) drawTargetHud(matrices, client, tickDelta);
        if (enabled("armorhud")) drawArmorHud(matrices, client);
        if (enabled("potionhud")) drawPotionHud(matrices, client);
        if (enabled("totemcounter")) drawTotemCounter(matrices, client);
        if (enabled("cooldownhud")) drawCooldownHud(matrices, client);
        if (enabled("customcrosshair")) drawCustomCrosshair(matrices, client);
        if (enabled("wintertheme")) drawWinterTheme(matrices, client);
        if (enabled("musicplayer")) drawMusicPlayer(matrices, client);
        if (enabled("arraylist")) HudArrayList.render(matrices, client);
        } finally {
            Render2D.endBatch();
        }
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

    private static int withAlpha(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(((color >>> 24) & 0xFF) * alpha)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int getPing(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return -1;
        var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }

    private static void drawPingHud(MatrixStack matrices, MinecraftClient client) {
        drawCard(matrices, "pinghud", cachedPingHud, client);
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
        HudPanel.draw(matrices, x, y, width, 20, accent("keystrokes"));
        Render2D.rect(matrices, x, y + 1, width, 1, pressed ? 0xFFB8E5FF : 0x556E8DAA);
        Render2D.centeredText(matrices, label, x + width / 2, y + 7, foreground);
    }

    private static void drawTargetHud(MatrixStack matrices, MinecraftClient client, float tickDelta) {
        LivingEntity target = TargetTracker.getTarget();
        if (target == null || client.player == null) return;
        float alpha = TargetTracker.getAlpha();
        int x = HudLayout.getX("targethud");
        int y = HudLayout.getY("targethud");
        int width = 196;
        int height = 58;
        int color = accent("targethud");
        HudPanel.draw(matrices, x, y, width, height, color);
        Render2D.rect(matrices, x, y, 2, height, withAlpha(color, alpha));
        Render2D.avatar(matrices, x + 10, y + 13, 32, color, alpha);
        refreshTargetText(client, target, tickDelta);
        Render2D.text(matrices, targetHudName, x + 51, y + 8, withAlpha(TEXT, alpha));

        float maxHealth = Math.max(1.0F, target.getMaxHealth());
        float health = Math.max(0.0F, Math.min(maxHealth, target.getHealth()));
        float healthRatio = health / maxHealth;
        if (!target.getUuid().equals(targetHudEntity)) {
            targetHudEntity = target.getUuid();
            targetHudDamageTrail = healthRatio;
        }
        long barNow = System.nanoTime();
        float barDelta = Math.min(0.05F, Math.max(0.0F, (barNow - targetHudBarTime) / 1_000_000_000.0F));
        targetHudBarTime = barNow;
        float trailLerp = Math.min(1.0F, barDelta * 2.8F);
        targetHudDamageTrail += (healthRatio - targetHudDamageTrail) * trailLerp;
        targetHudDamageTrail = Math.max(healthRatio, Math.min(1.0F, targetHudDamageTrail));
        int barX = x + 51, barY = y + 27, barWidth = 132;
        Render2D.roundRect(matrices, barX, barY, barWidth, 6, 3, withAlpha(0xFF354154, alpha));
        int trailWidth = Math.round(barWidth * targetHudDamageTrail);
        int healthWidth = Math.round(barWidth * healthRatio);
        if (trailWidth > healthWidth) Render2D.roundRect(matrices, barX + healthWidth, barY,
                trailWidth - healthWidth, 6, 3, withAlpha(0xFFF4F7FF, alpha));
        int healthColor = healthRatio > 0.55F ? 0xFF6BD49A
                : healthRatio > 0.25F ? 0xFFFFC86B : 0xFFFF7185;
        if (healthWidth > 0) Render2D.roundRect(matrices, barX, barY, healthWidth, 6, 3,
                withAlpha(healthColor, alpha));
        float absorption = Math.max(0.0F, target.getAbsorptionAmount());
        int absorptionWidth = Math.min(barWidth - healthWidth, Math.round(barWidth * absorption / maxHealth));
        if (absorptionWidth > 0) Render2D.roundRect(matrices, barX + healthWidth, barY,
                absorptionWidth, 6, 3, withAlpha(0xFFFFD36B, alpha));
        Render2D.text(matrices, targetHudStatus, x + 51, y + 40, withAlpha(0xFFB8C6D8, alpha));
    }

    private static void drawArmorHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("armorhud");
        int y = HudLayout.getY("armorhud");
        HudPanel.draw(matrices, x, y, 104, 28, accent("armorhud"));
        Render2D.rect(matrices, x, y, 2, 28, accent("armorhud"));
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
        java.util.Collection<StatusEffectInstance> effects = client.player.getStatusEffects();
        if (effects.isEmpty()) return;
        int x = HudLayout.getX("potionhud");
        int y = HudLayout.getY("potionhud");
        Module potionModule = ModuleManager.get("potionhud");
        int limit = Math.max(1, Math.min(10, (int) potionModule.getNumber("maxeffects", 5)));
        boolean showDuration = potionModule.getBoolean("duration", true);
        int visible = Math.min(limit, effects.size());
        int panelWidth = showDuration ? 220 : 188;
        HudPanel.draw(matrices, x, y, panelWidth, 16 + visible * 13, accent("potionhud"));
        Render2D.rect(matrices, x, y, 2, 16 + visible * 13, accent("potionhud"));
        Render2D.text(matrices, "ЭФФЕКТЫ", x + 8, y + 5, accent("potionhud"));

        int index = 0;
        for (StatusEffectInstance effect : effects) {
            if (index >= visible) break;
            String name = effect.getEffectType().getName().getString();
            int amplifier = effect.getAmplifier() + 1;
            Render2D.text(matrices, name + "  " + amplifier,
                    x + 8, y + 17 + index * 13, TEXT);
            if (showDuration) {
                Render2D.text(matrices, formatDuration(effect.getDuration()),
                        x + 150, y + 17 + index * 13, 0xFF9FB2C9);
            }
            index++;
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
        HudPanel.draw(matrices, x, y, 84, 24, accent("totemcounter"));
        Render2D.rect(matrices, x, y, 2, 24, accent("totemcounter"));
        client.getItemRenderer().renderInGui(TOTEM_ICON, x + 5, y + 4);
        Render2D.text(matrices, "x" + count, x + 30, y + 8, TEXT);
    }

    private static void drawCooldownHud(MatrixStack matrices, MinecraftClient client) {
        int x = HudLayout.getX("cooldownhud");
        int y = HudLayout.getY("cooldownhud");
        net.minecraft.client.network.ClientPlayerEntity player = client.player;
        int rows = 0;
        if (player.getItemCooldownManager().isCoolingDown(COOLDOWN_ITEMS[0])) rows++;
        if (player.getItemCooldownManager().isCoolingDown(COOLDOWN_ITEMS[1])) rows++;
        if (rows == 0) return;

        int panelHeight = 8 + rows * 22;
        int color = accent("cooldownhud");
        HudPanel.draw(matrices, x, y, 202, panelHeight, color);
        Render2D.rect(matrices, x, y, 2, panelHeight, color);
        Render2D.text(matrices, "ПЕРЕЗАРЯДКА", x + 8, y + 5, color);
        int line = 0;
        for (int i = 0; i < COOLDOWN_ITEMS.length; i++) {
            if (!player.getItemCooldownManager().isCoolingDown(COOLDOWN_ITEMS[i])) continue;
            float progress = player.getItemCooldownManager().getCooldownProgress(COOLDOWN_ITEMS[i], 0.0F);
            int lineY = y + 19 + line * 22;
            Render2D.text(matrices, COOLDOWN_LABELS[i], x + 8, lineY + 2, TEXT);
            int barX = x + 116;
            int barY = lineY + 3;
            Render2D.rect(matrices, barX, barY, 48, 5, 0xFF354154);
            int remaining = Math.max(0, Math.min(48, Math.round(48 * progress)));
            Render2D.rect(matrices, barX, barY, remaining, 5, color);
            Render2D.text(matrices, Math.round(progress * 100) + "%", x + 168, lineY + 2, 0xFFB8C6D8);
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

        // All screen flakes are submitted through one reusable POSITION_COLOR batch.
        SnowEngine.configure(18 + intensity * 14, 1.0F, 0.35F);
        SnowEngine.render(matrices, screenWidth, screenHeight, 0.0F);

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

    private static void drawWatermark(MatrixStack matrices, MinecraftClient client, int fps, int ping) {
        int x = HudLayout.getX("watermark");
        int y = HudLayout.getY("watermark");
        int width = 246, height = 20;
        int color = accent("watermark");
        HudPanel.draw(matrices, x, y, width, height, color);
        Render2D.mark(matrices, x + 3, y + 2, 16);
        Render2D.text(matrices, "AiCheatClient", x + 22, y + 6, Theme.TEXT);
        Render2D.text(matrices, " | ", x + 108, y + 6, Theme.TEXT_DIM);
        Render2D.text(matrices, cachedFpsValue, x + 126, y + 6, Theme.TEXT);
        Render2D.text(matrices, " FPS | ", x + 150, y + 6, Theme.TEXT_DIM);
        Render2D.text(matrices, cachedPingText, x + 198, y + 6,
                ping < 0 ? Theme.TEXT_DIM : Theme.ping(ping));
    }

    private static void refreshDisplayCache(MinecraftClient client, int fps) {
        long now = System.nanoTime();
        if (now - displayCacheAt < 250_000_000L) return;
        displayCacheAt = now;
        cachedFpsValue = Integer.toString(fps);
        cachedFpsText = "FPS  " + cachedFpsValue;
        cachedPing = getPing(client);
        cachedPingText = cachedPing < 0 ? "--" : cachedPing + " ms";
        cachedPingHud = "ПИНГ  " + cachedPingText;
        BlockPos pos = client.player.getBlockPos();
        String direction = client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT);
        cachedCoordinates = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ() + "  " + direction;
    }

    private static void refreshTargetText(MinecraftClient client, LivingEntity target, float tickDelta) {
        long now = System.nanoTime();
        if (target.getUuid().equals(targetTextEntity) && now - targetTextCacheAt < 250_000_000L) return;
        targetTextEntity = target.getUuid();
        targetTextCacheAt = now;
        targetHudName = client.textRenderer.trimToWidth(target.getDisplayName().getString(), 132);
        double distance = Math.sqrt(client.player.getLerpedPos(tickDelta)
                .squaredDistanceTo(target.getLerpedPos(tickDelta)));
        float hp = Math.max(0.0F, target.getHealth());
        float absorptionValue = Math.max(0.0F, target.getAbsorptionAmount());
        targetHudStatus = absorptionValue > 0.0F
                ? String.format(java.util.Locale.ROOT, "%.1f + %.1f HP  •  %.1fm", hp, absorptionValue, distance)
                : String.format(java.util.Locale.ROOT, "%.1f HP  •  %.1fm", hp, distance);
    }

    private static void drawMusicPlayer(MatrixStack matrices, MinecraftClient client) {
        String title = dev.aicheatclient.audio.LocalMusicPlayer.getDisplayStatus();
        drawCard(matrices, "musicplayer", "♫  " + title, client);
    }

    private static void drawCard(MatrixStack matrices, String id, String label, MinecraftClient client) {
        int x = HudLayout.getX(id);
        int y = HudLayout.getY(id);
        int width = client.textRenderer.getWidth(label) + 20;
        int color = accent(id);
        HudPanel.draw(matrices, x, y, width, 20, color);
        Render2D.rect(matrices, x, y, 2, 20, color);
        Render2D.text(matrices, label, x + 9, y + 6, TEXT);
    }
}
