package dev.aicheatclient.gui;

import dev.aicheatclient.hud.HudLayout;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Mouse-driven editor for the on-screen HUD layout. */
public final class HudEditorScreen extends Screen {
    private static final int PANEL = 0xE6101A29;
    private static final int ACCENT = 0xFF70C7FF;
    private static final int[] GRID_COLORS = {0x223F6688};
    private final List<Widget> widgets = new ArrayList<>();
    private String dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private String selected;
    private int guideX = -1;
    private int guideY = -1;

    public HudEditorScreen() {
        super(Text.literal("Редактор HUD"));
        widgets.add(new Widget("watermark", "ЛОГОТИП", 190, 18));
        widgets.add(new Widget("coordinates", "КООРДИНАТЫ", 190, 18));
        widgets.add(new Widget("directionhud", "НАПРАВЛЕНИЕ", 112, 18));
        widgets.add(new Widget("biomehud", "БИОМ", 170, 18));
        widgets.add(new Widget("worldtimehud", "ВРЕМЯ МИРА", 120, 18));
        widgets.add(new Widget("pinghud", "ПИНГ", 100, 18));
        widgets.add(new Widget("fps", "FPS", 85, 18));
        widgets.add(new Widget("targethud", "ИНФО О ЦЕЛИ", 180, 42));
        widgets.add(new Widget("cps", "CPS", 85, 18));
        widgets.add(new Widget("keystrokes", "КЛАВИШИ", 66, 66));
        widgets.add(new Widget("speedometer", "СКОРОСТЬ", 150, 18));
        widgets.add(new Widget("armorhud", "БРОНЯ", 104, 28));
        widgets.add(new Widget("potionhud", "ЭФФЕКТЫ", 190, 55));
        widgets.add(new Widget("totemcounter", "ТОТЕМЫ", 84, 24));
        widgets.add(new Widget("cooldownhud", "ПЕРЕЗАРЯДКА", 202, 52));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawGrid(matrices);
        if (guideX >= 0) Render2D.rect(matrices, guideX, 0, 1, height, 0xAA70C7FF);
        if (guideY >= 0) Render2D.rect(matrices, 0, guideY, width, 1, 0xAA70C7FF);
        for (Widget widget : widgets) {
            int x = HudLayout.getX(widget.id);
            int y = HudLayout.getY(widget.id);
            boolean active = widget.id.equals(selected) || widget.id.equals(dragging);
            boolean hover = inside(mouseX, mouseY, x, y, widget.width, widget.height);
            Render2D.glassPanel(matrices, x, y, widget.width, widget.height,
                    active ? ACCENT : 0xFF55718E);
            Render2D.rect(matrices, x, y, widget.width, 1,
                    active ? 0xFFB9E8FF : 0x667FAED8);
            Render2D.text(matrices, widget.label, x + 7,
                    y + Math.max(5, (widget.height - 8) / 2),
                    active || hover ? 0xFFFFFFFF : 0xFFD7E2EF);
            if (active) {
                Render2D.rect(matrices, x - 2, y - 2, widget.width + 4, 1, ACCENT);
                Render2D.rect(matrices, x - 2, y + widget.height + 1, widget.width + 4, 1, ACCENT);
                Render2D.rect(matrices, x - 2, y - 2, 1, widget.height + 4, ACCENT);
                Render2D.rect(matrices, x + widget.width + 1, y - 2, 1, widget.height + 4, ACCENT);
            }
        }

        int panelY = height - 54;
        Render2D.glassPanel(matrices, 12, panelY, width - 24, 42, ACCENT);
        Render2D.text(matrices, "РЕДАКТОР HUD", 24, panelY + 7, ACCENT);
        Render2D.text(matrices, "ЛКМ: ПЕРЕТАЩИТЬ  •  СТРЕЛКИ: СДВИГ  •  SHIFT: 10 PX  •  R: СБРОС",
                24, panelY + 23, 0xFFE0EAF5);
        Render2D.text(matrices, "Перетаскивай панели мышью. Позиции сохраняются автоматически.",
                24, 14, 0xFFE0EAF5);
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawGrid(MatrixStack matrices) {
        for (int x = 0; x < width; x += 16) {
            Render2D.rect(matrices, x, 0, 1, height, GRID_COLORS[0]);
        }
        for (int y = 0; y < height; y += 16) {
            Render2D.rect(matrices, 0, y, width, 1, GRID_COLORS[0]);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return true;
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget widget = widgets.get(i);
            int x = HudLayout.getX(widget.id);
            int y = HudLayout.getY(widget.id);
            if (inside(mouseX, mouseY, x, y, widget.width, widget.height)) {
                selected = widget.id;
                dragging = widget.id;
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
            Widget widget = find(dragging);
            if (widget != null) {
                int rawX = clamp((int) mouseX - dragOffsetX, 0, Math.max(0, width - widget.width));
                int rawY = clamp((int) mouseY - dragOffsetY, 0, Math.max(0, height - widget.height));
                int[] snappedX = snapAxis(rawX, width - widget.width, true, widget);
                int[] snappedY = snapAxis(rawY, height - widget.height, false, widget);
                guideX = snappedX[1];
                guideY = snappedY[1];
                HudLayout.movePreview(dragging, snappedX[0], snappedY[0]);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging != null) {
            HudLayout.save();
            dragging = null;
            guideX = -1;
            guideY = -1;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_R) {
            HudLayout.resetAll();
            guideX = -1;
            guideY = -1;
            selected = null;
            dragging = null;
            return true;
        }
        if (selected != null) {
            Widget widget = find(selected);
            if (widget != null) {
                int step = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
                int dx = keyCode == GLFW.GLFW_KEY_LEFT ? -step
                        : keyCode == GLFW.GLFW_KEY_RIGHT ? step : 0;
                int dy = keyCode == GLFW.GLFW_KEY_UP ? -step
                        : keyCode == GLFW.GLFW_KEY_DOWN ? step : 0;
                if (dx != 0 || dy != 0) {
                    int x = clamp(HudLayout.getX(selected) + dx, 0, Math.max(0, width - widget.width));
                    int y = clamp(HudLayout.getY(selected) + dy, 0, Math.max(0, height - widget.height));
                    HudLayout.movePreview(selected, x, y);
                    HudLayout.save();
                    return true;
                }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (dragging != null) HudLayout.save();
        guideX = -1;
        guideY = -1;
        if (client != null) client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }

    /**
     * Snap the dragged widget to the viewport edges, its center, or another
     * widget's edges. The returned pair contains the position and guide line.
     */
    private int[] snapAxis(int raw, int max, boolean horizontal, Widget moving) {
        int bestPosition = raw;
        int bestGuide = -1;
        int bestDistance = 7;

        int viewport = horizontal ? width : height;
        int movingSize = horizontal ? moving.width : moving.height;
        int[] basePositions = {0, (viewport - movingSize) / 2, max};
        int[] baseGuides = {0, viewport / 2, viewport};
        for (int i = 0; i < basePositions.length; i++) {
            int distance = Math.abs(raw - basePositions[i]);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestPosition = basePositions[i];
                bestGuide = baseGuides[i];
            }
        }

        for (Widget other : widgets) {
            if (other.id.equals(moving.id)) continue;
            int otherPosition = horizontal ? HudLayout.getX(other.id) : HudLayout.getY(other.id);
            int otherSize = horizontal ? other.width : other.height;
            int[] positions = {
                    otherPosition,
                    otherPosition + otherSize,
                    otherPosition - movingSize,
                    otherPosition + otherSize - movingSize
            };
            int[] guides = {
                    otherPosition,
                    otherPosition + otherSize,
                    otherPosition,
                    otherPosition + otherSize
            };
            for (int i = 0; i < positions.length; i++) {
                int candidate = clamp(positions[i], 0, Math.max(0, max));
                int distance = Math.abs(raw - candidate);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestPosition = candidate;
                    bestGuide = guides[i];
                }
            }
        }
        return new int[]{bestPosition, bestGuide};
    }

    private Widget find(String id) {
        for (Widget widget : widgets) if (widget.id.equals(id)) return widget;
        return null;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class Widget {
        final String id;
        final String label;
        final int width;
        final int height;
        Widget(String id, String label, int width, int height) {
            this.id = id;
            this.label = label;
            this.width = width;
            this.height = height;
        }
    }
}
