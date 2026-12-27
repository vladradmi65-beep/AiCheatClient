package dev.aicheatclient.render;

import net.minecraft.client.util.math.MatrixStack;

import java.util.Random;

/**
 * Lightweight decorative snow for client screens.
 * The effect is local-only and does not modify the world.
 */
public final class SnowEngine {
    private static final int CAPACITY = 150;
    private static final Flake[] FLAKES = new Flake[CAPACITY];
    private static final Random RANDOM = new Random(0x51A0F00DL);
    private static int count = CAPACITY;
    private static float speed = 1.0F;
    private static float wind = 0.35F;
    private static long lastFrame = -1L;

    static {
        for (int i = 0; i < CAPACITY; i++) {
            FLAKES[i] = new Flake();
            FLAKES[i].x = RANDOM.nextFloat();
            FLAKES[i].y = RANDOM.nextFloat();
            FLAKES[i].z = 0.15F + RANDOM.nextFloat() * 0.85F;
            FLAKES[i].phase = RANDOM.nextFloat() * (float) (Math.PI * 2.0);
            FLAKES[i].rotation = RANDOM.nextFloat() * 360.0F;
        }
    }

    private SnowEngine() { }

    public static void configure(int amount, float fallSpeed, float windStrength) {
        count = Math.max(0, Math.min(CAPACITY, amount));
        speed = Math.max(0.1F, Math.min(4.0F, fallSpeed));
        wind = Math.max(-2.0F, Math.min(2.0F, windStrength));
    }

    public static void render(MatrixStack matrices, int width, int height, float tickDelta) {
        if (width <= 0 || height <= 0 || count == 0) return;
        long now = System.currentTimeMillis();
        float frame = lastFrame < 0L ? 1.0F : Math.min(2.5F, (now - lastFrame) / 16.6667F);
        lastFrame = now;
        float dt = Math.max(0.25F, frame) * (0.75F + tickDelta * 0.25F);

        for (int i = 0; i < count; i++) {
            Flake flake = FLAKES[i];
            float depth = 0.35F + flake.z * 0.65F;
            float size = 1.0F + flake.z * 2.4F;
            flake.phase += 0.025F * dt;
            flake.rotation += (0.8F + flake.z * 1.6F) * dt;
            flake.x += (wind * 0.00045F * depth
                    + (float) Math.sin(flake.phase) * 0.00022F) * dt;
            flake.y += (0.0011F + speed * 0.0010F * depth) * dt;

            if (flake.y > 1.02F || flake.x < -0.04F || flake.x > 1.04F) {
                flake.x = RANDOM.nextFloat();
                flake.y = -0.02F - RANDOM.nextFloat() * 0.08F;
                flake.z = 0.15F + RANDOM.nextFloat() * 0.85F;
            }

            int x = Math.round(flake.x * width
                    + (float) Math.sin(flake.phase) * (1.0F + flake.z * 2.0F));
            int y = Math.round(flake.y * height);
            int alpha = Math.max(55, Math.min(210, Math.round(75.0F + flake.z * 135.0F)));
            int color = (alpha << 24) | 0x00EAF4FF;
            int arm = Math.max(1, Math.round(size));
            matrices.push();
            matrices.translate(x, y, 0.0);
            matrices.multiply(net.minecraft.util.math.Quaternion.fromEulerXyz(
                    0.0F, 0.0F, flake.rotation * 0.017453292F));
            net.minecraft.client.gui.DrawableHelper.fill(matrices,
                    -arm, 0, arm + 1, 1, color);
            net.minecraft.client.gui.DrawableHelper.fill(matrices,
                    0, -arm, 1, arm + 1, color);
            matrices.pop();
        }
    }

    private static final class Flake {
        float x;
        float y;
        float z;
        float phase;
        float rotation;
    }
}
