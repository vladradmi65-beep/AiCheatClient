package dev.aicheatclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;

import java.util.Random;

/**
 * Performance refactor: fixed-capacity particles, nanosecond delta-time,
 * adaptive density and one POSITION_COLOR quad batch replace per-flake fill calls.
 */
public final class SnowEngine {
    private static final int CAPACITY = 150;
    private static final Flake[] FLAKES = new Flake[CAPACITY];
    private static final Random RANDOM = new Random(0x51A0F00DL);
    private static int count = CAPACITY;
    private static float speed = 1.0F;
    private static float wind = 0.35F;
    private static long lastFrameNanos = -1L;
    private static long fpsWindowStart = System.nanoTime();
    private static int fpsFrames;
    private static int estimatedFps = 60;

    static {
        for (int i = 0; i < CAPACITY; i++) {
            FLAKES[i] = new Flake();
            reset(FLAKES[i], true);
        }
    }

    private SnowEngine() {}

    public static void configure(int amount, float fallSpeed, float windStrength) {
        count = Math.max(0, Math.min(CAPACITY, amount));
        speed = Math.max(0.1F, Math.min(4.0F, fallSpeed));
        wind = Math.max(-2.0F, Math.min(2.0F, windStrength));
    }

    public static void render(MatrixStack matrices, int width, int height, float tickDelta) {
        if (width <= 0 || height <= 0 || count <= 0) return;
        long now = System.nanoTime();
        float dt = lastFrameNanos < 0L ? 1.0F / 60.0F
                : Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;

        int renderCount = count;
        fpsFrames++;
        if (now - fpsWindowStart >= 1_000_000_000L) {
            estimatedFps = Math.round(fpsFrames * 1_000_000_000.0F / (now - fpsWindowStart));
            fpsFrames = 0;
            fpsWindowStart = now;
        }
        if (estimatedFps < 60) renderCount = Math.max(1, count / 2);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < renderCount; i++) {
            Flake flake = FLAKES[i];
            float depth = 0.20F + flake.z * 0.80F;
            float size = 0.45F + depth * 2.35F;
            flake.phase += dt * (1.3F + flake.z * 1.4F);
            flake.x += (wind * 0.24F * depth + (float) Math.sin(flake.phase) * (0.035F + depth * 0.035F)) * dt;
            flake.y += (0.42F + speed * 0.82F * depth) * dt;
            if (flake.y > 1.04F || flake.x < -0.08F || flake.x > 1.08F) reset(flake, false);

            float sway = (float) Math.sin(flake.phase + flake.phaseOffset) * (1.0F + flake.z * 2.0F);
            float x = flake.x * width + sway;
            float y = flake.y * height;
            float arm = size;
            float alpha = Math.max(28, Math.min(220, Math.round(28.0F + depth * 192.0F))) / 255.0F;
            vertex(buffer, matrix, x - arm, y - arm, alpha);
            vertex(buffer, matrix, x - arm, y + arm, alpha);
            vertex(buffer, matrix, x + arm, y + arm, alpha);
            vertex(buffer, matrix, x + arm, y - arm, alpha);
        }

        BufferRenderer.drawWithShader(buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float alpha) {
        buffer.vertex(matrix, x, y, 0.0F).color(0.92F, 0.96F, 1.0F, alpha).next();
    }

    private static void reset(Flake flake, boolean initial) {
        flake.x = RANDOM.nextFloat();
        flake.y = initial ? RANDOM.nextFloat() : -0.02F - RANDOM.nextFloat() * 0.08F;
        flake.z = 0.20F + RANDOM.nextFloat() * 0.80F;
        flake.phase = RANDOM.nextFloat() * 6.2831855F;
        flake.phaseOffset = RANDOM.nextFloat() * 6.2831855F;
    }

    private static final class Flake {
        float x, y, z, phase, phaseOffset;
    }
}