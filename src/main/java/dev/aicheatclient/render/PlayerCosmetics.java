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
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Cosmetic-only local player effects. No entity targeting or gameplay automation. */
public final class PlayerCosmetics {
    private static final Deque<TrailPoint> TRAIL = new ArrayDeque<>();
    private static final List<Spark> SPARKS = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static ClientWorld activeWorld;
    private static Vec3d jumpOrigin;
    private static long jumpStarted;
    private static boolean wasOnGround;
    private static float previousHealth = -1.0F;
    private static long lastTrailTick = Long.MIN_VALUE;

    private PlayerCosmetics() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PlayerCosmetics::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(PlayerCosmetics::render);
    }

    private static Module module(String id) {
        return ModuleManager.get(id);
    }

    private static boolean enabled(String id) {
        Module value = module(id);
        return value != null && value.isImplemented() && value.isEnabled();
    }

    private static void tick(MinecraftClient client) {
        if (client.world != activeWorld) {
            activeWorld = client.world;
            clear();
        }
        ClientPlayerEntity player = client.player;
        if (client.world == null || player == null) {
            previousHealth = -1.0F;
            wasOnGround = false;
            return;
        }

        long now = client.world.getTime();
        if (enabled("jumpcircles")) {
            if (wasOnGround && !player.isOnGround()) {
                jumpOrigin = player.getPos();
                jumpStarted = now;
            }
            if (jumpOrigin != null) {
                Module jump = module("jumpcircles");
                long lifetime = Math.max(1L, Math.round(jump.getNumber("lifetime", 0.8D) * 20.0D));
                if (now - jumpStarted > lifetime) jumpOrigin = null;
            }
        } else {
            jumpOrigin = null;
        }
        wasOnGround = player.isOnGround();

        if (enabled("playertrails")) {
            Module trails = module("playertrails");
            int limit = (int) trails.getNumber("length", 18);
            if (now != lastTrailTick) {
                Vec3d position = player.getPos().add(0.0D, 0.08D, 0.0D);
                TrailPoint last = TRAIL.peekLast();
                if (last == null || last.position.squaredDistanceTo(position) > 0.018D) {
                    TRAIL.addLast(new TrailPoint(position, now));
                }
                lastTrailTick = now;
            }
            while (TRAIL.size() > limit) TRAIL.removeFirst();
        } else {
            TRAIL.clear();
        }

        if (enabled("hitparticles")) {
            float health = player.getHealth() + player.getAbsorptionAmount();
            if (previousHealth >= 0.0F && health < previousHealth - 0.01F) {
                spawnDamageSparks(player, (int) module("hitparticles").getNumber("amount", 8), now);
            }
            previousHealth = health;
        } else {
            previousHealth = player.getHealth() + player.getAbsorptionAmount();
            SPARKS.clear();
        }

        Iterator<Spark> iterator = SPARKS.iterator();
        while (iterator.hasNext()) {
            Spark spark = iterator.next();
            spark.position = spark.position.add(spark.velocity);
            spark.velocity = spark.velocity.multiply(0.94D).add(0.0D, -0.004D, 0.0D);
            spark.age++;
            if (spark.age > 18) iterator.remove();
        }

        while (!TRAIL.isEmpty() && now - TRAIL.peekFirst().tick > 60L) TRAIL.removeFirst();
    }

    private static void spawnDamageSparks(ClientPlayerEntity player, int amount, long tick) {
        for (int i = 0; i < amount; i++) {
            double angle = RANDOM.nextDouble() * Math.PI * 2.0D;
            double speed = 0.025D + RANDOM.nextDouble() * 0.045D;
            Vec3d velocity = new Vec3d(Math.cos(angle) * speed,
                    0.025D + RANDOM.nextDouble() * 0.055D,
                    Math.sin(angle) * speed);
            Vec3d position = player.getPos().add(
                    (RANDOM.nextDouble() - 0.5D) * 0.55D,
                    0.35D + RANDOM.nextDouble() * 1.0D,
                    (RANDOM.nextDouble() - 0.5D) * 0.55D);
            SPARKS.add(new Spark(position, velocity));
        }
        while (SPARKS.size() > 48) SPARKS.remove(0);
    }

    private static void render(WorldRenderContext context) {
        if (context.world() == null || context.matrixStack() == null || context.consumers() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (!enabled("jumpcircles") && !enabled("playertrails") && !enabled("hitparticles")) return;

        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        VertexConsumer ribbons = consumers.getBuffer(RenderLayer.getDebugQuads());
        long now = context.world().getTime();
        double partial = context.tickDelta();

        context.matrixStack().push();
        try {
            context.matrixStack().translate(-camera.x, -camera.y, -camera.z);
            if (enabled("jumpcircles") && jumpOrigin != null) {
                Module jump = module("jumpcircles");
                long lifetime = Math.max(1L, Math.round(jump.getNumber("lifetime", 0.8D) * 20.0D));
                double progress = Math.max(0.0D, Math.min(1.0D,
                        (now + partial - jumpStarted) / (double) lifetime));
                double radius = jump.getNumber("radius", 1.2D) * progress;
                float alpha = (float) ((1.0D - progress) * 0.85D);
                int jumpColor = Palette.forModule(jump);
                Render3D.circle(context.matrixStack(), lines, jumpOrigin.x,
                        jumpOrigin.y + 0.035D, jumpOrigin.z, radius,
                        jumpColor, alpha, now * 0.025D, 64);
                Render3D.circle(context.matrixStack(), lines, jumpOrigin.x,
                        jumpOrigin.y + 0.035D, jumpOrigin.z, Math.max(0.0D, radius - 0.018D),
                        jumpColor, alpha * 0.72F, now * 0.025D, 64);
                Render3D.circle(context.matrixStack(), lines, jumpOrigin.x,
                        jumpOrigin.y + 0.035D, jumpOrigin.z, radius + 0.018D,
                        jumpColor, alpha * 0.42F, now * 0.025D, 64);
            }

            if (enabled("playertrails") && TRAIL.size() > 1) {
                Module trails = module("playertrails");
                int index = 0;
                int total = TRAIL.size();
                TrailPoint previous = null;
                int trailColor = Palette.forModule(trails);
                for (TrailPoint point : TRAIL) {
                    if (previous != null) {
                        double age = index / (double) Math.max(1, total - 1);
                        float alpha = (float) (0.035D + 0.34D * age);
                        double width = 0.045D + 0.17D * age;
                        drawRibbon(ribbons, context.matrixStack().peek().getPositionMatrix(),
                                previous.position, point.position, width, trailColor, alpha);
                        Render3D.line(context.matrixStack(), lines,
                                previous.position.x, previous.position.y + 0.008D, previous.position.z,
                                point.position.x, point.position.y + 0.008D, point.position.z,
                                trailColor, alpha * 0.72F);
                    }
                    previous = point;
                    index++;
                }
            }

            if (enabled("hitparticles")) {
                int color = Palette.forModule(module("hitparticles"));
                for (Spark spark : SPARKS) {
                    float alpha = Math.max(0.0F, 1.0F - spark.age / 18.0F);
                    double size = 0.025D + alpha * 0.025D;
                    Render3D.line(context.matrixStack(), lines,
                            spark.position.x - size, spark.position.y, spark.position.z,
                            spark.position.x + size, spark.position.y, spark.position.z, color, alpha);
                    Render3D.line(context.matrixStack(), lines,
                            spark.position.x, spark.position.y - size, spark.position.z,
                            spark.position.x, spark.position.y + size, spark.position.z, color, alpha);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }

    private static void drawRibbon(VertexConsumer vertices, net.minecraft.util.math.Matrix4f matrix,
                                   Vec3d from, Vec3d to, double width, int color, float alpha) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-5D) return;
        double px = -dz / length * width;
        double pz = dx / length * width;
        float red = Palette.red(color);
        float green = Palette.green(color);
        float blue = Palette.blue(color);
        vertices.vertex(matrix, (float) (from.x + px), (float) from.y, (float) (from.z + pz))
                .color(red, green, blue, alpha).next();
        vertices.vertex(matrix, (float) (from.x - px), (float) from.y, (float) (from.z - pz))
                .color(red, green, blue, alpha).next();
        vertices.vertex(matrix, (float) (to.x - px), (float) to.y, (float) (to.z - pz))
                .color(red, green, blue, alpha).next();
        vertices.vertex(matrix, (float) (to.x + px), (float) to.y, (float) (to.z + pz))
                .color(red, green, blue, alpha).next();
    }

    private static void clear() {
        TRAIL.clear();
        SPARKS.clear();
        jumpOrigin = null;
        previousHealth = -1.0F;
        wasOnGround = false;
        lastTrailTick = Long.MIN_VALUE;
    }

    private static final class TrailPoint {
        final Vec3d position;
        final long tick;
        TrailPoint(Vec3d position, long tick) {
            this.position = position;
            this.tick = tick;
        }
    }

    private static final class Spark {
        Vec3d position;
        Vec3d velocity;
        int age;
        Spark(Vec3d position, Vec3d velocity) {
            this.position = position;
            this.velocity = velocity;
        }
    }
}
