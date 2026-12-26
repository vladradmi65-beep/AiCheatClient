package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

import java.awt.Color;

public final class TargetESP {
    private TargetESP() { }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(TargetESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("targetesp");
        if (module == null || !module.isImplemented() || !module.isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null
                || !(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (target == null || target == client.player || target.isRemoved() || !target.isAlive()) return;

        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) return;

        float[] color = getColor(module.getMode("color", "Blue"));
        float pulse = 0.72F + 0.18F * (float) Math.sin(System.currentTimeMillis() / 180.0D);
        String style = module.getMode("style", "Pulse");
        boolean softGlow = module.getBoolean("softglow", true);

        double tickDelta = context.tickDelta();
        Box box = target.getBoundingBox().expand(0.035D);
        double cameraX = context.camera().getPos().x;
        double cameraY = context.camera().getPos().y;
        double cameraZ = context.camera().getPos().z;
        box = box.offset(-cameraX, -cameraY, -cameraZ);

        context.matrixStack().push();
        try {
            if (softGlow) {
                VertexConsumer glow = consumers.getBuffer(RenderLayer.getLines());
                float glowScale = "Pulse".equals(style) ? pulse : 0.55F;
                WorldRenderer.drawBox(context.matrixStack(), glow, box.expand(0.075D),
                        color[0], color[1], color[2], 0.22F * glowScale);
            }

            VertexConsumer outline = consumers.getBuffer(RenderLayer.getLines());
            float alpha = "Pulse".equals(style) ? pulse : 0.95F;
            WorldRenderer.drawBox(context.matrixStack(), outline, box,
                    color[0], color[1], color[2], alpha);

            if ("Double".equals(style)) {
                VertexConsumer outer = consumers.getBuffer(RenderLayer.getLines());
                WorldRenderer.drawBox(context.matrixStack(), outer, box.expand(0.045D),
                        color[0], color[1], color[2], 0.48F);
            }
        } finally {
            context.matrixStack().pop();
        }
    }

    private static float[] getColor(String mode) {
        int rgb;
        switch (mode) {
            case "Purple" -> rgb = 0xA879FF;
            case "Green" -> rgb = 0x65E6A4;
            case "Rainbow" -> rgb = Color.HSBtoRGB((System.currentTimeMillis() % 5000L) / 5000.0F, 0.78F, 1.0F);
            default -> rgb = 0x55BFFF;
        }
        return new float[] {
                ((rgb >> 16) & 255) / 255.0F,
                ((rgb >> 8) & 255) / 255.0F,
                (rgb & 255) / 255.0F
        };
    }
}
