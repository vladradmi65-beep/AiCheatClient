package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

/**
 * Client-only outline for the living entity currently hit by the vanilla crosshair raycast.
 * It never searches entities or reads a target from a combat module.
 */
public final class TargetESP {
    private static boolean registered;

    private TargetESP() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(TargetESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("targetesp");
        if (module == null || !module.isImplemented() || !module.isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.world() == null
                || context.matrixStack() == null || context.camera() == null) return;

        // EntityHitResult is produced by the normal crosshair raycast. A block hit,
        // empty crosshair, invisible entity or non-living entity produces no marker.
        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)) return;
        if (target == client.player || target.isRemoved() || !target.isAlive()
                || target.isInvisible() || target.getWorld() != client.world) return;

        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) return;

        int color = Palette.forModule(module);
        String style = module.getMode("style", "Pulse");
        double speed = module.getNumber("speed", 1.0D);
        double time = System.nanoTime() * 1.0E-9D * speed;
        float pulse = 0.68F + 0.25F * (float) Math.sin(time * 3.1D);

        double camX = context.camera().getPos().x;
        double camY = context.camera().getPos().y;
        double camZ = context.camera().getPos().z;
        Box box = target.getBoundingBox().expand(0.035D).offset(-camX, -camY, -camZ);
        double cx = (box.minX + box.maxX) * 0.5D;
        double cz = (box.minZ + box.maxZ) * 0.5D;
        double radius = Math.max(box.maxX - box.minX, box.maxZ - box.minZ) * 0.5D + 0.16D;
        double midY = (box.minY + box.maxY) * 0.5D;
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            if ("Ring".equals(style)) {
                Render3D.circle(context.matrixStack(), lines, cx, box.minY + 0.06D, cz,
                        radius, color, 0.95F, time * 1.4D, 48);
                Render3D.circle(context.matrixStack(), lines, cx, box.minY + 0.075D, cz,
                        radius * 0.72D, color, 0.42F, -time * 0.8D, 40);
                for (int i = 0; i < 8; i++) {
                    double angle = time * 1.4D + Math.PI * 2.0D * i / 8.0D;
                    Render3D.line(context.matrixStack(), lines,
                            cx + Math.cos(angle) * radius * 0.72D, box.minY + 0.075D,
                            cz + Math.sin(angle) * radius * 0.72D,
                            cx + Math.cos(angle) * radius, box.minY + 0.06D,
                            cz + Math.sin(angle) * radius, color, 0.72F);
                }
            } else if ("Crystals".equals(style)) {
                for (int i = 0; i < 4; i++) {
                    double angle = time * 0.55D + Math.PI * 0.5D * i;
                    double x = cx + Math.cos(angle) * radius * 1.25D;
                    double z = cz + Math.sin(angle) * radius * 1.25D;
                    double y = midY + Math.sin(time * 1.7D + i) * 0.13D;
                    Render3D.diamond(context.matrixStack(), lines, x, y, z,
                            0.19D, 0.34D, color, 0.88F, -angle);
                }
                Render3D.box(context.matrixStack(), lines, box, color, 0.30F);
            } else if ("Orbits".equals(style)) {
                for (int i = 0; i < 3; i++) {
                    double phase = time * (0.8D + i * 0.18D) + i * 2.094D;
                    double orbit = radius * (1.05D + i * 0.16D);
                    for (int segment = 0; segment < 48; segment++) {
                        double a1 = phase + Math.PI * 2.0D * segment / 48.0D;
                        double a2 = phase + Math.PI * 2.0D * (segment + 1) / 48.0D;
                        double y1 = midY + Math.sin(a1 + i) * (box.maxY - box.minY) * 0.36D;
                        double y2 = midY + Math.sin(a2 + i) * (box.maxY - box.minY) * 0.36D;
                        Render3D.line(context.matrixStack(), lines,
                                cx + Math.cos(a1) * orbit, y1, cz + Math.sin(a1) * orbit,
                                cx + Math.cos(a2) * orbit, y2, cz + Math.sin(a2) * orbit,
                                color, 0.76F);
                    }
                }
            } else if ("Ghosts".equals(style)) {
                for (int i = 1; i <= 3; i++) {
                    double offset = Math.sin(time * 1.8D + i * 0.8D) * 0.12D;
                    Box ghost = box.expand(0.025D * i).offset(0.0D, offset + i * 0.045D, 0.0D);
                    Render3D.box(context.matrixStack(), lines, ghost, color, 0.44F - i * 0.09F);
                }
            } else if ("Spirits".equals(style)) {
                for (int i = 0; i < 5; i++) {
                    double phase = time * (0.75D + i * 0.07D) + i * 1.256D;
                    double x = cx + Math.cos(phase) * radius * (0.9D + (i % 2) * 0.35D);
                    double z = cz + Math.sin(phase) * radius * (0.9D + (i % 2) * 0.35D);
                    double y = box.minY + 0.25D + i * 0.27D + Math.sin(time * 2.0D + i) * 0.16D;
                    Render3D.diamond(context.matrixStack(), lines, x, y, z,
                            0.075D, 0.13D, color, 0.85F, phase);
                    Render3D.line(context.matrixStack(), lines, x, y - 0.13D, z,
                            x - Math.cos(phase) * 0.10D, y - 0.28D,
                            z - Math.sin(phase) * 0.10D, color, 0.32F);
                }
            } else {
                if (module.getBoolean("softglow", true)) {
                    Render3D.box(context.matrixStack(), lines, box.expand(0.075D),
                            color, 0.18F * pulse);
                }
                Render3D.box(context.matrixStack(), lines, box, color,
                        "Pulse".equals(style) ? pulse : 0.95F);
                if ("Double".equals(style)) {
                    Render3D.box(context.matrixStack(), lines, box.expand(0.045D), color, 0.48F);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
