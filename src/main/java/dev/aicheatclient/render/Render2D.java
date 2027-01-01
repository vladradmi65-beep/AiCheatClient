package dev.aicheatclient.render;

import net.minecraft.client.MinecraftClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.font.TextRenderer;

public final class Render2D {
    private Render2D() { }

    public static void rect(MatrixStack matrices, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        var matrix = matrices.peek().getPositionMatrix();
        buffer.vertex(matrix, x, y, 0.0f).color(color);
        buffer.vertex(matrix, x, y + height, 0.0f).color(color);
        buffer.vertex(matrix, x + width, y + height, 0.0f).color(color);
        buffer.vertex(matrix, x + width, y, 0.0f).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    /** Отступ строки от края для скруглённого угла. */
    private static int inset(int row, int height, int radius) {
        int edge = Math.min(row, height - 1 - row);
        if (edge >= radius) return 0;
        double dy = radius - edge - 0.5;
        return radius - (int) Math.round(Math.sqrt(radius * radius - dy * dy));
    }

    public static void roundRect(MatrixStack matrices, int x, int y, int width, int height,
                                 int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < r; row++) {
            int in = inset(row, height, r);
            rect(matrices, x + in, y + row, width - in * 2, 1, color);
            rect(matrices, x + in, y + height - 1 - row, width - in * 2, 1, color);
        }
        rect(matrices, x, y + r, width, height - r * 2, color);
    }

    public static void roundOutline(MatrixStack matrices, int x, int y, int width, int height,
                                    int radius, int color) {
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

    /** Лёгкая стеклянная панель без блюра: дёшево и читаемо. */
    public static void glassPanel(MatrixStack matrices, int x, int y, int width, int height, int accent) {
        if (width <= 0 || height <= 0) return;
        roundRect(matrices, x + 1, y + 2, width, height, 5, 0x40000000);
        roundRect(matrices, x, y, width, height, 5, 0xD00E1220);
        roundOutline(matrices, x, y, width, height, 5, 0x30FFFFFF);
        if (width > 8 && height > 10) {
            roundRect(matrices, x + 2, y + 4, 2, height - 8, 1, accent);
        }
    }

    public static void text(MatrixStack matrices, String value, int x, int y, int color) {
        MinecraftClient client = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate consumers = client.getBufferBuilders().getEntityVertexConsumers();
        client.textRenderer.draw(Text.literal(value), (float) x, (float) y, color, true,
                matrices.peek().getPositionMatrix(), consumers, TextRenderer.TextLayerType.NORMAL,
                0, 0xF000F0);
        consumers.draw();
    }

    public static void centeredText(MatrixStack matrices, String value, int centerX, int y, int color) {
        int x = centerX - MinecraftClient.getInstance().textRenderer.getWidth(value) / 2;
        text(matrices, value, x, y, color);
    }
}
