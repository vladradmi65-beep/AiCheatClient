package dev.aicheatclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Cosmetic world-space nameplates for player entities.
 * Player-list entries are snapshotted once per client tick to avoid repeated
 * network-handler lookups in the render loop.
 */
public final class NameTagsModule {
    private static final Map<UUID, PlayerListEntry> PLAYER_ENTRIES = new HashMap<>();
    private static final Map<UUID, Float> HEALTH_ANIMATION = new HashMap<>();
    private static final Set<UUID> SEEN_THIS_FRAME = new HashSet<>();

    private NameTagsModule() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> refreshPlayerCache(client));
        WorldRenderEvents.LAST.register(NameTagsModule::render);
    }

    private static Module module() {
        return ModuleManager.get("nametags");
    }

    private static boolean enabled() {
        Module module = module();
        return module != null && module.isImplemented() && module.isEnabled();
    }

    private static void refreshPlayerCache(MinecraftClient client) {
        PLAYER_ENTRIES.clear();
        if (client.getNetworkHandler() != null) {
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                PLAYER_ENTRIES.put(entry.getProfile().getId(), entry);
            }
        }
        if (client.world == null) {
            HEALTH_ANIMATION.clear();
        }
    }

    private static void render(WorldRenderContext context) {
        if (!enabled() || context.world() == null || context.matrixStack() == null
                || context.consumers() == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Module settings = module();
        double maxDistance = settings.getNumber("distance", 32.0D);
        double maxDistanceSquared = maxDistance * maxDistance;
        float scaleSetting = (float) settings.getNumber("scale", 1.0D);
        boolean showHealth = settings.getBoolean("health", true);
        boolean showPing = settings.getBoolean("ping", true);
        boolean showDistance = settings.getBoolean("distancetext", true);
        boolean showItem = settings.getBoolean("item", false);
        boolean showArmor = settings.getBoolean("armor", true);
        boolean showSelf = settings.getBoolean("self", false);
        boolean showInvisible = settings.getBoolean("invisible", false);
        boolean simple = "Simple".equalsIgnoreCase(settings.getMode("mode", "Detailed"));

        Vec3d cameraPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        float tickDelta = context.tickDelta();

        SEEN_THIS_FRAME.clear();
        boolean previousDepth = RenderSystem.isDepthTestEnabled();
        boolean previousBlend = RenderSystem.isBlendEnabled();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            for (PlayerEntity player : context.world().getPlayers()) {
                if (player.isRemoved() || !player.isAlive()) continue;
                if (player == client.player && (!showSelf || !client.options.getPerspective().isFirstPerson())) {
                    // Self is useful only in third-person camera.
                    if (player == client.player && !showSelf) continue;
                }
                if (player.isInvisible() && !showInvisible) continue;

                Vec3d playerPos = player.getLerpedPos(tickDelta);
                if (playerPos.squaredDistanceTo(client.player.getLerpedPos(tickDelta)) > maxDistanceSquared) {
                    continue;
                }

                SEEN_THIS_FRAME.add(player.getUuid());
                renderNameTag(matrices, consumers, client, player, playerPos, cameraPos,
                        scaleSetting, tickDelta, showHealth, showPing, showDistance,
                        showItem, showArmor, simple);
            }
        } finally {
            HEALTH_ANIMATION.keySet().removeIf(uuid -> !SEEN_THIS_FRAME.contains(uuid));
            RenderSystem.depthMask(true);
            if (previousDepth) RenderSystem.enableDepthTest();
            else RenderSystem.disableDepthTest();
            if (previousBlend) RenderSystem.enableBlend();
            else RenderSystem.disableBlend();
        }
    }

    private static void renderNameTag(MatrixStack matrices, VertexConsumerProvider consumers,
                                      MinecraftClient client, PlayerEntity player, Vec3d playerPos,
                                      Vec3d cameraPos, float scaleSetting, float tickDelta,
                                      boolean showHealth, boolean showPing, boolean showDistance,
                                      boolean showItem, boolean showArmor, boolean simple) {
        double distance = Math.sqrt(playerPos.squaredDistanceTo(client.player.getLerpedPos(tickDelta)));
        float distanceScale = (float) Math.max(0.72D, Math.min(1.0D, 12.0D / Math.max(12.0D, distance)));
        float scale = 0.025F * scaleSetting * distanceScale;

        String name = player.getGameProfile().getName();
        int nameColor = teamColor(player);
        float health = Math.max(0.0F, player.getHealth());
        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float absorption = Math.max(0.0F, player.getAbsorptionAmount());
        float healthRatio = Math.max(0.0F, Math.min(1.0F, health / maxHealth));

        float animatedHealth = HEALTH_ANIMATION.getOrDefault(player.getUuid(), healthRatio);
        animatedHealth += (healthRatio - animatedHealth) * 0.18F;
        HEALTH_ANIMATION.put(player.getUuid(), animatedHealth);

        String healthText = String.format(java.util.Locale.ROOT, "%.1f", health)
                + (absorption > 0.0F
                ? String.format(java.util.Locale.ROOT, " + %.1f", absorption) : "") + " HP";
        String detail = "";
        if (!simple) {
            double blocks = Math.sqrt(playerPos.squaredDistanceTo(client.player.getLerpedPos(tickDelta)));
            if (showDistance) detail += String.format(java.util.Locale.ROOT, "%.1fm", blocks);
            if (showPing) {
                PlayerListEntry entry = PLAYER_ENTRIES.get(player.getUuid());
                String ping = entry == null ? "--" : entry.getLatency() + "ms";
                detail += (detail.isEmpty() ? "" : "  ") + ping;
            }
            if (showArmor) detail += (detail.isEmpty() ? "" : "  ") + "ARM " + player.getArmor();
        }

        int textWidth = client.textRenderer.getWidth(name);
        if (showHealth || simple) textWidth = Math.max(textWidth, client.textRenderer.getWidth(healthText));
        if (!detail.isEmpty()) textWidth = Math.max(textWidth, client.textRenderer.getWidth(detail));
        int panelWidth = Math.max(54, textWidth + 12);
        int top = showItem && !player.getMainHandStack().isEmpty() ? -43 : -31;
        int panelHeight = simple ? 20 : 36;

        matrices.push();
        try {
            matrices.translate(playerPos.x - cameraPos.x,
                    playerPos.y + player.getHeight() + 0.48D - cameraPos.y,
                    playerPos.z - cameraPos.z);
            matrices.multiply(client.getEntityRenderDispatcher().getRotation());
            matrices.scale(-scale, -scale, scale);

            if (showItem && !player.getMainHandStack().isEmpty()) {
                ItemStack held = player.getMainHandStack();
                client.getItemRenderer().renderInGui(held, -8, top - 17);
            }

            DrawableHelper.fill(matrices, -panelWidth / 2 - 3, top - 2,
                    panelWidth / 2 + 3, top + panelHeight, 0x99080B11);
            DrawableHelper.fill(matrices, -panelWidth / 2 - 3, top - 2,
                    panelWidth / 2 + 3, top - 1, 0xCC5B8CFF);

            drawText(client, consumers, matrices, name,
                    -client.textRenderer.getWidth(name) / 2.0F, top + 1, nameColor);

            if (simple) {
                drawText(client, consumers, matrices, healthText,
                        -client.textRenderer.getWidth(healthText) / 2.0F, top + 11, 0xFFF1F4FA);
            } else {
                if (showHealth) {
                    int barWidth = panelWidth - 12;
                    int barX = -barWidth / 2;
                    int barY = top + 14;
                    DrawableHelper.fill(matrices, barX, barY, barX + barWidth, barY + 3, 0xFF303541);
                    int animatedWidth = Math.round(barWidth * animatedHealth);
                    int actualWidth = Math.round(barWidth * healthRatio);
                    if (animatedWidth > actualWidth) {
                        DrawableHelper.fill(matrices, barX + actualWidth, barY,
                                barX + animatedWidth, barY + 3, 0xFFFFF0E8);
                    }
                    if (actualWidth > 0) {
                        DrawableHelper.fill(matrices, barX, barY,
                                barX + actualWidth, barY + 3, healthColor(healthRatio));
                    }
                    drawText(client, consumers, matrices, healthText,
                            -client.textRenderer.getWidth(healthText) / 2.0F, top + 19, 0xFFF1F4FA);
                }
                if (!detail.isEmpty()) {
                    drawText(client, consumers, matrices, detail,
                            -client.textRenderer.getWidth(detail) / 2.0F,
                            top + (showHealth ? 28 : 15), 0xFFB8C3D5);
                }
            }
        } finally {
            matrices.pop();
        }
    }

    private static void drawText(MinecraftClient client, VertexConsumerProvider consumers,
                                 MatrixStack matrices, String text, float x, float y, int color) {
        client.textRenderer.draw(text, x, y, color, true,
                matrices.peek().getPositionMatrix(), consumers,
                net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL,
                0, 0xF000F0);
    }

    private static int teamColor(PlayerEntity player) {
        if (player.getScoreboardTeam() == null) return 0xFFFFFFFF;
        Formatting formatting = player.getScoreboardTeam().getColor();
        if (formatting == null || formatting.getColorValue() == null) return 0xFFFFFFFF;
        return 0xFF000000 | formatting.getColorValue();
    }

    private static int healthColor(float ratio) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));
        int red;
        int green;
        if (clamped >= 0.5F) {
            float t = (clamped - 0.5F) * 2.0F;
            red = Math.round(255.0F * (1.0F - t));
            green = 220;
        } else {
            float t = clamped * 2.0F;
            red = 255;
            green = Math.round(70.0F + 150.0F * t);
        }
        return 0xFF000000 | (red << 16) | (green << 8) | 0x45;
    }
}
