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
     * Lightweight glass surface built from translucent layers.
     * No framebuffer blur: keeps the HUD readable and avoids extra render cost.
     */
    public static void glassPanel(MatrixStack matrices, int x, int y, int width, int height, int accent) {
        if (width <= 0 || height <= 0) return;

        // Soft drop shadow and deep tinted glass body.
        rect(matrices, x + 1, y + 2, width, height, 0x38000000);
        rect(matrices, x, y, width, height, 0xB90B1422);
        if (width > 4 && height > 4) {
            rect(matrices, x + 1, y + 1, width - 2, height - 2, 0x321B3048);
        }

        // Fine border, cool top reflection and a restrained accent rail.
        rect(matrices, x, y, width, 1, 0xAAB8DFFF);
        rect(matrices, x, y + 1, 1, Math.max(0, height - 2), 0x667FCBFF);
        rect(matrices, x + width - 1, y + 1, 1, Math.max(0, height - 2), 0x454F8FB8);
        if (height > 1 && width > 2) {
            rect(matrices, x + 1, y + height - 1, width - 2, 1, 0x554A7396);
        }
        if (width > 3 && height > 4) {
            rect(matrices, x + 2, y + 2, Math.max(1, width / 3), 1, 0x24FFFFFF);
            rect(matrices, x + 1, y + 2, 2, height - 4, accent);
        }
    }

    public static void text(MatrixStack matrices, String value, int x, int y, int color) {
        MinecraftClient.getInstance().textRenderer.drawWithShadow(matrices, value, (float) x, (float) y, color);
    }

    public static void centeredText(MatrixStack matrices, String value, int centerX, int y, int color) {
        int x = centerX - MinecraftClient.getInstance().textRenderer.getWidth(value) / 2;
        text(matrices, value, x, y, color);
    }
}
