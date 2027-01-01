package dev.aicheatclient.gui;

import dev.aicheatclient.render.Render2D;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class MainMenuScreen extends Screen {
    private final Screen parent;

    public MainMenuScreen(Screen parent) {
        super(Text.literal("AiCheatClient — Главное меню"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 210;
        int x = width / 2 - buttonWidth / 2;
        int y = height / 2 - 4;

        addDrawableChild(ButtonWidget.builder(Text.literal("Одиночная игра"),
                button -> client.setScreen(new SelectWorldScreen(this))).dimensions(x, y, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сетевая игра"),
                button -> client.setScreen(new MultiplayerScreen(this))).dimensions(x, y + 26, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Настройки"),
                button -> client.setScreen(new OptionsScreen(this, client.options))).dimensions(x, y + 52, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"),
                button -> client.setScreen(parent)).dimensions(x, y + 78, buttonWidth, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();
        int panelWidth = 500;
        int panelHeight = 350;
        int x = width / 2 - panelWidth / 2;
        int y = height / 2 - panelHeight / 2;

        Render2D.rect(matrices, 0, 0, width, height, 0xE9080D18);
        Render2D.glassPanel(matrices, x, y, panelWidth, panelHeight, 0xFFFFD27A);
        Render2D.rect(matrices, x, y, panelWidth, 3, 0xFFB82F45);
        Render2D.rect(matrices, x + 18, y + 18, 3, panelHeight - 36, 0xFF72D69A);

        Render2D.centeredText(matrices, "AiCheatClient", width / 2, y + 42, 0xFFF4F7FF);
        Render2D.centeredText(matrices, "НОВОГОДНЕЕ ИЗДАНИЕ", width / 2, y + 63, 0xFF70C7FF);
        Render2D.centeredText(matrices, "Minecraft 1.19.2  |  Fabric", width / 2, y + 91, 0xFF91A0B7);
        Render2D.text(matrices, "ИГРА", x + 34, y + 139, 0xFF91A0B7);
        Render2D.text(matrices, "Стеклянный интерфейс  /  Зимняя тема", x + 34, y + panelHeight - 30,
                0xFF73839A);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
