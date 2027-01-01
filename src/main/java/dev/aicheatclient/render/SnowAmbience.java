package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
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
 * Не меняет блоки, погоду сервера или сетевое состояние.
 */
public final class SnowAmbience {
    private static final int MAX_FOOTPRINTS = 90;
    private static final long FOOTPRINT_LIFETIME = 240L;
    private static final Deque<Footprint> FOOTPRINTS = new ArrayDeque<>(MAX_FOOTPRINTS);

    private static Vec3d lastStep;
    private static long lastStepTick = Long.MIN_VALUE;
    private static ClientWorld lastWorld;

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

    private static void clearState() {
        FOOTPRINTS.clear();
        lastStep = null;
        lastStepTick = Long.MIN_VALUE;
    }

    private static void tick(MinecraftClient client) {
        if (!active() || client.player == null || client.world == null) {
            clearState();
            lastWorld = null;
            return;
        }

        if (lastWorld != client.world) {
            clearState();
            lastWorld = client.world;
        }

        PlayerEntity player = client.player;
        if (!player.isOnGround()) {
            lastStep = null;
            return;
        }

        Vec3d current = player.getPos();
        if (lastStep == null) {
            lastStep = current;
            return;
        }

        double dx = current.x - lastStep.x;
        double dz = current.z - lastStep.z;
        long worldTick = client.world.getTime();
        if (dx * dx + dz * dz < 0.30D || worldTick == lastStepTick) return;

        double yaw = Math.atan2(dz, dx);
        BlockPos ground = new BlockPos(
                (int) Math.floor(current.x),
                (int) Math.floor(current.y - 0.05D),
                (int) Math.floor(current.z));
        if (client.world.getBlockState(ground).isAir()) {
            ground = new BlockPos(
                    (int) Math.floor(current.x),
                    (int) Math.floor(current.y - 1.0D),
                    (int) Math.floor(current.z));
        }

        FOOTPRINTS.addLast(new Footprint(current.x, ground.getY() + 1.025D,
                current.z, yaw, worldTick));
        while (FOOTPRINTS.size() > MAX_FOOTPRINTS) FOOTPRINTS.removeFirst();
        lastStep = current;
        lastStepTick = worldTick;
    }

    private static void render(WorldRenderContext context) {
        if (!active() || context.world() == null || context.matrixStack() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.consumers() == null
                || context.camera() == null) return;

        Module module = ambience();
        int density = (int) Math.max(10.0D, Math.min(100.0D,
                module.getNumber("snowdensity", 58.0D)));
        boolean footprints = module.getBoolean("footprints", true);
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            context.matrixStack().translate(-camera.x, -camera.y, -camera.z);
            drawSnowfall(context, lines, density, 0xFFE8F5FF);
            if (footprints) drawFootprints(context, lines, 0xFFE8F5FF);
        } finally {
            context.matrixStack().pop();
        }
    }

    private static void drawSnowfall(WorldRenderContext context, VertexConsumer lines,
                                     int density, int color) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;

        // Density is a percentage. Particle count is bounded to keep render cost predictable.
        int count = Math.max(20, Math.min(140, 18 + Math.round(density * 1.2F)));
        double time = context.world().getTime() + context.tickCounter().getTickDelta(false);
        double centerX = player.getX();
        double centerY = player.getY();
        double centerZ = player.getZ();

        for (int i = 0; i < count; i++) {
            double seed = i * 127.1D + 311.7D;
            double depth = 0.20D + fract(Math.sin(seed + 7.31D) * 43758.5453D) * 0.80D;

            double baseX = fract(Math.sin(seed) * 43758.5453D) * 24.0D - 12.0D;
            double baseZ = fract(Math.sin(seed + 19.19D) * 24634.6345D) * 24.0D - 12.0D;
            double fallSpeed = 0.012D + depth * 0.030D;
            double height = 3.0D + fract(Math.sin(seed + 5.0D) * 12515.873D) * 13.0D;
            double yOffset = positiveMod(height - time * fallSpeed, 16.0D);

            // Slow lateral drift plus a gentle depth-scaled gust.
            double wind = Math.sin(time * 0.018D + i * 0.71D) * (0.25D + depth * 0.70D);
            double xSway = Math.sin(time * (0.025D + depth * 0.012D) + i * 1.7D)
                    * (0.18D + depth * 0.36D);
            double zSway = Math.cos(time * 0.021D + i * 1.13D) * (0.10D + depth * 0.25D);

            double x = centerX + baseX + wind + xSway;
            double y = centerY + yOffset;
            double z = centerZ + baseZ + zSway;
            double size = 0.012D + depth * 0.035D;
            float alpha = (float) Math.max(0.22D, Math.min(0.96D, 0.18D + depth * 0.78D));

            Render3D.line(context.matrixStack(), lines,
                    x - size, y, z, x + size, y, z, color, alpha);
            Render3D.line(context.matrixStack(), lines,
                    x, y - size, z, x, y + size, z, color, alpha);
        }
    }

    private static void drawFootprints(WorldRenderContext context, VertexConsumer lines, int color) {
        long now = context.world().getTime();
        Iterator<Footprint> iterator = FOOTPRINTS.iterator();
        while (iterator.hasNext()) {
            Footprint mark = iterator.next();
            long age = now - mark.tick;
            if (age < 0L || age > FOOTPRINT_LIFETIME) {
                iterator.remove();
                continue;
            }

            float alpha = Math.max(0.0F, 0.48F * (1.0F - age / (float) FOOTPRINT_LIFETIME));
            double sideX = -Math.sin(mark.yaw) * 0.095D;
            double sideZ = Math.cos(mark.yaw) * 0.095D;
            double forwardX = Math.cos(mark.yaw) * 0.13D;
            double forwardZ = Math.sin(mark.yaw) * 0.13D;
            drawFoot(lines, context, mark, sideX, sideZ, forwardX, forwardZ, color, alpha, -0.10D);
            drawFoot(lines, context, mark, sideX, sideZ, forwardX, forwardZ, color, alpha, 0.10D);
        }
    }

    private static void drawFoot(VertexConsumer lines, WorldRenderContext context,
                                 Footprint mark, double sideX, double sideZ,
                                 double forwardX, double forwardZ, int color,
                                 float alpha, double side) {
        double cx = mark.x + sideX * (side < 0.0D ? -1.0D : 1.0D);
        double cz = mark.z + sideZ * (side < 0.0D ? -1.0D : 1.0D);
        double backX = cx - forwardX * 0.58D;
        double backZ = cz - forwardZ * 0.58D;
        double frontX = cx + forwardX * 0.58D;
        double frontZ = cz + forwardZ * 0.58D;
        Render3D.line(context.matrixStack(), lines,
                backX - sideX * 0.45D, mark.y, backZ - sideZ * 0.45D,
                frontX - sideX * 0.45D, mark.y, frontZ - sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines,
                frontX - sideX * 0.45D, mark.y, frontZ - sideZ * 0.45D,
                frontX + sideX * 0.45D, mark.y, frontZ + sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines,
                frontX + sideX * 0.45D, mark.y, frontZ + sideZ * 0.45D,
                backX + sideX * 0.45D, mark.y, backZ + sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines,
                backX + sideX * 0.45D, mark.y, backZ + sideZ * 0.45D,
                backX - sideX * 0.45D, mark.y, backZ - sideZ * 0.45D, color, alpha);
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
