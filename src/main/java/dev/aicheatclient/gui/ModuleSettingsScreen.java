package dev.aicheatclient.gui;

import dev.aicheatclient.input.ModuleSettingsConfig;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleSetting;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.Palette;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ModuleSettingsScreen extends Screen {
    private final ShaderGuiScreen parent;
    private final Module module;

    public ModuleSettingsScreen(ShaderGuiScreen parent, Module module) {
        super(Text.literal(module.getName() + " Settings"));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        int buttonWidth = 150;
        int x = width / 2 - buttonWidth / 2;
        int y = height / 2 + 150;
        addDrawableChild(ButtonWidget.builder(Text.literal("Предпросмотр"), button -> {
                    parent.showPreview(module);
                    client.setScreen(parent);
                }).dimensions(x - 78, y, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button -> client.setScreen(parent))
                .dimensions(x + 78, y, buttonWidth, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();
        int panelWidth = 470;
        int panelHeight = 360;
        int x = width / 2 - panelWidth / 2;
        int y = height / 2 - panelHeight / 2;

        Render2D.rect(matrices, 0, 0, width, height, 0xC9090D16);
        Render2D.rect(matrices, x, y, panelWidth, panelHeight, 0xF0121826);
        int accent = Palette.forModule(module);
        Render2D.rect(matrices, x, y, panelWidth, 2, accent);
        Render2D.text(matrices, module.getName(), x + 22, y + 17, 0xFFF4F7FF);
        Render2D.text(matrices, module.getCategory().getTitle().toUpperCase(),
                x + 22, y + 37, accent);
        Render2D.text(matrices, module.getDescription(), x + 22, y + 58, 0xFFB0BDCF);

        String status = module.isImplemented()
                ? (module.isEnabled() ? "Включён" : "Выключен") : "Пока не реализовано";
        Render2D.text(matrices, "СОСТОЯНИЕ  " + status, x + 22, y + 77,
                module.isImplemented() ? 0xFF73D6A2 : 0xFFECBA80);

        int rowY = y + 101;
        int index = 0;
        for (ModuleSetting setting : module.getSettings()) {
            int currentY = rowY + index * 32;
            boolean hovered = mouseX >= x + 16 && mouseX <= x + panelWidth - 16
                    && mouseY >= currentY && mouseY <= currentY + 27;
            Render2D.rect(matrices, x + 16, currentY, panelWidth - 32, 27,
                    hovered ? 0xFF26374C : 0xFF1A2738);
            Render2D.text(matrices, setting.getLabel(), x + 26, currentY + 4, 0xFFF2F6FC);
            Render2D.text(matrices, setting.getDescription(), x + 26, currentY + 16, 0xFF8796AC);
            String value = setting.getDisplayValue();
            int valueWidth = client.textRenderer.getWidth(value);
            Render2D.rect(matrices, x + panelWidth - 88, currentY + 5, 58, 17, (accent & 0xFF000000) | ((accent >> 1) & 0x007F7F7F));
            Render2D.text(matrices, value, x + panelWidth - 59 - valueWidth / 2,
                    currentY + 9, accent);
            index++;
        }

        if (module.getSettings().isEmpty()) {
            Render2D.text(matrices, "No configurable settings are exposed for this module.",
                    x + 22, y + 112, 0xFF91A0B7);
        }
        Render2D.text(matrices, "ЛКМ: изменить     ПКМ: изменить в обратную сторону",
                x + 22, y + panelHeight - 33, 0xFF8796AC);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 || button == 1) {
            int panelHeight = 360;
            int y = height / 2 - panelHeight / 2;
            int rowY = y + 101;
            int index = 0;
            for (ModuleSetting setting : module.getSettings()) {
                int currentY = rowY + index * 32;
                if (mouseX >= width / 2 - 235 && mouseX <= width / 2 + 235
                        && mouseY >= currentY && mouseY <= currentY + 27) {
                    setting.adjust(button == 1 ? -1 : 1);
                    ModuleSettingsConfig.save();
                    return true;
                }
                index++;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
