package dev.aicheatclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.DrawableHelper;

public final class Render2D {
    private Render2D() {
    }

    public static void rect(MatrixStack matrices, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        DrawableHelper.fill(matrices, x, y, x + width, y + height, color);
    }

    public static void text(MatrixStack matrices, String value, int x, int y, int color) {
        MinecraftClient.getInstance().textRenderer.drawWithShadow(matrices, value, (float) x, (float) y, color);
    }

    public static void centeredText(MatrixStack matrices, String value, int centerX, int y, int color) {
        int x = centerX - MinecraftClient.getInstance().textRenderer.getWidth(value) / 2;
        text(matrices, value, x, y, color);
    }
}
