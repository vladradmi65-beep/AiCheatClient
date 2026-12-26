package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * Локальный 3D-снег и отпечатки шагов.
 * Эффекты существуют только на клиенте и не меняют блоки или состояние сервера.
 */
public final class SnowAmbience {
    private static final Deque<Footprint> FOOTPRINTS = new ArrayDeque<>();
    private static Vec3d lastStep;
    private static long lastStepTick = Long.MIN_VALUE;

    private SnowAmbience() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(SnowAmbience::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(SnowAmbience::render);
    }

    private static Module ambience() {
        return ModuleManager.get("ambience");
    }

    private static boolean active() {
        Module module = ambience();
        return module != null && module.isEnabled()
                && "snow".equalsIgnoreCase(module.getMode("mode", "clear"));
    }

    private static void tick(MinecraftClient client) {
        if (!active() || client.player == null || client.world == null) {
            lastStep = null;
            return;
        }

        PlayerEntity player = client.player;
        if (!player.isOnGround()) return;

        Vec3d current = player.getPos();
        if (lastStep == null) {
            lastStep = current;
            return;
        }

        double dx = current.x - lastStep.x;
        double dz = current.z - lastStep.z;
        if (dx * dx + dz * dz < 0.30 || client.world.getTime() == lastStepTick) return;

        double yaw = Math.atan2(dz, dx);
        BlockPos ground = new BlockPos((int) Math.floor(current.x), (int) Math.floor(current.y - 0.05), (int) Math.floor(current.z));
        if (client.world.getBlockState(ground).isAir()) {
            ground = new BlockPos((int) Math.floor(current.x), (int) Math.floor(current.y - 1.0), (int) Math.floor(current.z));
        }
        FOOTPRINTS.addLast(new Footprint(current.x, ground.getY() + 1.025, current.z, yaw,
                client.world.getTime()));
        while (FOOTPRINTS.size() > 90) FOOTPRINTS.removeFirst();
        lastStep = current;
        lastStepTick = client.world.getTime();
    }

    private static void render(WorldRenderContext context) {
        if (!active() || context.world() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || context.matrixStack() == null || context.consumers() == null) return;

        Module module = ambience();
        int density = (int) module.getNumber("snowdensity", 2);
        boolean footprints = module.getBoolean("footprints", true);
        int snowColor = 0xFFE8F5FF;
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        context.matrixStack().translate(-camera.x, -camera.y, -camera.z);

        drawSnowfall(context, lines, density, snowColor);
        if (footprints) drawFootprints(context, lines, client, snowColor);

        context.matrixStack().pop();
    }

    private static void drawSnowfall(WorldRenderContext context, VertexConsumer lines,
                                     int density, int color) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;
        double time = context.world().getTime() + context.tickDelta();
        int count = 36 + density * 28;
        double centerX = player.getX();
        double centerY = player.getY();
        double centerZ = player.getZ();

        for (int i = 0; i < count; i++) {
            double seed = i * 127.1 + 311.7;
            double baseX = fract(Math.sin(seed) * 43758.5453) * 24.0 - 12.0;
            double baseZ = fract(Math.sin(seed + 19.19) * 24634.6345) * 24.0 - 12.0;
            double fallSpeed = 0.035 + (i % 7) * 0.009;
            double height = 4.0 + fract(Math.sin(seed + 5.0) * 12515.873) * 12.0;
            double yOffset = positiveMod(height - time * fallSpeed, 16.0);
            double sway = Math.sin(time * 0.045 + i * 1.7) * 0.42;
            double x = centerX + baseX + sway;
            double y = centerY + yOffset;
            double z = centerZ + baseZ + Math.cos(time * 0.035 + i) * 0.32;
            double size = 0.035 + (i % 4) * 0.012;
            Render3D.line(context.matrixStack(), lines,
                    x - size, y, z, x + size, y, z, color, 0.72F);
            Render3D.line(context.matrixStack(), lines,
                    x, y - size, z, x, y + size, z, color, 0.72F);
        }
    }

    private static void drawFootprints(WorldRenderContext context, VertexConsumer lines,
                                       MinecraftClient client, int color) {
        long now = context.world().getTime();
        Iterator<Footprint> iterator = FOOTPRINTS.iterator();
        while (iterator.hasNext()) {
            Footprint mark = iterator.next();
            long age = now - mark.tick;
            if (age > 240L) {
                iterator.remove();
                continue;
            }

            float alpha = Math.max(0.08F, 0.52F * (1.0F - age / 240.0F));
            double sideX = -Math.sin(mark.yaw) * 0.095;
            double sideZ = Math.cos(mark.yaw) * 0.095;
            double forwardX = Math.cos(mark.yaw) * 0.13;
            double forwardZ = Math.sin(mark.yaw) * 0.13;
            drawFoot(lines, context, mark, sideX, sideZ, forwardX, forwardZ, color, alpha, -0.10);
            drawFoot(lines, context, mark, sideX, sideZ, forwardX, forwardZ, color, alpha, 0.10);
        }
    }

    private static void drawFoot(VertexConsumer lines, WorldRenderContext context,
                                 Footprint mark, double sideX, double sideZ,
                                 double forwardX, double forwardZ, int color,
                                 float alpha, double side) {
        double cx = mark.x + sideX * (side < 0 ? -1 : 1);
        double cz = mark.z + sideZ * (side < 0 ? -1 : 1);
        double backX = cx - forwardX * 0.58;
        double backZ = cz - forwardZ * 0.58;
        double frontX = cx + forwardX * 0.58;
        double frontZ = cz + forwardZ * 0.58;
        Render3D.line(context.matrixStack(), lines, backX - sideX * 0.45, mark.y, backZ - sideZ * 0.45,
                frontX - sideX * 0.45, mark.y, frontZ - sideZ * 0.45, color, alpha);
        Render3D.line(context.matrixStack(), lines, frontX - sideX * 0.45, mark.y, frontZ - sideZ * 0.45,
                frontX + sideX * 0.45, mark.y, frontZ + sideZ * 0.45, color, alpha);
        Render3D.line(context.matrixStack(), lines, frontX + sideX * 0.45, mark.y, frontZ + sideZ * 0.45,
                backX + sideX * 0.45, mark.y, backZ + sideZ * 0.45, color, alpha);
        Render3D.line(context.matrixStack(), lines, backX + sideX * 0.45, mark.y, backZ + sideZ * 0.45,
                backX - sideX * 0.45, mark.y, backZ - sideZ * 0.45, color, alpha);
    }

    private static double fract(double value) {
        return value - Math.floor(value);
    }

    private static double positiveMod(double value, double mod) {
        return ((value % mod) + mod) % mod;
    }

    private static final class Footprint {
        final double x;
        final double y;
        final double z;
        final double yaw;
        final long tick;

        Footprint(double x, double y, double z, double yaw, long tick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.tick = tick;
        }
    }
}
