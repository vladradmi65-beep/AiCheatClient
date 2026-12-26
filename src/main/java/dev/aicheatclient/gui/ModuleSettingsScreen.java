package dev.aicheatclient.gui;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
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
        int y = height / 2 + 55;

        addDrawableChild(new ButtonWidget(x - 78, y, buttonWidth, 20,
                Text.literal("Preview"), button -> {
                    parent.showPreview(module);
                    client.setScreen(parent);
                }));
        addDrawableChild(new ButtonWidget(x + 78, y, buttonWidth, 20,
                Text.literal("Back"), button -> client.setScreen(parent)));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        int panelWidth = 430;
        int panelHeight = 230;
        int x = width / 2 - panelWidth / 2;
        int y = height / 2 - panelHeight / 2;

        Render2D.rect(matrices, 0, 0, width, height, 0xC9090D16);
        Render2D.rect(matrices, x, y, panelWidth, panelHeight, 0xF0121826);
        Render2D.rect(matrices, x, y, panelWidth, 2, 0xFF6DBBFF);
        Render2D.text(matrices, module.getName(), x + 22, y + 24, 0xFFF4F7FF);
        Render2D.text(matrices, module.getCategory().getTitle().toUpperCase(),
                x + 22, y + 44, 0xFF70C7FF);
        Render2D.text(matrices, module.getDescription(), x + 22, y + 77, 0xFFB0BDCF);

        String status = module.isImplemented()
                ? (module.isEnabled() ? "Enabled" : "Disabled")
                : "Not implemented yet";
        Render2D.text(matrices, "Status: " + status, x + 22, y + 111,
                module.isImplemented() ? 0xFF73D6A2 : 0xFFECBA80);

        String bind = "None";
        if (module.getKeyCode() >= 1000) {
            int mouse = module.getKeyCode() - 1000;
            bind = mouse == GLFW.GLFW_MOUSE_BUTTON_LEFT ? "M1"
                    : mouse == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? "M2"
                    : mouse == GLFW.GLFW_MOUSE_BUTTON_MIDDLE ? "M3" : "M" + (mouse + 1);
        } else if (module.getKeyCode() >= 0) {
            bind = InputUtil.fromKeyCode(module.getKeyCode(), 0).getLocalizedText().getString();
        }
        Render2D.text(matrices, "Bind: " + bind, x + 22, y + 137, 0xFF70C7FF);
        Render2D.text(matrices, "MMB on the module card to change its bind.",
                x + 22, y + 157, 0xFF8796AC);
        Render2D.text(matrices, "Preview shows the module's visual demo in its category.",
                x + 22, y + 177, 0xFF65758C);
        super.render(matrices, mouseX, mouseY, delta);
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
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
