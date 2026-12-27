package dev.aicheatclient.hud;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

import java.util.Locale;

/** Карточка с анимированной иконкой локальной погоды и игровым временем. */
public final class AmbienceHud {
    public static final int WIDTH = 132;
    public static final int HEIGHT = 36;

    private AmbienceHud() { }

    public static void render(MatrixStack matrices, MinecraftClient client) {
        if (client.world == null) return;
        Module ambience = ModuleManager.get("ambience");
        boolean active = ambience != null && ambience.isEnabled();
        long serverDayTime = Math.floorMod(client.world.getTimeOfDay(), 24000L);
        String timeMode = active ? ambience.getMode("time", "server") : "server";
        long dayTime = switch (timeMode) {
            case "day" -> 6000L;
            case "sunset" -> 12800L;
            case "night" -> 15000L;
            case "midnight" -> 18000L;
            default -> serverDayTime;
        };
        boolean night = dayTime >= 13000L && dayTime < 23000L;

        String mode = active ? ambience.getMode("mode", "clear")
                : client.world.isThundering() ? "storm"
                : client.world.isRaining() ? "rain" : "clear";
        String title = switch (mode) {
            case "rain" -> "Дождь";
            case "storm" -> "Гроза";
            case "snow" -> "Снегопад";
            default -> night ? "Ясная ночь" : "Ясно";
        };
        int accent = switch (mode) {
            case "rain" -> 0xFF5AA9FF;
            case "storm" -> 0xFFB18CFF;
            case "snow" -> 0xFFBFE9FF;
            default -> night ? 0xFF9AA8FF : 0xFFFFC86B;
        };

        int x = HudLayout.getX("ambiencehud");
        int y = HudLayout.getY("ambiencehud");
        // Не даём карточке уехать за край на маленьком окне.
        x = Math.max(0, Math.min(x, client.getWindow().getScaledWidth() - WIDTH));
        y = Math.max(0, Math.min(y, client.getWindow().getScaledHeight() - HEIGHT));

        Render2D.glassPanel(matrices, x, y, WIDTH, HEIGHT, accent);
        Render2D.roundRect(matrices, x + 8, y + 6, 24, 24, 6, (accent & 0x00FFFFFF) | 0x28000000);
        drawIcon(matrices, mode, night, x + 8, y + 6, accent);

        int hours = (int) ((dayTime / 1000L + 6L) % 24L);
        int minutes = (int) ((dayTime % 1000L) * 60L / 1000L);
        Render2D.text(matrices, title, x + 39, y + 8, 0xFFF4F7FF);
        Render2D.text(matrices, String.format(Locale.ROOT, "%02d:%02d", hours, minutes),
                x + 39, y + 20, accent);
        String source = active && (!"server".equals(timeMode) || !"clear".equals(mode)) ? "LOCAL" : "SERVER";
        Render2D.text(matrices, source, x + WIDTH - 8 - client.textRenderer.getWidth(source),
                y + 20, 0xFF6F7C92);
    }

    /** Иконка 24x24 из прямоугольников, без текстур. */
    private static void drawIcon(MatrixStack m, String mode, boolean night, int x, int y, int accent) {
        long time = System.currentTimeMillis();
        if ("clear".equals(mode)) {
            if (night) {
                Render2D.roundRect(m, x + 6, y + 6, 12, 12, 6, accent);
                Render2D.roundRect(m, x + 10, y + 4, 10, 10, 5, 0xFF1A2036);
                if ((time / 600L) % 2L == 0L) Render2D.rect(m, x + 18, y + 16, 2, 2, 0xFFFFFFFF);
            } else {
                Render2D.roundRect(m, x + 7, y + 7, 10, 10, 5, accent);
                int ray = (time / 500L) % 2L == 0L ? 3 : 2;
                Render2D.rect(m, x + 11, y + 2, 2, ray, accent);
                Render2D.rect(m, x + 11, y + 22 - ray, 2, ray, accent);
                Render2D.rect(m, x + 2, y + 11, ray, 2, accent);
                Render2D.rect(m, x + 22 - ray, y + 11, ray, 2, accent);
            }
            return;
        }

        Render2D.roundRect(m, x + 4, y + 7, 16, 7, 3, 0xFFD5DEEC);
        Render2D.roundRect(m, x + 8, y + 3, 9, 9, 4, 0xFFD5DEEC);
        for (int i = 0; i < 3; i++) {
            int fall = (int) ((time / ("snow".equals(mode) ? 180L : 80L) + i * 3L) % 6L);
            int dropX = x + 6 + i * 5;
            int dropY = y + 15 + fall;
            if ("snow".equals(mode)) Render2D.rect(m, dropX, dropY, 2, 2, 0xFFFFFFFF);
            else Render2D.rect(m, dropX, dropY, 1, 3, 0xFF6FB8FF);
        }
        if ("storm".equals(mode) && time % 1400L < 220L) {
            Render2D.rect(m, x + 12, y + 12, 3, 4, 0xFFFFE066);
            Render2D.rect(m, x + 10, y + 16, 3, 4, 0xFFFFE066);
        }
    }
}
