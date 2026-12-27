package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;

/**
 * Performance/UI refactor: centralizes HUD colors and dimensions instead of
 * rebuilding slightly different palettes in every HUD renderer.
 */
public final class Theme {
    public static final int BG = 0xC80E0F13;
    public static final int PANEL = 0xF215161C;
    public static final int TEXT = 0xFFE8EAF0;
    public static final int TEXT_DIM = 0xFF8A8F9E;
    public static final int RADIUS = 7;
    public static final int PAD = 6;
    public static final int GAP = 4;
    public static final int SPACE_8 = 8;
    public static final int SPACE_12 = 12;

    private Theme() {}

    public static int accent(String moduleId) {
        Module module = ModuleManager.get(moduleId);
        return Palette.forModule(module);
    }

    public static int alpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 255) << 24);
    }

    public static int multiplyAlpha(int color, float multiplier) {
        int alpha = (color >>> 24) & 255;
        return alpha(color, Math.max(0, Math.min(255, Math.round(alpha * multiplier))));
    }

    public static int mix(int a, int b, float amount) {
        float t = Math.max(0.0F, Math.min(1.0F, amount));
        int aa = lerp(a >>> 24, b >>> 24, t);
        int r = lerp((a >>> 16) & 255, (b >>> 16) & 255, t);
        int g = lerp((a >>> 8) & 255, (b >>> 8) & 255, t);
        int bl = lerp(a & 255, b & 255, t);
        return (aa << 24) | (r << 16) | (g << 8) | bl;
    }

    private static int lerp(int a, int b, float t) {
        return Math.max(0, Math.min(255, Math.round(a + (b - a) * t)));
    }

    public static int health(float health, float maxHealth) {
        float ratio = maxHealth <= 0.0F ? 0.0F
                : Math.max(0.0F, Math.min(1.0F, health / maxHealth));
        return ratio >= 0.5F
                ? mix(0xFFFFC247, 0xFF55D68B, (ratio - 0.5F) * 2.0F)
                : mix(0xFFFF555F, 0xFFFFC247, ratio * 2.0F);
    }

    public static int ping(int value) {
        return value < 80 ? 0xFF55D68B : value < 150 ? 0xFFFFC247 : 0xFFFF626B;
    }
}