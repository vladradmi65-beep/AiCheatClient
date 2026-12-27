package dev.aicheatclient.render;

import net.minecraft.client.util.math.MatrixStack;

/**
 * Performance/UI refactor: a single shared panel replaces repeated bespoke HUD
 * backgrounds and centralizes shadow, surface and accent rendering.
 */
public final class HudPanel {
    private HudPanel() {}

    public static void draw(MatrixStack matrices, int x, int y, int width, int height, int accent) {
        draw(matrices, x, y, width, height, accent, 1.0F);
    }

    public static void draw(MatrixStack matrices, int x, int y, int width, int height) {
        draw(matrices, x, y, width, height, Theme.accent("watermark"), 1.0F);
    }

    public static void draw(MatrixStack matrices, int x, int y, int width, int height,
                            int accent, float opacity) {
        if (width <= 0 || height <= 0 || opacity <= 0.0F) return;
        Render2D.roundRect(matrices, x - 3, y - 1, width + 6, height + 4,
                Theme.RADIUS + 2, Theme.multiplyAlpha(0xFF000000, 0.06F * opacity));
        Render2D.roundRect(matrices, x - 2, y - 2, width + 4, height + 4,
                Theme.RADIUS + 1, Theme.multiplyAlpha(0xFF000000, 0.10F * opacity));
        Render2D.roundRect(matrices, x - 1, y - 1, width + 2, height + 2,
                Theme.RADIUS + 1, Theme.multiplyAlpha(0xFF000000, 0.16F * opacity));
        Render2D.roundRect(matrices, x, y, width, height, Theme.RADIUS,
                Theme.multiplyAlpha(Theme.BG, opacity));
        Render2D.roundRect(matrices, x, y, 2, height, 1,
                Theme.multiplyAlpha(accent, opacity));
    }
}