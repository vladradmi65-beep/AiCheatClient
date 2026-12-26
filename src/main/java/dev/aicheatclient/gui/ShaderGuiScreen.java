package dev.aicheatclient.gui;

import dev.aicheatclient.module.Category;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.List;

public final class ShaderGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 610;
    private static final int PANEL_HEIGHT = 370;
    private Category selectedCategory = Category.RENDER;
    private Module previewModule;

    public ShaderGuiScreen() {
        super(Text.literal("AiCheatClient"));
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return (height - PANEL_HEIGHT) / 2;
    }

    public void showPreview(Module module) {
        this.selectedCategory = module.getCategory();
        this.previewModule = module;
    }

    private void drawFrame(MatrixStack matrices, int px, int py) {
        Render2D.rect(matrices, 0, 0, width, height, 0xB9090D16);
        Render2D.rect(matrices, px, py, PANEL_WIDTH, PANEL_HEIGHT, 0xF0121826);
        Render2D.rect(matrices, px, py, PANEL_WIDTH, 2, 0xFF6DBBFF);
        Render2D.rect(matrices, px, py + 2, 142, PANEL_HEIGHT - 2, 0xFF101827);
        Render2D.rect(matrices, px + 141, py + 2, 1, PANEL_HEIGHT - 2, 0xFF263449);

        Render2D.text(matrices, "AI", px + 18, py + 19, 0xFF70C7FF);
        Render2D.text(matrices, "CHEAT CLIENT", px + 43, py + 19, 0xFFF2F5FB);
        Render2D.text(matrices, "CUSTOM CLIENT  /  1.19.2", px + 18, py + 39, 0xFF8796AC);

        int tabY = py + 73;
        for (Category category : Category.values()) {
            boolean active = category == selectedCategory;
            int y = tabY + category.ordinal() * 42;
            if (active) {
                Render2D.rect(matrices, px + 10, y - 5, 122, 32, 0xFF253B56);
                Render2D.rect(matrices, px + 10, y - 5, 2, 32, 0xFF70C7FF);
            }
            Render2D.text(matrices, category.getTitle(), px + 23, y + 5,
                    active ? 0xFFFFFFFF : 0xFF9EACC0);
        }

        Render2D.text(matrices, "RIGHT SHIFT  -  close / open",
                px + 18, py + PANEL_HEIGHT - 25, 0xFF77869B);
        Render2D.text(matrices, "ESC  -  close",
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

        if (previewModule != null) {
            Render2D.text(matrices, "LIVE UI PREVIEW", contentX, py + 44, 0xFF8796AC);
            ModulePreviewRenderer.render(matrices, contentX - 7, py + 70,
                    PANEL_WIDTH - 181, 226, previewModule);
            int backY = py + PANEL_HEIGHT - 62;
            boolean hovered = mouseX >= contentX - 7 && mouseX <= contentX + 125
                    && mouseY >= backY && mouseY <= backY + 25;
            Render2D.rect(matrices, contentX - 7, backY, 132, 25,
                    hovered ? 0xFF2D4968 : 0xFF20334A);
            Render2D.text(matrices, "BACK TO MODULES",
                    contentX + 5, backY + 8, 0xFFF4F7FF);
        } else {
            Render2D.text(matrices, "Feature modules", contentX, py + 44, 0xFF8796AC);
            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int cardY = py + 76;
            for (int i = 0; i < modules.size(); i++) {
                Module module = modules.get(i);
                int y = cardY + i * 54;
                boolean hovered = mouseX >= contentX - 7 && mouseX <= px + PANEL_WIDTH - 18
                        && mouseY >= y && mouseY <= y + 43;

                Render2D.rect(matrices, contentX - 7, y, PANEL_WIDTH - 181, 43,
                        hovered ? 0xFF202D40 : 0xFF192333);
                Render2D.text(matrices, module.getName(), contentX + 6, y + 7, 0xFFF1F5FC);
                Render2D.text(matrices, module.getDescription(), contentX + 6, y + 23, 0xFF8D9BB0);

                String state = module.isImplemented()
                        ? (module.isEnabled() ? "ON" : "OFF")
                        : "SOON";
                int stateColor = !module.isImplemented() ? 0xFF7C8799
                        : (module.isEnabled() ? 0xFF73D6A2 : 0xFFEC9A8D);
                Render2D.text(matrices, state, px + PANEL_WIDTH - 73, y + 15, stateColor);
                if (hovered) {
                    Render2D.text(matrices, "LMB: toggle   RMB: settings",
                            contentX + 6, y + 34, 0xFF70C7FF);
                }
            }
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int px = panelX();
        int py = panelY();
        int contentX = px + 164;

        if (button == 0) {
            int tabY = py + 68;
            if (mouseX >= px + 8 && mouseX <= px + 137) {
                for (Category category : Category.values()) {
                    int y = tabY + category.ordinal() * 42;
                    if (mouseY >= y && mouseY <= y + 37) {
                        selectedCategory = category;
                        previewModule = null;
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

        if (previewModule == null && (button == 0 || button == 1)) {
            List<Module> modules = ModuleManager.getByCategory(selectedCategory);
            int firstCardY = py + 76;
            for (int i = 0; i < modules.size(); i++) {
                int y = firstCardY + i * 54;
                if (mouseX >= contentX - 7 && mouseX <= px + PANEL_WIDTH - 18
                        && mouseY >= y && mouseY <= y + 43) {
                    Module module = modules.get(i);
                    if (button == 1) {
                        if (client != null) {
                            client.setScreen(new ModuleSettingsScreen(this, module));
                        }
                    } else {
                        module.toggle();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(null);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
