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
        // Soft layered shadow, restrained glass surface and a thin luminous edge.
        Render2D.roundRect(matrices, x - 2, y + 3, width + 4, height + 3,
                Theme.RADIUS + 2, Theme.multiplyAlpha(0xFF000000, 0.12F * opacity));
        Render2D.roundRect(matrices, x - 1, y + 1, width + 2, height + 2,
                Theme.RADIUS + 1, Theme.multiplyAlpha(0xFF000000, 0.20F * opacity));
        Render2D.roundRect(matrices, x, y, width, height, Theme.RADIUS,
                Theme.multiplyAlpha(0xE80C1018, opacity));
        if (width > 8 && height > 8) {
            Render2D.roundRect(matrices, x + 1, y + 1, width - 2, 1, 1,
                    Theme.multiplyAlpha(0x30FFFFFF, opacity));
            Render2D.roundRect(matrices, x + 1, y + 4, 2, height - 8, 1,
                    Theme.multiplyAlpha(accent, opacity));
            Render2D.horizontalGradient(matrices, x + 6, y + 1, width - 12, 1,
                    Theme.multiplyAlpha(accent, 0.62F * opacity),
                    Theme.multiplyAlpha(0xFFFFFFFF, 0.0F));
            Render2D.roundOutline(matrices, x, y, width, height, Theme.RADIUS,
                    Theme.multiplyAlpha(0x45C7D8F0, opacity));
        }
    }
}