package dev.aicheatclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;

public final class Render2D {
    private Render2D() { }

    public static void rect(MatrixStack matrices, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        DrawableHelper.fill(matrices, x, y, x + width, y + height, color);
    }

    /**
     * Lightweight glass panel: translucent layered fill, subtle outline and top sheen.
     * Deliberately avoids framebuffer blur so it remains cheap and compatible.
     */
    public static void glassPanel(MatrixStack matrices, int x, int y, int width, int height, int accent) {
        if (width <= 0 || height <= 0) return;
        rect(matrices, x + 1, y + 2, width, height, 0x44000000);
        rect(matrices, x, y, width, height, 0xC9101826);
        rect(matrices, x + 1, y + 1, width - 2, 1, 0x40FFFFFF);
        rect(matrices, x, y, width, 1, 0x887FAED8);
        rect(matrices, x, y, 1, height, 0x667FCBFF);
        rect(matrices, x + width - 1, y + 1, 1, height - 1, 0x303D8ABF);
        rect(matrices, x + 1, y + height - 1, width - 2, 1, 0x553D6385);
        rect(matrices, x + 1, y + 2, 2, Math.max(0, height - 4), accent);
    }

    public static void text(MatrixStack matrices, String value, int x, int y, int color) {
        MinecraftClient.getInstance().textRenderer.drawWithShadow(matrices, value, (float) x, (float) y, color);
    }

    public static void centeredText(MatrixStack matrices, String value, int centerX, int y, int color) {
        int x = centerX - MinecraftClient.getInstance().textRenderer.getWidth(value) / 2;
        text(matrices, value, x, y, color);
    }
}
