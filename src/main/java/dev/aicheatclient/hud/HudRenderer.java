package dev.aicheatclient.hud;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

public final class HudRenderer {
    private static final int PANEL = 0xB9151B2B;
    private static final int ACCENT = 0xFF69B7FF;
    private static final int TEXT = 0xFFF4F7FF;

    private static long fpsWindowStart = System.nanoTime();
    private static int framesInWindow;
    private static int currentFps;

    private HudRenderer() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private static int updateFpsCounter() {
        framesInWindow++;
        long now = System.nanoTime();
        long elapsed = now - fpsWindowStart;
        if (elapsed >= 1_000_000_000L) {
            currentFps = Math.round(framesInWindow * 1_000_000_000.0f / elapsed);
            framesInWindow = 0;
            fpsWindowStart = now;
        }
        return currentFps;
    }

    private static void render(MatrixStack matrices, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int fpsValue = updateFpsCounter();
        if (client.player == null) {
            return;
        }

        Module watermark = ModuleManager.get("watermark");
        if (watermark != null && watermark.isEnabled()) {
            drawCard(matrices, "watermark", "AiCheatClient  |  1.19.2", client);
        }

        Module coordinates = ModuleManager.get("coordinates");
        if (coordinates != null && coordinates.isEnabled()) {
            BlockPos pos = client.player.getBlockPos();
            drawCard(matrices, "coordinates",
                    "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ(), client);
        }

        Module fps = ModuleManager.get("fps");
        if (fps != null && fps.isEnabled()) {
            drawCard(matrices, "fps", "FPS  " + fpsValue, client);
        }
    }

    private static void drawCard(MatrixStack matrices, String id, String label, MinecraftClient client) {
        int x = HudLayout.getX(id);
        int y = HudLayout.getY(id);
        int width = client.textRenderer.getWidth(label) + 16;
        Render2D.rect(matrices, x, y, width, 18, PANEL);
        Render2D.rect(matrices, x, y, 2, 18, ACCENT);
        Render2D.text(matrices, label, x + 8, y + 5, TEXT);
    }
}
