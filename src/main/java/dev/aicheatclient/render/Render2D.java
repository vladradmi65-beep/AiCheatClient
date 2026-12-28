package dev.aicheatclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Shared crisp 2D primitives used by every HUD element. */
public final class Render2D {
    private static final Identifier TARGET_AVATAR = new Identifier("aicheatclient", "textures/gui/target-avatar.png");
    private static final Identifier CLIENT_MARK = new Identifier("aicheatclient", "textures/gui/client-mark.png");
    private static Identifier customAvatar;
    private static boolean avatarChecked;
    private static Identifier localAvatarTexture;
    private static boolean batching;
    private static boolean bufferOpen;
    private Render2D() { }

    /** Starts a HUD-only GPU batch. Primitive quads are submitted together until a text/texture boundary. */
    public static void beginBatch() {
        flushBatch();
        batching = true;
    }

    public static void endBatch() {
        flushBatch();
        batching = false;
    }

    public static void flushBatch() {
        if (!bufferOpen) return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Tessellator.getInstance().draw();
        bufferOpen = false;
    }

    private static void ensureBuffer() {
        if (bufferOpen) return;
        Tessellator.getInstance().getBuffer().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferOpen = true;
    }

    private static void vertex(MatrixStack matrices, float x, float y, int color) {
        float a = ((color >>> 24) & 255) / 255.0F;
        float red = ((color >>> 16) & 255) / 255.0F;
        float green = ((color >>> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        Tessellator.getInstance().getBuffer()
                .vertex(matrices.peek().getPositionMatrix(), x, y, 0.0F)
                .color(red, green, blue, a).next();
    }

    private static void quad(MatrixStack matrices, float x1, float y1, float x2, float y2,
                             int topLeft, int bottomLeft, int bottomRight, int topRight) {
        ensureBuffer();
        vertex(matrices, x1, y1, topLeft);
        vertex(matrices, x1, y2, bottomLeft);
        vertex(matrices, x2, y2, bottomRight);
        vertex(matrices, x2, y1, topRight);
    }

    public static void rect(MatrixStack matrices, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        if (!batching) {
            DrawableHelper.fill(matrices, x, y, x + width, y + height, color);
            return;
        }
        quad(matrices, x, y, x + width, y + height, color, color, color, color);
    }

    public static void verticalGradient(MatrixStack matrices, int x, int y, int width, int height, int top, int bottom) {
        if (width <= 0 || height <= 0) return;
        if (batching) {
            quad(matrices, x, y, x + width, y + height, top, bottom, bottom, top);
            return;
        }
        if (batching) {
            quad(matrices, x, y, x + width, y + height, top, bottom, bottom, top);
            return;
        }
        for (int row = 0; row < height; row++) {
            float t = height <= 1 ? 0.0F : row / (float) (height - 1);
            rect(matrices, x, y + row, width, 1, mix(top, bottom, t));
        }
    }

    public static void horizontalGradient(MatrixStack matrices, int x, int y, int width, int height, int left, int right) {
        if (width <= 0 || height <= 0) return;
        if (batching) {
            quad(matrices, x, y, x + width, y + height, left, left, right, right);
            return;
        }
        if (batching) {
            quad(matrices, x, y, x + width, y + height, left, left, right, right);
            return;
        }
        for (int column = 0; column < width; column++) {
            float t = width <= 1 ? 0.0F : column / (float) (width - 1);
            rect(matrices, x + column, y, 1, height, mix(left, right, t));
        }
    }

    private static int mix(int a, int b, float t) {
        int aa=(a>>>24)&255, ar=(a>>>16)&255, ag=(a>>>8)&255, ab=a&255;
        int ba=(b>>>24)&255, br=(b>>>16)&255, bg=(b>>>8)&255, bb=b&255;
        return (Math.round(aa+(ba-aa)*t)<<24) | (Math.round(ar+(br-ar)*t)<<16)
                | (Math.round(ag+(bg-ag)*t)<<8) | Math.round(ab+(bb-ab)*t);
    }

    private static int inset(int row, int height, int radius) {
        int edge = Math.min(row, height - 1 - row);
        if (edge >= radius) return 0;
        double dy = radius - edge - 0.5;
        return radius - (int) Math.round(Math.sqrt(radius * radius - dy * dy));
    }

    public static void roundRect(MatrixStack matrices, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < r; row++) {
            int in = inset(row, height, r);
            rect(matrices, x + in, y + row, width - in * 2, 1, color);
            rect(matrices, x + in, y + height - 1 - row, width - in * 2, 1, color);
        }
        rect(matrices, x, y + r, width, height - r * 2, color);
    }

    public static void roundOutline(MatrixStack matrices, int x, int y, int width, int height, int radius, int color) {
        if (width < 2 || height < 2) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < height; row++) {
            int in = inset(row, height, r);
            if (row == 0 || row == height - 1) {
                rect(matrices, x + in, y + row, width - in * 2, 1, color);
                continue;
            }
            int previous = inset(row < height / 2 ? row - 1 : row + 1, height, r);
            int run = Math.max(1, previous - in);
            rect(matrices, x + in, y + row, run, 1, color);
            rect(matrices, x + width - in - run, y + row, run, 1, color);
        }
    }

    /** Crisp dark glass; no blur or expensive post-processing. */
    public static void glassPanel(MatrixStack matrices, int x, int y, int width, int height, int accent) {
        if (width <= 0 || height <= 0) return;
        roundRect(matrices, x + 1, y + 3, width, height, 6, 0x50000000);
        roundRect(matrices, x, y, width, height, 6, 0xE50B1020);
        roundRect(matrices, x + 1, y + 1, width - 2, Math.max(1, height / 2), 5, 0x18FFFFFF);
        roundOutline(matrices, x, y, width, height, 6, 0x42FFFFFF);
        if (width > 8 && height > 10) {
            roundRect(matrices, x + 2, y + 5, 2, height - 10, 1, accent);
            horizontalGradient(matrices, x + 7, y + 1, Math.max(1, width - 14), 1,
                    (accent & 0x00FFFFFF) | 0xB0000000, 0x00FFFFFF);
        }
    }

    public static void progressBar(MatrixStack matrices, int x, int y, int width, int height,
                                   float progress, int background, int foreground) {
        if (width <= 0 || height <= 0) return;
        roundRect(matrices, x, y, width, height, height / 2, background);
        int filled = Math.max(0, Math.min(width, Math.round(width * progress)));
        if (filled > 0) roundRect(matrices, x, y, filled, height, height / 2, foreground);
        if (filled > 2 && height > 3) rect(matrices, x + 2, y + 1, Math.max(0, filled - 4), 1, 0x35FFFFFF);
    }

    public static void avatar(MatrixStack matrices, int x, int y, int size, int accent, float alpha) {
        flushBatch();
        flushBatch();
        MinecraftClient client = MinecraftClient.getInstance();
        if (!avatarChecked) {
            avatarChecked = true;
            Path file = FabricLoader.getInstance().getConfigDir()
                    .resolve("aicheatclient").resolve("target-avatar.png");
            if (Files.isRegularFile(file)) {
                try (InputStream input = Files.newInputStream(file)) {
                    NativeImage image = NativeImage.read(input);
                    if (image.getWidth() == image.getHeight()) {
                        localAvatarTexture = client.getTextureManager().registerDynamicTexture(
                                "aicheatclient-target-avatar", new NativeImageBackedTexture(image));
                    } else {
                        image.close();
                    }
                } catch (IOException ignored) {
                    localAvatarTexture = null;
                }
            }
        }
        client.getTextureManager().bindTexture(localAvatarTexture == null ? TARGET_AVATAR : localAvatarTexture);
        DrawableHelper.drawTexture(matrices, x, y, 0.0F, 0.0F, size, size, 64, 64);
        int a = Math.max(0, Math.min(255, Math.round(220.0F * alpha)));
        roundOutline(matrices, x - 1, y - 1, size + 2, size + 2, 5,
                (a << 24) | (accent & 0x00FFFFFF));
    }

    public static void mark(MatrixStack matrices, int x, int y, int size) {
        flushBatch();
        flushBatch();
        MinecraftClient.getInstance().getTextureManager().bindTexture(CLIENT_MARK);
        DrawableHelper.drawTexture(matrices, x, y, 0.0F, 0.0F, size, size, 64, 64);
    }

    public static void text(MatrixStack matrices, String value, int x, int y, int color) {
        flushBatch();
        flushBatch();
        MinecraftClient.getInstance().textRenderer.drawWithShadow(matrices, value, (float) x, (float) y, color);
    }

    public static void centeredText(MatrixStack matrices, String value, int centerX, int y, int color) {
        int x = centerX - MinecraftClient.getInstance().textRenderer.getWidth(value) / 2;
        text(matrices, value, x, y, color);
    }
}