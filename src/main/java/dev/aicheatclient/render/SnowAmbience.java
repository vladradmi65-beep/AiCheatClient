package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Random;

/**
 * Client-only ambience particles and temporary footprints.
 * All geometry is depth-tested and the world is never modified.
 */
public final class SnowAmbience {
    private static final int PARTICLE_CAPACITY = 168;
    private static final Particle[] PARTICLES = new Particle[PARTICLE_CAPACITY];
    private static final Deque<Footprint> FOOTPRINTS = new ArrayDeque<>();
    private static final Random RANDOM = new Random(0xA1C0FFEE);
    private static ClientWorld activeWorld;
    private static Vec3d lastStep;
    private static long lastStepTick = Long.MIN_VALUE;

    static {
        for (int i = 0; i < PARTICLES.length; i++) PARTICLES[i] = new Particle(i);
    }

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
        if (client.world != activeWorld) {
            activeWorld = client.world;
            FOOTPRINTS.clear();
            lastStep = null;
            lastStepTick = Long.MIN_VALUE;
            for (Particle particle : PARTICLES) particle.visible = false;
        }

        if (!active() || client.player == null || client.world == null) {
            lastStep = null;
            for (Particle particle : PARTICLES) particle.visible = false;
            return;
        }

        Module module = ambience();
        int density = (int) module.getNumber("snowdensity", 2);
        int activeCount = Math.min(PARTICLE_CAPACITY, 72 + density * 24);
        ClientPlayerEntity player = client.player;
        double time = client.world.getTime();
        double wind = Math.sin(time * 0.018D) * 0.012D;

        for (int i = 0; i < PARTICLE_CAPACITY; i++) {
            Particle particle = PARTICLES[i];
            if (i >= activeCount) {
                particle.visible = false;
                continue;
            }
            if (!particle.visible) {
                respawn(particle, client, player);
                continue;
            }

            particle.x += wind + Math.sin(time * 0.045D + particle.phase) * 0.003D;
            particle.z += Math.cos(time * 0.035D + particle.phase) * 0.003D;
            particle.y -= particle.speed;
            BlockPos particlePos = new BlockPos(particle.x, particle.y, particle.z);
            if (particle.y < player.getY() - 1.5D
                    || particlePos.getSquaredDistance(player.getBlockPos()) > 24.0D * 24.0D
                    || !isOpenSky(client.world, particlePos)) {
                respawn(particle, client, player);
            }
        }

        updateFootprints(client, player, module.getBoolean("footprints", true));
        pruneFootprints(client.world.getTime());
    }

    private static void respawn(Particle particle, MinecraftClient client, ClientPlayerEntity player) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double radius = 9.0D + particle.layer * 6.0D;
            double x = player.getX() + (RANDOM.nextDouble() * 2.0D - 1.0D) * radius;
            double z = player.getZ() + (RANDOM.nextDouble() * 2.0D - 1.0D) * radius;
            double y = player.getY() + 2.0D + RANDOM.nextDouble() * (10.0D + particle.layer * 3.0D);
            BlockPos pos = new BlockPos(x, y, z);
            if (!isOpenSky(client.world, pos)) continue;

            particle.x = x;
            particle.y = y;
            particle.z = z;
            particle.depth = 0.20D + RANDOM.nextDouble() * 0.80D;
            particle.size = 0.014D + particle.depth * 0.032D;
            particle.speed = 0.018D + particle.depth * 0.034D;
            particle.phase = RANDOM.nextDouble() * Math.PI * 2.0D;
            particle.visible = true;
            return;
        }
        particle.visible = false;
    }

    private static boolean isOpenSky(ClientWorld world, BlockPos pos) {
        if (!world.isSkyVisible(pos)) return false;
        return world.getBlockState(pos).isAir() && world.getFluidState(pos).isEmpty();
    }

    private static void updateFootprints(MinecraftClient client, ClientPlayerEntity player,
                                         boolean enabled) {
        if (!enabled || !player.isOnGround()) {
            lastStep = player.getPos();
            return;
        }

        Vec3d current = player.getPos();
        if (lastStep == null) {
            lastStep = current;
            return;
        }

        double dx = current.x - lastStep.x;
        double dz = current.z - lastStep.z;
        if (dx * dx + dz * dz < 0.30D || client.world.getTime() == lastStepTick) return;

        BlockPos ground = new BlockPos(current.x, current.y - 0.05D, current.z);
        var state = client.world.getBlockState(ground);
        if (state.isAir() || !state.getFluidState().isEmpty()
                || !state.isSolidBlock(client.world, ground)) {
            ground = ground.down();
            state = client.world.getBlockState(ground);
        }

        if (!state.isAir() && state.getFluidState().isEmpty()
                && state.isSolidBlock(client.world, ground)) {
            VoxelShape shape = state.getCollisionShape(client.world, ground);
            double top = shape.isEmpty() ? 1.0D : shape.getMax(Direction.Axis.Y);
            double yaw = Math.atan2(dz, dx);
            FOOTPRINTS.addLast(new Footprint(current.x, ground.getY() + top + 0.012D,
                    current.z, yaw, client.world.getTime()));
            while (FOOTPRINTS.size() > 90) FOOTPRINTS.removeFirst();
        }

        lastStep = current;
        lastStepTick = client.world.getTime();
    }

    private static void pruneFootprints(long now) {
        while (!FOOTPRINTS.isEmpty() && now - FOOTPRINTS.peekFirst().tick > 240L) {
            FOOTPRINTS.removeFirst();
        }
    }

    private static void render(WorldRenderContext context) {
        if (!active() || context.world() == null || context.matrixStack() == null
                || context.consumers() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Module module = ambience();
        int density = (int) module.getNumber("snowdensity", 2);
        int activeCount = Math.min(PARTICLE_CAPACITY, 72 + density * 24);
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            context.matrixStack().translate(-camera.x, -camera.y, -camera.z);
            drawSnowfall(context, activeCount);
            if (module.getBoolean("footprints", true)) drawFootprints(context, lines);
        } finally {
            context.matrixStack().pop();
        }
    }

    /**
     * Draws all world snowflakes in one reusable POSITION_COLOR quad batch.
     * Particle depth controls size, fall speed (during tick), wind response and alpha.
     */
    private static void drawSnowfall(WorldRenderContext context, int count) {
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        long worldTime = context.world().getTime();
        double tickDelta = context.tickDelta();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < count; i++) {
            Particle particle = PARTICLES[i];
            if (!particle.visible) continue;
            double depth = 0.20D + particle.depth * 0.80D;
            double y = particle.y - particle.speed * tickDelta;
            double sway = Math.sin((worldTime + tickDelta) * 0.045D + particle.phase) * 0.025D * depth;
            double half = particle.size * (0.55D + depth * 0.85D);
            float alpha = (float) (0.12D + depth * 0.62D);
            float red = 0.91F, green = 0.96F, blue = 1.0F;

            // Two slim crossed quads form a small snow crystal in the vertical plane.
            putQuad(buffer, matrix, particle.x + sway - half, y - half * 0.10D, particle.z,
                    particle.x + sway + half, y + half * 0.10D, particle.z, red, green, blue, alpha);
            putQuad(buffer, matrix, particle.x + sway - half * 0.10D, y - half, particle.z,
                    particle.x + sway + half * 0.10D, y + half, particle.z, red, green, blue, alpha * 0.82F);
        }

        BufferRenderer.drawWithShader(buffer.end());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void putQuad(BufferBuilder buffer, Matrix4f matrix,
                                double x1, double y1, double z,
                                double x2, double y2, double ignoredZ,
                                float red, float green, float blue, float alpha) {
        buffer.vertex(matrix, (float) x1, (float) y1, (float) z).color(red, green, blue, alpha).next();
        buffer.vertex(matrix, (float) x1, (float) y2, (float) z).color(red, green, blue, alpha).next();
        buffer.vertex(matrix, (float) x2, (float) y2, (float) z).color(red, green, blue, alpha).next();
        buffer.vertex(matrix, (float) x2, (float) y1, (float) z).color(red, green, blue, alpha).next();
    }

    private static void drawFootprints(WorldRenderContext context, VertexConsumer lines) {
        long now = context.world().getTime();
        for (Footprint mark : FOOTPRINTS) {
            long age = now - mark.tick;
            float alpha = Math.max(0.0F, 0.48F * (1.0F - age / 240.0F));
            if (alpha <= 0.01F) continue;
            double sideX = -Math.sin(mark.yaw) * 0.095D;
            double sideZ = Math.cos(mark.yaw) * 0.095D;
            double forwardX = Math.cos(mark.yaw) * 0.13D;
            double forwardZ = Math.sin(mark.yaw) * 0.13D;
            drawFoot(context, lines, mark, sideX, sideZ, forwardX, forwardZ, alpha, -0.10D);
            drawFoot(context, lines, mark, sideX, sideZ, forwardX, forwardZ, alpha, 0.10D);
        }
    }

    private static void drawFoot(WorldRenderContext context, VertexConsumer lines,
                                 Footprint mark, double sideX, double sideZ,
                                 double forwardX, double forwardZ, float alpha, double side) {
        double sign = side < 0.0D ? -1.0D : 1.0D;
        double cx = mark.x + sideX * sign;
        double cz = mark.z + sideZ * sign;
        double backX = cx - forwardX * 0.58D;
        double backZ = cz - forwardZ * 0.58D;
        double frontX = cx + forwardX * 0.58D;
        double frontZ = cz + forwardZ * 0.58D;
        int color = 0xFFD9EEFF;
        Render3D.line(context.matrixStack(), lines, backX - sideX * 0.45D, mark.y,
                backZ - sideZ * 0.45D, frontX - sideX * 0.45D, mark.y,
                frontZ - sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines, frontX - sideX * 0.45D, mark.y,
                frontZ - sideZ * 0.45D, frontX + sideX * 0.45D, mark.y,
                frontZ + sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines, frontX + sideX * 0.45D, mark.y,
                frontZ + sideZ * 0.45D, backX + sideX * 0.45D, mark.y,
                backZ + sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines, backX + sideX * 0.45D, mark.y,
                backZ + sideZ * 0.45D, backX - sideX * 0.45D, mark.y,
                backZ - sideZ * 0.45D, color, alpha);
        Render3D.line(context.matrixStack(), lines, cx - forwardX * 0.20D, mark.y + 0.001D,
                cz - forwardZ * 0.20D, cx + forwardX * 0.20D, mark.y + 0.001D,
                cz + forwardZ * 0.20D, color, alpha * 0.55F);
    }

    private static final class Particle {
        final int layer;
        double x, y, z, size, speed, phase, depth;
        boolean visible;

        Particle(int index) {
            layer = index % 3;
        }
    }

    private static final class Footprint {
        final double x, y, z, yaw;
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
