package dev.aicheatclient.hud;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.HudPanel;
import dev.aicheatclient.render.Palette;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import java.util.List;

/** Animated right-aligned list of active modules. */
public final class HudArrayList {
    private static final List<Module> MODULES = ModuleManager.getAll();
    private static final float[] PROGRESS = new float[MODULES.size()];
    private static long lastFrameNanos = -1L;
    private HudArrayList() { }

    public static void render(MatrixStack matrices, MinecraftClient client) {
        if (client.player == null) return;
        long now = System.nanoTime();
        float dt = lastFrameNanos < 0L ? 1.0F / 60.0F
                : Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        float easing = Math.min(1.0F, dt * 13.0F);
        int screenWidth = client.getWindow().getScaledWidth();
        int y = 30, shown = 0;
        for (int i = 0; i < MODULES.size(); i++) {
            Module module = MODULES.get(i);
            boolean active = module.isImplemented() && module.isEnabled()
                    && !"interface".equals(module.getId());
            PROGRESS[i] += ((active ? 1.0F : 0.0F) - PROGRESS[i]) * easing;
            float progress = PROGRESS[i];
            if (progress < 0.015F) continue;
            String name = module.getName();
            int width = client.textRenderer.getWidth(name) + 16;
            int x = screenWidth - width - 8 + Math.round((1.0F - progress) * (width + 14));
            int accent = Palette.forModule(module);
            int alpha = Math.max(0, Math.min(255, Math.round(220.0F * progress)));
            HudPanel.draw(matrices, x, y, width, 15, accent, progress);
            Render2D.horizontalGradient(matrices, x + 2, y + 1, Math.max(1, width - 3), 13,
                    Theme.alpha(accent, alpha), Theme.alpha(0xFF10131B, Math.round(alpha * 0.05F)));
            Render2D.text(matrices, name, x + 8, y + 4, Theme.alpha(Theme.TEXT, alpha));
            y += 17;
            if (++shown >= 18) break;
        }
    }
}
