package dev.aicheatclient.gui;

import dev.aicheatclient.hud.HudLayout;
import dev.aicheatclient.input.ModuleSettingsConfig;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.module.ModuleSetting;
import dev.aicheatclient.render.Palette;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Unified HUD editor. The preview represents the whole game viewport, so HUD
 * positions are edited in the same coordinate space used by HudRenderer.
 */
public final class InterfaceSettingsScreen extends Screen {
    private static final int LIST_WIDTH = 248;
    private static final int ROW_HEIGHT = 23;
    private static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
        LABELS.put("ambiencehud", "AMBIENCE  |  Ясно  12:00");
        LABELS.put("watermark", "AiCheatClient  |  144 FPS  |  32 ms");
        LABELS.put("coordinates", "XYZ  128  64  -240  N");
        LABELS.put("directionhud", "↑  СЕВЕР");
        LABELS.put("biomehud", "БИОМ  ЛЕС");
        LABELS.put("worldtimehud", "ДЕНЬ 12  14:32");
        LABELS.put("pinghud", "ПИНГ  32 ms");
        LABELS.put("fps", "FPS  144");
        LABELS.put("targethud", "ИГРОК  |  16.0 HP");
        LABELS.put("cps", "CPS  8");
        LABELS.put("keystrokes", "W   A  S  D");
        LABELS.put("speedometer", "СКОРОСТЬ  4.25 бл/с");
        LABELS.put("armorhud", "БРОНЯ  [■■■■]");
        LABELS.put("potionhud", "ЭФФЕКТЫ  2");
        LABELS.put("totemcounter", "ТОТЕМЫ  x3");
        LABELS.put("cooldownhud", "ПЕРЕЗАРЯДКА  65%");
        LABELS.put("customcrosshair", "ПРИЦЕЛ  +");
    }

    private final ShaderGuiScreen parent;
    private final Module interfaceModule;
    private String dragging;
    private ModuleSetting sliderDragging;
    private int sliderTrackX;
    private int sliderTrackWidth;
    private int dragOffsetX;
    private int dragOffsetY;
    private int scroll;
    private int previewOriginX;
    private int previewOriginY;
    private double previewScale;

    public InterfaceSettingsScreen(ShaderGuiScreen parent) {
        super(Text.literal("Интерфейс"));
        this.parent = parent;
        this.interfaceModule = ModuleManager.get("interface");
    }

    private int panelWidth() { return Math.min(790, Math.max(360, width - 28)); }
    private int panelHeight() { return Math.min(440, Math.max(260, height - 28)); }
    private int panelX() { return (width - panelWidth()) / 2; }
    private int panelY() { return (height - panelHeight()) / 2; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();
        renderBackground(context, mouseX, mouseY, delta);
        if (interfaceModule == null) {
            Render2D.centeredText(matrices, "Модуль интерфейса не найден",
                    width / 2, height / 2, 0xFFFFFFFF);
            super.render(context, mouseX, mouseY, delta);
            return;
        }

        int px = panelX();
        int py = panelY();
        int pw = panelWidth();
        int ph = panelHeight();
        int accent = Palette.forModule(interfaceModule);
        Render2D.glassPanel(matrices, px, py, pw, ph, accent);
        Render2D.rect(matrices, px, py, pw, 2, accent);
        Render2D.text(matrices, "ИНТЕРФЕЙС", px + 18, py + 14, 0xFFF4F7FF);
        Render2D.text(matrices, "HUD  /  ПАЛИТРА  /  РАСПОЛОЖЕНИЕ",
                px + 18, py + 33, 0xFF91A0B7);

        int listX = px + 14;
        int listY = py + 60;
        int listHeight = ph - 101;
        Render2D.glassPanel(matrices, listX, listY, LIST_WIDTH, listHeight, accent);
        Render2D.text(matrices, "НАСТРОЙКИ", listX + 11, listY + 9, accent);

        int availableRows = Math.max(1, (listHeight - 34) / ROW_HEIGHT);
        int count = interfaceModule.getSettings().size();
        int maxScroll = Math.max(0, count - availableRows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int row = 0; row < availableRows; row++) {
            int index = scroll + row;
            if (index >= count) break;
            ModuleSetting setting = interfaceModule.getSettings().get(index);
            drawSettingRow(matrices, setting, listX + 7,
                    listY + 28 + row * ROW_HEIGHT, LIST_WIDTH - 14, mouseX, mouseY, accent);
        }

        int previewX = listX + LIST_WIDTH + 14;
        int previewY = listY;
        int previewWidth = Math.max(90, px + pw - 14 - previewX);
        int previewHeight = listHeight;
        Render2D.glassPanel(matrices, previewX, previewY, previewWidth, previewHeight, accent);
        Render2D.text(matrices, "ПРЕДПРОСМОТР", previewX + 11, previewY + 9, 0xFFB9C7D8);
        Render2D.text(matrices, "Перетаскивай элементы мышью",
                previewX + 11, previewY + 25, 0xFF8294AA);

        int innerX = previewX + 9;
        int innerY = previewY + 43;
        int innerWidth = Math.max(1, previewWidth - 18);
        int innerHeight = Math.max(1, previewHeight - 54);
        previewScale = Math.min((double) innerWidth / Math.max(1, width),
                (double) innerHeight / Math.max(1, height));
        previewOriginX = innerX + (int) ((innerWidth - width * previewScale) / 2.0);
        previewOriginY = innerY + (int) ((innerHeight - height * previewScale) / 2.0);

        Render2D.glassPanel(matrices, innerX, innerY, innerWidth, innerHeight, accent);
        matrices.push();
        matrices.translate(previewOriginX, previewOriginY, 0.0);
        matrices.scale((float) previewScale, (float) previewScale, 1.0F);
        drawHudPreview(matrices, accent);
        matrices.pop();

        Render2D.text(matrices, "ЛКМ: переключить / изменить   •   R: сброс позиций",
                px + 18, py + ph - 27, 0xFFB8C6D8);
        Render2D.text(matrices, "ESC: НАЗАД", px + pw - 94, py + ph - 27, 0xFF91A0B7);
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawSettingRow(MatrixStack matrices, ModuleSetting setting, int x, int y,
                                int rowWidth, int mouseX, int mouseY, int accent) {
        boolean hovered = mouseX >= x && mouseX <= x + rowWidth
                && mouseY >= y && mouseY <= y + ROW_HEIGHT - 3;
        Render2D.glassPanel(matrices, x, y, rowWidth, ROW_HEIGHT - 3,
                hovered ? accent : 0xFF41536A);

        String label = setting.getLabel();
        Render2D.text(matrices, label, x + 8, y + 7,
                setting.getType() == ModuleSetting.Type.TOGGLE && !setting.getBoolean()
                        ? 0xFF8A99AE : 0xFFF2F6FC);

        int right = x + rowWidth - 8;
        switch (setting.getType()) {
            case TOGGLE -> {
                int toggleX = right - 25;
                int color = setting.getBoolean() ? 0xFF63D69B : 0xFF59677A;
                Render2D.rect(matrices, toggleX, y + 7, 22, 9, color);
                Render2D.rect(matrices, setting.getBoolean() ? toggleX + 14 : toggleX + 2,
                        y + 8, 7, 7, 0xFFFFFFFF);
            }
            case MODE -> {
                String value = setting.getDisplayValue();
                Render2D.text(matrices, value, right - client.textRenderer.getWidth(value),
                        y + 7, accent);
            }
            case SLIDER -> {
                String value = setting.getDisplayValue();
                int valueWidth = client.textRenderer.getWidth(value);
                Render2D.text(matrices, value, right - valueWidth, y + 2, 0xFFE8F2FF);
                int barWidth = Math.min(78, rowWidth / 3);
                int barX = right - barWidth;
                double range = setting.getMax() - setting.getMin();
                double progress = range <= 0 ? 0 : (setting.getNumber() - setting.getMin()) / range;
                Render2D.rect(matrices, barX, y + 15, barWidth, 3, 0xFF34465C);
                Render2D.rect(matrices, barX, y + 15,
                        (int) Math.round(barWidth * Math.max(0, Math.min(1, progress))),
                        3, accent);
            }
        }
    }

    private void drawHudPreview(MatrixStack matrices, int accent) {
        for (Map.Entry<String, String> entry : LABELS.entrySet()) {
            ModuleSetting setting = interfaceModule.getSetting(entry.getKey());
            if (setting == null || !setting.getBoolean()) continue;

            String id = entry.getKey();
            int x = HudLayout.getX(id);
            int y = HudLayout.getY(id);
            if (id.equals("customcrosshair") && x == 8 && y == 8) {
                x = width / 2;
                y = height / 2;
            }
            int textWidth = client.textRenderer.getWidth(entry.getValue());
            int boxWidth = Math.max(76, textWidth + 18);
            int boxHeight = id.equals("targethud") ? 28 : 20;
            if (x > width || y > height || x + boxWidth < 0 || y + boxHeight < 0) continue;

            boolean active = id.equals(dragging);
            Render2D.glassPanel(matrices, x, y, boxWidth, boxHeight,
                    active ? 0xFFFFD27A : accent);
            if (id.equals("customcrosshair")) {
                Render2D.text(matrices, "+", x, y, 0xFFFFFFFF);
            } else {
                Render2D.text(matrices, entry.getValue(), x + 8, y + 6,
                        active ? 0xFFFFFFFF : 0xFFE5EDF7);
            }
            if (active) {
                Render2D.rect(matrices, x - 2, y - 2, boxWidth + 4, 1, 0xFFFFD27A);
                Render2D.rect(matrices, x - 2, y + boxHeight + 1, boxWidth + 4, 1, 0xFFFFD27A);
            }
        }
    }

    private int visibleRows() {
        return Math.max(1, (panelHeight() - 101 - 34) / ROW_HEIGHT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || interfaceModule == null) return true;

        int px = panelX();
        int py = panelY();
        int listX = px + 14;
        int listY = py + 60;
        int listHeight = panelHeight() - 101;
        int availableRows = visibleRows();
        int rowStart = listY + 28;

        if (mouseX >= listX + 7 && mouseX <= listX + LIST_WIDTH - 7
                && mouseY >= rowStart && mouseY < listY + listHeight - 4) {
            int row = (int) ((mouseY - rowStart) / ROW_HEIGHT);
            int index = scroll + row;
            if (index >= 0 && index < interfaceModule.getSettings().size()) {
                ModuleSetting setting = interfaceModule.getSettings().get(index);
                if (setting.getType() == ModuleSetting.Type.SLIDER) {
                    int rowX = listX + 7;
                    int rowWidth = LIST_WIDTH - 14;
                    int right = rowX + rowWidth - 8;
                    sliderTrackWidth = Math.min(78, rowWidth / 3);
                    sliderTrackX = right - sliderTrackWidth;
                    sliderDragging = setting;
                    updateSlider(mouseX);
                } else {
                    setting.adjust(1);
                    ModuleSettingsConfig.save();
                }
                return true;
            }
        }

        if (previewScale > 0) {
            double logicalX = (mouseX - previewOriginX) / previewScale;
            double logicalY = (mouseY - previewOriginY) / previewScale;
            for (Map.Entry<String, String> entry : LABELS.entrySet()) {
                ModuleSetting setting = interfaceModule.getSetting(entry.getKey());
                if (setting == null || !setting.getBoolean()) continue;
                String id = entry.getKey();
                int x = HudLayout.getX(id);
                int y = HudLayout.getY(id);
                if (id.equals("customcrosshair") && x == 8 && y == 8) {
                    x = width / 2;
                    y = height / 2;
                }
                int boxWidth = Math.max(76, client.textRenderer.getWidth(entry.getValue()) + 18);
                int boxHeight = id.equals("targethud") ? 28 : 20;
                if (logicalX >= x && logicalX <= x + boxWidth
                        && logicalY >= y && logicalY <= y + boxHeight) {
                    dragging = id;
                    dragOffsetX = (int) logicalX - x;
                    dragOffsetY = (int) logicalY - y;
                    return true;
                }
            }
        }
        return true;
    }

    private void updateSlider(double mouseX) {
        if (sliderDragging == null || sliderTrackWidth <= 0) return;
        double progress = Math.max(0.0, Math.min(1.0,
                (mouseX - sliderTrackX) / (double) sliderTrackWidth));
        double value = sliderDragging.getMin()
                + progress * (sliderDragging.getMax() - sliderDragging.getMin());
        sliderDragging.setNumber(value);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double deltaX, double deltaY) {
        if (sliderDragging != null && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            updateSlider(mouseX);
            return true;
        }
        if (dragging != null && button == GLFW.GLFW_MOUSE_BUTTON_LEFT && previewScale > 0) {
            int logicalX = (int) Math.round((mouseX - previewOriginX) / previewScale) - dragOffsetX;
            int logicalY = (int) Math.round((mouseY - previewOriginY) / previewScale) - dragOffsetY;
            int boxWidth = Math.max(76, client.textRenderer.getWidth(LABELS.get(dragging)) + 18);
            int boxHeight = dragging.equals("targethud") ? 28 : 20;
            HudLayout.movePreview(dragging,
                    Math.max(0, Math.min(width - boxWidth, logicalX)),
                    Math.max(0, Math.min(height - boxHeight, logicalY)));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && sliderDragging != null) {
            ModuleSettingsConfig.save();
            sliderDragging = null;
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging != null) {
            HudLayout.save();
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        double amount = verticalAmount;
        int px = panelX();
        int py = panelY();
        int listX = px + 14;
        int listY = py + 60;
        int listHeight = panelHeight() - 101;
        if (mouseX >= listX && mouseX <= listX + LIST_WIDTH
                && mouseY >= listY && mouseY <= listY + listHeight) {
            int maxScroll = Math.max(0, interfaceModule.getSettings().size() - visibleRows());
            scroll = Math.max(0, Math.min(maxScroll, scroll + (amount < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_R) {
            HudLayout.resetAll();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (sliderDragging != null) ModuleSettingsConfig.save();
        if (dragging != null) HudLayout.save();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}