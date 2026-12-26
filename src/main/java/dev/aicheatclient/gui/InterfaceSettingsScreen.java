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
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Единственная точка управления экранными элементами.
 * Слева находятся переключатели, а HUD можно перетаскивать прямо на экране.
 */
public final class InterfaceSettingsScreen extends Screen {
    private static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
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
    private int dragOffsetX;
    private int dragOffsetY;
    private int scroll;

    public InterfaceSettingsScreen(ShaderGuiScreen parent) {
        super(Text.literal("Интерфейс"));
        this.parent = parent;
        this.interfaceModule = ModuleManager.get("interface");
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        int accent = Palette.forModule(interfaceModule);
        int panelWidth = Math.min(760, width - 28);
        int panelHeight = Math.min(430, height - 28);
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        int listWidth = 258;

        Render2D.glassPanel(matrices, panelX, panelY, panelWidth, panelHeight, accent);
        Render2D.rect(matrices, panelX, panelY, panelWidth, 2, accent);
        Render2D.text(matrices, "ИНТЕРФЕЙС", panelX + 18, panelY + 15, 0xFFF4F7FF);
        Render2D.text(matrices, "HUD  /  ПАЛИТРА  /  РАСПОЛОЖЕНИЕ", panelX + 18, panelY + 34, 0xFF91A0B7);

        int listX = panelX + 14;
        int listY = panelY + 62;
        int listHeight = panelHeight - 104;
        Render2D.glassPanel(matrices, listX, listY, listWidth, listHeight, accent);
        Render2D.text(matrices, "ЭЛЕМЕНТЫ HUD", listX + 12, listY + 10, accent);

        int rowHeight = 21;
        int availableRows = Math.max(1, (listHeight - 36) / rowHeight);
        int count = interfaceModule.getSettings().size();
        int maxScroll = Math.max(0, count - availableRows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        int row = 0;
        for (int index = scroll; index < count && row < availableRows; index++, row++) {
            ModuleSetting setting = interfaceModule.getSettings().get(index);
            int y = listY + 30 + row * rowHeight;
            boolean enabled = setting.getType() == ModuleSetting.Type.TOGGLE && setting.getBoolean();
            boolean hovered = mouseX >= listX + 7 && mouseX <= listX + listWidth - 7
                    && mouseY >= y && mouseY <= y + 19;
            Render2D.glassPanel(matrices, listX + 7, y, listWidth - 14, 19,
                    hovered ? accent : 0xFF41536A);
            Render2D.text(matrices, setting.getLabel(), listX + 15, y + 6,
                    setting.getType() == ModuleSetting.Type.MODE || enabled
                            ? 0xFFF2F6FC : 0xFF8A99AE);
            if (setting.getType() == ModuleSetting.Type.MODE) {
                Render2D.text(matrices, setting.getDisplayValue(),
                        listX + listWidth - 68, y + 6, accent);
            } else {
                int toggleColor = enabled ? 0xFF63D69B : 0xFF59677A;
                Render2D.rect(matrices, listX + listWidth - 38, y + 5, 22, 9, toggleColor);
                Render2D.rect(matrices, enabled ? listX + listWidth - 25 : listX + listWidth - 37,
                        y + 6, 7, 7, 0xFFFFFFFF);
            }
        }

        int previewX = panelX + listWidth + 28;
        int previewY = panelY + 62;
        int previewWidth = panelWidth - listWidth - 42;
        int previewHeight = panelHeight - 104;
        Render2D.glassPanel(matrices, previewX, previewY, previewWidth, previewHeight, accent);
        Render2D.text(matrices, "ПРЕДПРОСМОТР  •  ПЕРЕТАСКИВАЙ HUD МЫШЬЮ",
                previewX + 12, previewY + 10, 0xFFB9C7D8);
        Render2D.text(matrices, "Позиции сохраняются автоматически",
                previewX + 12, previewY + 27, 0xFF8294AA);

        for (Map.Entry<String, String> entry : LABELS.entrySet()) {
            ModuleSetting setting = interfaceModule.getSetting(entry.getKey());
            if (setting == null || !setting.getBoolean()) continue;
            String id = entry.getKey();
            int x = HudLayout.getX(id);
            int y = HudLayout.getY(id);
            int w = Math.max(76, client.textRenderer.getWidth(entry.getValue()) + 18);
            int h = id.equals("targethud") ? 28 : 20;
            boolean active = id.equals(dragging);
            Render2D.glassPanel(matrices, x, y, w, h, active ? 0xFFFFD27A : accent);
            Render2D.text(matrices, entry.getValue(), x + 8, y + 6,
                    active ? 0xFFFFFFFF : 0xFFE5EDF7);
            if (active) {
                Render2D.rect(matrices, x - 2, y - 2, w + 4, 1, 0xFFFFD27A);
                Render2D.rect(matrices, x - 2, y + h + 1, w + 4, 1, 0xFFFFD27A);
            }
        }

        Render2D.text(matrices, "ЛКМ: включить / выключить     ЗАЖМИ HUD: ПЕРЕМЕСТИТЬ     R: СБРОС",
                panelX + 18, panelY + panelHeight - 29, 0xFFB8C6D8);
        Render2D.text(matrices, "ESC  •  НАЗАД", panelX + panelWidth - 112,
                panelY + panelHeight - 29, 0xFF91A0B7);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return true;
        int panelWidth = Math.min(760, width - 28);
        int panelHeight = Math.min(430, height - 28);
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        int listX = panelX + 14;
        int listY = panelY + 62;
        int listWidth = 258;
        int listHeight = panelHeight - 104;
        int rowHeight = 21;
        int availableRows = Math.max(1, (listHeight - 36) / rowHeight);
        int index = scroll;
        for (ModuleSetting setting : interfaceModule.getSettings()) {
            int row = index - scroll;
            int y = listY + 30 + row * rowHeight;
            if (row >= 0 && row < availableRows
                    && mouseX >= listX + 7 && mouseX <= listX + listWidth - 7
                    && mouseY >= y && mouseY <= y + 19) {
                setting.adjust(1);
                ModuleSettingsConfig.save();
                return true;
            }
            index++;
        }

        for (Map.Entry<String, String> entry : LABELS.entrySet()) {
            ModuleSetting setting = interfaceModule.getSetting(entry.getKey());
            if (setting == null || !setting.getBoolean()) continue;
            int x = HudLayout.getX(entry.getKey());
            int y = HudLayout.getY(entry.getKey());
            int w = Math.max(76, client.textRenderer.getWidth(entry.getValue()) + 18);
            int h = entry.getKey().equals("targethud") ? 28 : 20;
            if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                dragging = entry.getKey();
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging != null && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            String id = dragging;
            int w = Math.max(76, client.textRenderer.getWidth(LABELS.get(id)) + 18);
            int h = id.equals("targethud") ? 28 : 20;
            HudLayout.movePreview(id,
                    Math.max(0, Math.min(width - w, (int) mouseX - dragOffsetX)),
                    Math.max(0, Math.min(height - h, (int) mouseY - dragOffsetY)));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging != null) {
            HudLayout.save();
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int panelWidth = Math.min(760, width - 28);
        int panelHeight = Math.min(430, height - 28);
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        if (mouseX <= panelX + 14 + 258 && mouseY >= panelY + 62
                && mouseY <= panelY + panelHeight - 42) {
            scroll = Math.max(0, Math.min(Math.max(0, interfaceModule.getSettings().size() - 1),
                    scroll + (amount < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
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
        if (dragging != null) HudLayout.save();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
