package dev.aicheatclient.gui;

import dev.aicheatclient.input.ModuleBindConfig;
import dev.aicheatclient.module.Category;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ShaderGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 610;
    private static final int PANEL_HEIGHT = 370;
    private static final int MOUSE_BIND_BASE = 1000;
    private static final int VISIBLE_MODULES = 6;

    private Category selectedCategory = Category.RENDER;
    private Module previewModule;
    private Module bindTarget;
    private int moduleScroll;

    public ShaderGuiScreen() { super(Text.literal("AiCheatClient")); }

    private int panelX() { return (width - PANEL_WIDTH) / 2; }
    private int panelY() { return (height - PANEL_HEIGHT) / 2; }

    public void showPreview(Module module) {
        selectedCategory = module.getCategory();
        previewModule = module;
        bindTarget = null;
    }

    private String bindName(Module module) {
        int code = module.getKeyCode();
        if (code < 0) return "NONE";
        if (code >= MOUSE_BIND_BASE) {
            return switch (code - MOUSE_BIND_BASE) {
                case GLFW.GLFW_MOUSE_BUTTON_LEFT -> "M1";
                case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> "M2";
                case GLFW.GLFW_MOUSE_BUTTON_MIDDLE -> "M3";
                default -> "M" + (code - MOUSE_BIND_BASE + 1);
            };
        }
        return InputUtil.fromKeyCode(code, 0).getLocalizedText().getString().toUpperCase();
    }

    private void finishBind(int code) {
        if (bindTarget != null) {
            bindTarget.setKeyCode(code);
            ModuleBindConfig.save();
            bindTarget = null;
        }
    }

    private void drawFrame(MatrixStack matrices, int px, int py) {
        Render2D.rect(matrices, 0, 0, width, height, 0xB9090D16);
        Render2D.glassPanel(matrices, px, py, PANEL_WIDTH, PANEL_HEIGHT, 0xFFFFD27A);
        Render2D.rect(matrices, px, py, PANEL_WIDTH, 2, 0xFFB82F45);
        int[] festiveLights = {0xFFFF6868, 0xFF72D69A, 0xFFFFD477};
        for (int x = px + 170, i = 0; x < px + PANEL_WIDTH - 16; x += 24, i++) {
            Render2D.rect(matrices, x, py + 3 + (i % 2), 5, 5, festiveLights[i % festiveLights.length]);
            Render2D.rect(matrices, x + 1, py + 4 + (i % 2), 2, 2, 0x99FFFFFF);
        }
        Render2D.rect(matrices, px, py + 2, 142, PANEL_HEIGHT - 2, 0xFF14231F);
        Render2D.rect(matrices, px + 141, py + 2, 1, PANEL_HEIGHT - 2, 0xFF34483B);

        Render2D.text(matrices, "AI", px + 18, py + 19, 0xFFFFD27A);
        Render2D.text(matrices, "CLIENT  /  ЗИМНЯЯ ТЕМА", px + 43, py + 19, 0xFFF2F5FB);
        Render2D.text(matrices, "НОВОГОДНИЙ ВЫПУСК  /  1.19.2", px + 18, py + 39, 0xFF8796AC);

        int tabY = py + 73;
        for (Category category : Category.values()) {
            boolean active = category == selectedCategory;
            int y = tabY + category.ordinal() * 42;
            if (active) {
                Render2D.rect(matrices, px + 10, y - 5, 122, 32, 0xFF294438);
                Render2D.rect(matrices, px + 10, y - 5, 2, 32, 0xFF70C7FF);
            }
            Render2D.text(matrices, category.getTitle(), px + 23, y + 5,
                    active ? 0xFFFFFFFF : 0xFF9EACC0);
        }

        Render2D.text(matrices, "RIGHT SHIFT  —  ОТКРЫТЬ / ЗАКРЫТЬ",
                px + 18, py + PANEL_HEIGHT - 25, 0xFF77869B);
        Render2D.text(matrices, "ESC  —  ЗАКРЫТЬ",
                px + PANEL_WIDTH - 105, py + PANEL_HEIGHT - 25, 0xFF77869B);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        int px = panelX();
        int py = panelY();
        drawFrame(matrices, px, py);
        int contentX = px + 164;
        Render2D.text(matrices, selectedCategory.getTitle().toUpperCase(),
                contentX, py + 26, 0xFFF4F7FF);

        if (bindTarget != null) {
            Render2D.text(matrices, "НАЗНАЧЕНИЕ КЛАВИШИ  /  " + bindTarget.getName(),
                    contentX, py + 54, 0xFF70C7FF);
            Render2D.glassPanel(matrices, contentX - 7, py + 85, 410, 94, 0xFF70C7FF);
            Render2D.centeredText(matrices, "НАЖМИ КЛАВИШУ ИЛИ КНОПКУ МЫШИ",
                    contentX + 198, py + 112, 0xFFF2F6FC);
            Render2D.centeredText(matrices, "BACKSPACE / DELETE  —  УБРАТЬ БИНД",
                    contentX + 198, py + 137, 0xFF91A0B7);
            Render2D.centeredText(matrices, "ESC  —  ОТМЕНА",
                    contentX + 198, py + 157, 0xFF91A0B7);
        } else if (previewModule != null) {
            Render2D.text(matrices, "ПРЕДПРОСМОТР МОДУЛЯ", contentX, py + 44, 0xFF8796AC);
            ModulePreviewRenderer.render(matrices, contentX - 7, py + 70,
                    PANEL_WIDTH - 181, 226, previewModule);
            int backY = py + PANEL_HEIGHT - 62;
            boolean hovered = mouseX >= contentX - 7 && mouseX <= contentX + 125
                    && mouseY >= backY && mouseY <= backY + 25;
            Render2D.rect(matrices, contentX - 7, backY, 132, 25,
                    hovered ? 0xCC37648C : 0xAA203A55);
            Render2D.text(matrices, "НАЗАД К МОДУЛЯМ",
                    contentX + 5, backY + 8, 0xFFF4F7FF);
        } else {
            Render2D.text(matrices, "МОДУЛИ КЛИЕНТА", contentX, py + 44, 0xFF8796AC);
            Render2D.text(matrices, "ЛКМ: ВКЛ/ВЫКЛ   ПКМ: НАСТРОЙКИ   СКМ: БИНД",
                    px + PANEL_WIDTH - 257, py + 44, 0xFF70C7FF);
            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int maxScroll = Math.max(0, modules.size() - VISIBLE_MODULES);
            moduleScroll = Math.max(0, Math.min(moduleScroll, maxScroll));
            int cardY = py + 76;
            int cardStep = 43;
            int end = Math.min(modules.size(), moduleScroll + VISIBLE_MODULES);
            for (int index = moduleScroll; index < end; index++) {
                Module module = modules.get(index);
                int y = cardY + (index - moduleScroll) * cardStep;
                boolean hovered = mouseX >= contentX - 7 && mouseX <= px + PANEL_WIDTH - 18
                        && mouseY >= y && mouseY <= y + 39;
                Render2D.glassPanel(matrices, contentX - 7, y, PANEL_WIDTH - 181, 39,
                        hovered ? 0xFF70C7FF : 0xFF45627E);
                Render2D.text(matrices, module.getName(), contentX + 6, y + 5, 0xFFF1F5FC);
                Render2D.text(matrices, module.getDescription(), contentX + 6, y + 21, 0xFF8D9BB0);
                String state = module.isImplemented()
                        ? (module.isEnabled() ? "ON" : "OFF") : "SOON";
                int stateColor = !module.isImplemented() ? 0xFF7C8799
                        : (module.isEnabled() ? 0xFF73D6A2 : 0xFFEC9A8D);
                Render2D.text(matrices, bindName(module), px + PANEL_WIDTH - 150, y + 13, 0xFF70C7FF);
                Render2D.text(matrices, state, px + PANEL_WIDTH - 68, y + 13, stateColor);
            }
            if (modules.size() > VISIBLE_MODULES) {
                Render2D.text(matrices, "ПРОКРУТКА  " + (moduleScroll + 1) + "-"
                                + end + " / " + modules.size(),
                        contentX, py + PANEL_HEIGHT - 48, 0xFF8294AC);
            }
        }
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int px = panelX();
        int py = panelY();
        int contentX = px + 164;

        if (bindTarget != null) {
            if (button >= 0 && button <= 7) {
                finishBind(MOUSE_BIND_BASE + button);
                return true;
            }
            return true;
        }

        if (button == 0) {
            int tabY = py + 68;
            if (mouseX >= px + 8 && mouseX <= px + 137) {
                for (Category category : Category.values()) {
                    int y = tabY + category.ordinal() * 42;
                    if (mouseY >= y && mouseY <= y + 37) {
                        selectedCategory = category;
                        previewModule = null;
                        moduleScroll = 0;
                        return true;
                    }
                }
            }

            if (previewModule != null) {
                int backY = py + PANEL_HEIGHT - 62;
                if (mouseX >= contentX - 7 && mouseX <= contentX + 125
                        && mouseY >= backY && mouseY <= backY + 25) {
                    previewModule = null;
                    return true;
                }
                return true;
            }
        }

        if (previewModule == null && (button == 0 || button == 1 || button == 2)) {
            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int firstCardY = py + 76;
            int end = Math.min(modules.size(), moduleScroll + VISIBLE_MODULES);
            for (int index = moduleScroll; index < end; index++) {
                int y = firstCardY + (index - moduleScroll) * 43;
                if (mouseX >= contentX - 7 && mouseX <= px + PANEL_WIDTH - 18
                        && mouseY >= y && mouseY <= y + 39) {
                    Module module = modules.get(index);
                    if (button == 2) bindTarget = module;
                    else if (button == 1) {
                        if (client != null) {
                            if ("interface".equals(module.getId())) {
                                client.setScreen(new InterfaceSettingsScreen(this));
                            } else {
                                client.setScreen(new ModuleSettingsScreen(this, module));
                            }
                        }
                    } else module.toggle();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (previewModule == null && bindTarget == null
                && mouseX >= panelX() + 150 && mouseX <= panelX() + PANEL_WIDTH
                && mouseY >= panelY() + 65 && mouseY <= panelY() + PANEL_HEIGHT - 45) {
            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int maxScroll = Math.max(0, modules.size() - VISIBLE_MODULES);
            moduleScroll = Math.max(0, Math.min(maxScroll,
                    moduleScroll + (amount < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindTarget != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindTarget = null;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                finishBind(-1);
                return true;
            }
            finishBind(keyCode);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }
}
