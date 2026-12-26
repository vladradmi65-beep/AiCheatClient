package dev.aicheatclient.gui;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.Palette;
import net.minecraft.client.util.math.MatrixStack;

public final class ModulePreviewRenderer {
    private static final int PANEL = 0xFF151F2E;
    private static final int MUTED = 0xFF91A0B7;
    private static final int WHITE = 0xFFF2F6FC;
    private static int BLUE = 0xFF70C7FF;

    private ModulePreviewRenderer() { }

    public static void render(MatrixStack matrices, int x, int y, int width, int height, Module module) {
        BLUE = Palette.forModule(module);
        Render2D.rect(matrices, x, y, width, height, PANEL);
        Render2D.rect(matrices, x, y, width, 2, BLUE);
        Render2D.text(matrices, module.getName() + "  /  PREVIEW", x + 12, y + 12, WHITE);

        int demoY = y + 42;
        switch (module.getId()) {
            case "watermark" -> drawWatermark(matrices, x + 18, demoY);
            case "coordinates" -> drawCoordinates(matrices, x + 18, demoY);
            case "directionhud" -> drawSampleCard(matrices, x + 18, demoY, 130, "↑  NORTH");
            case "biomehud" -> drawSampleCard(matrices, x + 18, demoY, 190, "BIOME  FOREST");
            case "worldtimehud" -> drawSampleCard(matrices, x + 18, demoY, 150, "DAY 12  14:32");
            case "pinghud" -> drawSampleCard(matrices, x + 18, demoY, 115, "PING  32 ms");
            case "fps" -> drawFps(matrices, x + 18, demoY);
            case "ambience" -> drawAmbience(matrices, x + 12, demoY, width - 24, height - 65);
            case "customhand" -> drawCustomHand(matrices, x + 12, demoY, width - 24, height - 65);
            case "claushat" -> drawClausHat(matrices, x + 12, demoY, width - 24, height - 65);
            case "targethud" -> drawTargetHud(matrices, x + 18, demoY);
            case "targetesp" -> drawTargetEsp(matrices, x + 18, demoY);
            case "cps" -> drawCps(matrices, x + 18, demoY);
            case "cooldownhud" -> drawCooldowns(matrices, x + 18, demoY);
            case "customcrosshair" -> drawCrosshair(matrices, x + 12, demoY, width - 24, height - 65);
            default -> drawGeneric(matrices, x + 18, demoY, width - 36, module);
        }
    }

    private static void drawSampleCard(MatrixStack matrices, int x, int y, int width, String label) {
        Render2D.glassPanel(matrices, x, y, width, 23, BLUE);
        Render2D.rect(matrices, x, y, 3, 23, BLUE);
        Render2D.text(matrices, label, x + 11, y + 7, WHITE);
        Render2D.text(matrices, "Live in-game information", x, y + 42, MUTED);
    }

    private static void drawWatermark(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 285, 23, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 23, BLUE);
        Render2D.text(matrices, "AiCheatClient  |  1.19.2  |  144 FPS  |  32 ms", x + 11, y + 7, WHITE);
        Render2D.text(matrices, "Compact corner watermark", x, y + 42, MUTED);
    }

    private static void drawCoordinates(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 208, 23, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 23, BLUE);
        Render2D.text(matrices, "XYZ   128   64   -240   N", x + 11, y + 7, WHITE);
        Render2D.text(matrices, "Coordinates and facing direction", x, y + 42, MUTED);
    }

    private static void drawFps(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 110, 23, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 23, 0xFF73D6A2);
        Render2D.text(matrices, "FPS   144", x + 11, y + 7, WHITE);
        Render2D.text(matrices, "Live performance counter", x, y + 42, MUTED);
    }

    private static void drawTargetHud(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 205, 48, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 48, BLUE);
        Render2D.text(matrices, "TargetPlayer", x + 12, y + 7, WHITE);
        Render2D.rect(matrices, x + 12, y + 24, 178, 6, 0xFF354154);
        Render2D.rect(matrices, x + 12, y + 24, 136, 6, 0xFF6BD49A);
        Render2D.text(matrices, "16.0 / 20.0 HP", x + 12, y + 35, MUTED);
    }


    private static void drawTargetEsp(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 230, 118, 0xFF182535);
        Render2D.text(matrices, "TARGET LOCKED", x + 12, y + 10, BLUE);
        int bx = x + 82;
        int by = y + 30;
        Render2D.rect(matrices, bx - 2, by - 2, 54, 76, 0x333FCBFF);
        Render2D.rect(matrices, bx, by, 50, 72, 0xFF70C7FF);
        Render2D.rect(matrices, bx + 2, by + 2, 46, 68, 0xFF182535);
        Render2D.rect(matrices, bx + 7, by + 8, 36, 56, 0xFF334B62);
        Render2D.rect(matrices, bx + 14, by + 14, 22, 22, 0xFFB8C6D8);
        Render2D.rect(matrices, bx + 11, by + 39, 28, 21, 0xFF557A9A);
        Render2D.text(matrices, "RING  CRYSTALS  ORBITS  GHOSTS  SPIRITS", x + 12, y + 96, MUTED);
    }

    private static void drawCps(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 92, 23, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 23, 0xFF73D6A2);
        Render2D.text(matrices, "CPS   8", x + 11, y + 7, WHITE);
        Render2D.text(matrices, "Recent left mouse clicks per second", x, y + 42, MUTED);
    }

    private static void drawCooldowns(MatrixStack matrices, int x, int y) {
        Render2D.rect(matrices, x, y, 220, 46, 0xD9151B2B);
        Render2D.rect(matrices, x, y, 3, 46, BLUE);
        Render2D.text(matrices, "ENDER PEARL", x + 12, y + 7, WHITE);
        Render2D.rect(matrices, x + 112, y + 8, 94, 5, 0xFF354154);
        Render2D.rect(matrices, x + 112, y + 8, 62, 5, 0xFF70C7FF);
        Render2D.text(matrices, "CHORUS FRUIT", x + 12, y + 25, WHITE);
        Render2D.rect(matrices, x + 112, y + 26, 94, 5, 0xFF354154);
        Render2D.rect(matrices, x + 112, y + 26, 34, 5, 0xFF70C7FF);
    }

    private static void drawCrosshair(MatrixStack matrices, int x, int y, int width, int height) {
        Render2D.rect(matrices, x, y, width, height, 0xFF182535);
        int cx = x + width / 2;
        int cy = y + height / 2;
        Render2D.rect(matrices, cx - 20, cy - 1, 14, 2, BLUE);
        Render2D.rect(matrices, cx + 6, cy - 1, 14, 2, BLUE);
        Render2D.rect(matrices, cx - 1, cy - 20, 2, 14, BLUE);
        Render2D.rect(matrices, cx - 1, cy + 6, 2, 14, BLUE);
        Render2D.text(matrices, "Adjust size, gap, thickness and color in settings.",
                x + 10, y + height - 18, MUTED);
    }

    private static void drawAmbience(MatrixStack matrices, int x, int y, int width, int height) {
        Render2D.rect(matrices, x, y, width, height, 0xFF263D57);
        Render2D.rect(matrices, x, y + height / 2, width, height / 2, 0xFF192B40);
        Render2D.rect(matrices, x + 15, y + height / 2 - 20, width / 3, 22, 0xFF344B61);
        Render2D.rect(matrices, x + width / 2, y + height / 2 - 34, width / 3, 36, 0xFF30465C);
        int[][] snow = {{22, 18}, {65, 42}, {112, 12}, {157, 55}, {201, 28},
                {248, 17}, {292, 49}, {width - 28, 22}, {width - 53, 61}};
        for (int[] point : snow) {
            if (point[0] < width - 4 && point[1] < height - 4) {
                Render2D.rect(matrices, x + point[0], y + point[1], 3, 3, 0xFFEAF6FF);
            }
        }
        Render2D.rect(matrices, x + 8, y + 8, 86, 18, 0xAA101827);
        Render2D.text(matrices, "SNOWFALL", x + 16, y + 14, WHITE);
    }

    private static void drawCustomHand(MatrixStack matrices, int x, int y, int width, int height) {
        Render2D.rect(matrices, x, y, width, height, 0xFF182535);
        int center = x + width / 2;
        Render2D.rect(matrices, center - 22, y + height - 74, 44, 58, 0xFFB77D59);
        Render2D.rect(matrices, center - 28, y + height - 58, 56, 28, 0xFFCC9670);
        Render2D.rect(matrices, center - 19, y + height - 80, 38, 18, 0xFF916344);
        Render2D.text(matrices, "VANILLA     SWIPE     SMOOTH", x + 12, y + 12, BLUE);
        Render2D.text(matrices, "First-person hand style preview", x + 12, y + 31, MUTED);
    }

    private static void drawClausHat(MatrixStack matrices, int x, int y, int width, int height) {
        Render2D.rect(matrices, x, y, width, height, 0xFF182535);
        int center = x + width / 2;
        int baseY = y + height / 2 + 18;
        Render2D.rect(matrices, center - 49, baseY - 12, 98, 15, 0xFFF2F4F7);
        Render2D.rect(matrices, center - 38, baseY - 28, 76, 18, 0xFFB82D3D);
        Render2D.rect(matrices, center - 25, baseY - 43, 52, 17, 0xFFC83A49);
        Render2D.rect(matrices, center - 10, baseY - 57, 24, 17, 0xFFD94A55);
        Render2D.rect(matrices, center + 8, baseY - 65, 16, 14, 0xFFF5F5F5);
        Render2D.text(matrices, "CLAUS HAT", center - 34, y + 12, WHITE);
        Render2D.text(matrices, "Santa-style cosmetic preview", center - 79, y + height - 18, MUTED);
    }

    private static void drawGeneric(MatrixStack matrices, int x, int y, int width, Module module) {
        Render2D.rect(matrices, x, y, width, 84, 0xFF1D2B3D);
        Render2D.rect(matrices, x, y, 3, 84, BLUE);
        Render2D.text(matrices, module.getCategory().getTitle() + " module", x + 13, y + 13, WHITE);
        Render2D.text(matrices, "Preview only", x + 13, y + 34, BLUE);
        Render2D.text(matrices, "This entry is not marked as implemented.", x + 13, y + 55, MUTED);
    }
}
