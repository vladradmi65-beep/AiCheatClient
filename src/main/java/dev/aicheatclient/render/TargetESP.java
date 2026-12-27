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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Depth-tested decorative effects around the visible living entity tracked by TargetTracker. */
public final class TargetESP {
    private TargetESP() { }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(TargetESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("targetesp");
        if (module == null || !module.isImplemented() || !module.isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        LivingEntity target = TargetTracker.getTarget();
        if (client.player == null || client.world == null || target == null
                || target.isRemoved() || !target.isAlive() || target.isInvisible()
                || !client.player.canSee(target)) return;

        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null || context.matrixStack() == null) return;

        float fade = TargetTracker.getAlpha();
        if (fade <= 0.01F) return;

        int color = Palette.forModule(module);
        String style = module.getMode("style", "Pulse");
        double time = System.currentTimeMillis() * 0.001D * module.getNumber("speed", 1.0D);
        float pulse = 0.68F + 0.25F * (float) Math.sin(time * 3.1D);
        Vec3d camera = context.camera().getPos();
        Vec3d interpolated = target.getLerpedPos(context.tickDelta());
        Box box = target.getBoundingBox()
                .offset(interpolated.subtract(target.getPos()))
                .expand(0.035D)
                .offset(-camera.x, -camera.y, -camera.z);
        double centerX = (box.minX + box.maxX) * 0.5D;
        double centerZ = (box.minZ + box.maxZ) * 0.5D;
        double midY = (box.minY + box.maxY) * 0.5D;
        double radius = Math.max(box.maxX - box.minX, box.maxZ - box.minZ) * 0.5D + 0.16D;
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            if ("Ring".equals(style)) {
                Render3D.gradientCircle(context.matrixStack(), lines, centerX, box.minY + 0.06D,
                        centerZ, radius, 0.95F * fade, time * 1.4D, 64, time * 0.08D);
                Render3D.circle(context.matrixStack(), lines, centerX, box.minY + 0.075D,
                        centerZ, radius * 0.72D, color, 0.42F * fade, -time * 0.8D, 40);
                for (int i = 0; i < 8; i++) {
                    double angle = time * 1.4D + Math.PI * 2.0D * i / 8.0D;
                    Render3D.line(context.matrixStack(), lines,
                            centerX + Math.cos(angle) * radius * 0.72D, box.minY + 0.075D,
                            centerZ + Math.sin(angle) * radius * 0.72D,
                            centerX + Math.cos(angle) * radius, box.minY + 0.06D,
                            centerZ + Math.sin(angle) * radius, color, 0.72F * fade);
                }
            } else if ("Crystals".equals(style)) {
                for (int i = 0; i < 4; i++) {
                    double angle = time * 0.55D + Math.PI * 0.5D * i;
                    double x = centerX + Math.cos(angle) * radius * 1.25D;
                    double z = centerZ + Math.sin(angle) * radius * 1.25D;
                    double y = midY + Math.sin(time * 1.7D + i) * 0.13D;
                    Render3D.diamond(context.matrixStack(), lines, x, y, z,
                            0.19D, 0.34D, color, 0.88F * fade, -angle);
                }
                Render3D.box(context.matrixStack(), lines, box, color, 0.30F * fade);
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
                                centerX + Math.cos(a1) * orbit, y1, centerZ + Math.sin(a1) * orbit,
                                centerX + Math.cos(a2) * orbit, y2, centerZ + Math.sin(a2) * orbit,
                                color, 0.76F * fade);
                    }
                }
            } else if ("Ghosts".equals(style)) {
                for (int i = 1; i <= 3; i++) {
                    double offset = Math.sin(time * 1.8D + i * 0.8D) * 0.12D;
                    Box ghost = box.expand(0.025D * i).offset(0.0D, offset + i * 0.045D, 0.0D);
                    Render3D.box(context.matrixStack(), lines, ghost, color,
                            (0.44F - i * 0.09F) * fade);
                }
            } else if ("Spirits".equals(style)) {
                for (int i = 0; i < 5; i++) {
                    double phase = time * (0.75D + i * 0.07D) + i * 1.256D;
                    double x = centerX + Math.cos(phase) * radius * (0.9D + (i % 2) * 0.35D);
                    double z = centerZ + Math.sin(phase) * radius * (0.9D + (i % 2) * 0.35D);
                    double y = box.minY + 0.25D + i * 0.27D + Math.sin(time * 2.0D + i) * 0.16D;
                    Render3D.diamond(context.matrixStack(), lines, x, y, z,
                            0.075D, 0.13D, color, 0.85F * fade, phase);
                    Render3D.line(context.matrixStack(), lines, x, y - 0.13D, z,
                            x - Math.cos(phase) * 0.10D, y - 0.28D,
                            z - Math.sin(phase) * 0.10D, color, 0.32F * fade);
                }
            } else if ("Corners".equals(style)) {
                double x1 = box.minX, x2 = box.maxX;
                double y1 = box.minY, y2 = box.maxY;
                double z1 = box.minZ, z2 = box.maxZ;
                double lx = (x2 - x1) * 0.28D;
                double ly = (y2 - y1) * 0.22D;
                double lz = (z2 - z1) * 0.28D;
                for (int sx : new int[]{-1, 1}) {
                    for (int sz : new int[]{-1, 1}) {
                        double x = sx < 0 ? x1 : x2;
                        double z = sz < 0 ? z1 : z2;
                        Render3D.line(context.matrixStack(), lines, x, y1, z,
                                x - sx * lx, y1, z, color, fade);
                        Render3D.line(context.matrixStack(), lines, x, y1, z,
                                x, y1, z - sz * lz, color, fade);
                        Render3D.line(context.matrixStack(), lines, x, y1, z,
                                x, y1 + ly, z, color, fade);
                        Render3D.line(context.matrixStack(), lines, x, y2, z,
                                x - sx * lx, y2, z, color, fade);
                        Render3D.line(context.matrixStack(), lines, x, y2, z,
                                x, y2, z - sz * lz, color, fade);
                        Render3D.line(context.matrixStack(), lines, x, y2, z,
                                x, y2 - ly, z, color, fade);
                    }
                }
            } else {
                if (module.getBoolean("softglow", true)) {
                    Render3D.box(context.matrixStack(), lines, box.expand(0.075D),
                            color, 0.18F * pulse * fade);
                }
                Render3D.box(context.matrixStack(), lines, box, color,
                        ("Pulse".equals(style) ? pulse : 0.95F) * fade);
                if ("Double".equals(style)) {
                    Render3D.box(context.matrixStack(), lines, box.expand(0.045D),
                            color, 0.48F * fade);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
