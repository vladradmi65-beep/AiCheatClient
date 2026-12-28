package dev.aicheatclient.gui;

import dev.aicheatclient.input.ModuleBindConfig;
import dev.aicheatclient.input.ModuleSettingsConfig;
import dev.aicheatclient.module.Category;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.module.ModuleSetting;
import dev.aicheatclient.render.Render2D;
import dev.aicheatclient.render.Palette;
import dev.aicheatclient.render.SnowEngine;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * ClickGUI: категории, список модулей и настройки в одном окне.
 * Размер подстраивается под GUI Scale.
 */
public final class ShaderGuiScreen extends Screen {
    private static final int MOUSE_BIND_BASE = 1000;
    private static final int SIDEBAR = 92;
    private int accent() { return Palette.forModule(selected); }
    private static final int TEXT = 0xFFF2F4FC;
    private static final int MUTED = 0xFF7F8AA6;
    private static final int CARD = 0xFF171C2C;
    private static final int CARD_HOVER = 0xFF20263A;

    /** Кликабельная зона; заполняется заново на каждом кадре. */
    private record Hit(int x, int y, int w, int h, IntConsumer action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> switchAnimation = new HashMap<>();
    private final List<Module> visibleModules = new ArrayList<>();
    private Category cachedCategory;
    private String cachedSearchQuery;
    private Module cachedDescriptionModule;
    private int cachedDescriptionWidth = -1;
    private String cachedDescription = "";
    private final long openedAt = System.currentTimeMillis();

    private Category category = Category.RENDER;
    private Module selected;
    private Module bindTarget;
    private ModuleSetting draggingSlider;
    private int sliderX;
    private int sliderWidth;
    private int moduleScroll;
    private int settingScroll;
    private int maxModuleScroll;
    private int maxSettingScroll;
    private String searchQuery = "";

    public ShaderGuiScreen() {
        super(Text.literal("AiCheatClient"));
        selected = ModuleManager.get("ambience");
    }

    public void showPreview(Module module) {
        category = module.getCategory();
        selected = module;
        bindTarget = null;
        settingScroll = 0;
    }

    private int panelWidth() { return Math.min(470, width - 12); }
    private int panelHeight() { return Math.min(286, height - 12); }
    private int panelX() { return (width - panelWidth()) / 2; }
    private int panelY() { return (height - panelHeight()) / 2; }
    private int listWidth() { return (panelWidth() - SIDEBAR) / 2; }

    private String trim(String value, int max) {
        if (textRenderer.getWidth(value) <= max) return value;
        return textRenderer.trimToWidth(value, Math.max(0, max - textRenderer.getWidth("..."))) + "...";
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        hits.clear();
        int px = panelX();
        int py = panelY();
        int pw = panelWidth();
        int ph = panelHeight();

        float open = Math.min(1.0F, (System.currentTimeMillis() - openedAt) / 180.0F);
        float ease = 1.0F - (1.0F - open) * (1.0F - open);
        Render2D.rect(matrices, 0, 0, width, height, ((int) (0x90 * ease) << 24) | 0x05070D);
        SnowEngine.render(matrices, width, height, delta);

        matrices.push();
        matrices.translate(width / 2.0, height / 2.0, 0.0);
        float scale = 0.90F + 0.10F * ease;
        matrices.scale(scale, scale, 1.0F);
        matrices.translate(-width / 2.0, -height / 2.0, 0.0);
        matrices.translate(0.0, (1.0F - ease) * 10.0F, 0.0);
        Render2D.roundRect(matrices, px + 2, py + 4, pw, ph, 9, 0x55000000);
        Render2D.roundRect(matrices, px, py, pw, ph, 9, 0xF50E111C);
        Render2D.roundOutline(matrices, px, py, pw, ph, 9, 0x35FFFFFF);

        drawSidebar(matrices, px, py, ph, mouseX, mouseY);
        drawModules(matrices, px + SIDEBAR, py, listWidth(), ph, mouseX, mouseY);
        drawSettings(matrices, px + SIDEBAR + listWidth(), py,
                pw - SIDEBAR - listWidth(), ph, mouseX, mouseY);
        if (bindTarget != null) drawBindOverlay(matrices, px, py, pw, ph);
        matrices.pop();
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawSidebar(MatrixStack m, int x, int y, int h, int mouseX, int mouseY) {
        Render2D.rect(m, x + SIDEBAR - 1, y + 10, 1, h - 20, 0x22FFFFFF);
        Render2D.roundRect(m, x + 10, y + 11, 18, 18, 5, accent());
        Render2D.centeredText(m, "AI", x + 19, y + 16, 0xFFFFFFFF);
        Render2D.text(m, "Client", x + 33, y + 16, TEXT);

        int rowY = y + 42;
        for (Category value : Category.values()) {
            boolean active = value == category;
            boolean hover = inside(mouseX, mouseY, x + 7, rowY, SIDEBAR - 14, 22);
            if (active || hover) {
                Render2D.roundRect(m, x + 7, rowY, SIDEBAR - 14, 22, 5,
                        active ? 0xFF222A45 : 0xFF171C2C);
            }
            if (active) Render2D.roundRect(m, x + 9, rowY + 5, 2, 12, 1, accent());
            String icon = value == Category.RENDER ? "R" : value == Category.INTERFACE ? "I" : "P";
            Render2D.roundRect(m, x + 15, rowY + 4, 14, 14, 4,
                    active ? accent() : 0xFF252B3A);
            Render2D.centeredText(m, icon, x + 22, rowY + 7, 0xFFFFFFFF);
            Render2D.text(m, value.getTitle(), x + 34, rowY + 7, active ? TEXT : MUTED);
            hits.add(new Hit(x + 7, rowY, SIDEBAR - 14, 22, button -> {
                category = value;
                moduleScroll = 0;
                settingScroll = 0;
                List<Module> modules = ModuleManager.getByCategory(value);
                selected = modules.isEmpty() ? null : modules.get(0);
            }));
            rowY += 25;
        }
        Render2D.text(m, "ЛКМ вкл", x + 10, y + h - 42, MUTED);
        Render2D.text(m, "ПКМ опции", x + 10, y + h - 30, MUTED);
        Render2D.text(m, "СКМ бинд", x + 10, y + h - 18, MUTED);
    }

    private void drawModules(MatrixStack m, int x, int y, int w, int h, int mouseX, int mouseY) {
        String query = searchQuery.trim().toLowerCase(java.util.Locale.ROOT);
        if (cachedCategory != category || !query.equals(cachedSearchQuery)) {
            visibleModules.clear();
            for (Module candidate : ModuleManager.getByCategory(category)) {
                if (query.isEmpty() || candidate.getName().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || candidate.getId().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || candidate.getDescription().toLowerCase(java.util.Locale.ROOT).contains(query)) {
                    visibleModules.add(candidate);
                }
            }
            cachedCategory = category;
            cachedSearchQuery = query;
            moduleScroll = 0;
        }
        List<Module> modules = visibleModules;
        Render2D.text(m, category.getTitle(), x + 10, y + 10, TEXT);
        Render2D.roundRect(m, x + 8, y + 25, w - 16, 18, 5, 0xFF10131D);
        Render2D.roundOutline(m, x + 8, y + 25, w - 16, 18, 5, 0x334B5877);
        Render2D.text(m, (searchQuery.isEmpty() ? "Поиск модулей..." : searchQuery), x + 14, y + 30,
                searchQuery.isEmpty() ? MUTED : TEXT);

        int rowHeight = 25;
        int visible = Math.max(1, (h - 57) / rowHeight);
        maxModuleScroll = Math.max(0, modules.size() - visible);
        moduleScroll = Math.max(0, Math.min(moduleScroll, maxModuleScroll));

        for (int i = moduleScroll; i < Math.min(modules.size(), moduleScroll + visible); i++) {
            Module module = modules.get(i);
            int rowY = y + 49 + (i - moduleScroll) * rowHeight;
            int rowX = x + 8;
            int rowW = w - 16;
            boolean hover = inside(mouseX, mouseY, rowX, rowY, rowW, rowHeight - 3);
            Render2D.roundRect(m, rowX, rowY, rowW, rowHeight - 3, 5, hover ? CARD_HOVER : CARD);
            if (module == selected) {
                Render2D.roundOutline(m, rowX, rowY, rowW, rowHeight - 3, 5, accent());
            }
            String bind = bindName(module);
            int bindWidth = bind.isEmpty() ? 0 : textRenderer.getWidth(bind) + 6;
            Render2D.text(m, trim(module.getName(), rowW - 38 - bindWidth), rowX + 8, rowY + 7,
                    module.isEnabled() ? TEXT : MUTED);
            if (!bind.isEmpty()) {
                Render2D.text(m, bind, rowX + rowW - 28 - bindWidth, rowY + 7, accent());
            }
            drawSwitch(m, module.getId(), rowX + rowW - 26, rowY + 6, module.isEnabled());
            hits.add(new Hit(rowX, rowY, rowW, rowHeight - 3, button -> {
                if (selected != module) settingScroll = 0;
                selected = module;
                if (button == 0) module.toggle();
                else if (button == 2) bindTarget = module;
            }));
        }
        drawScrollbar(m, x + w - 5, y + 49, visible * rowHeight - 3,
                moduleScroll, maxModuleScroll, visible, modules.size());
    }

    private void drawSettings(MatrixStack m, int x, int y, int w, int h, int mouseX, int mouseY) {
        int bx = x + 4;
        int bw = w - 12;
        Render2D.roundRect(m, bx, y + 8, bw, h - 16, 7, 0xFF121625);
        if (selected == null) return;

        Render2D.text(m, trim(selected.getName(), bw - 16), bx + 8, y + 15, TEXT);
        if (cachedDescriptionModule != selected || cachedDescriptionWidth != bw - 16) {
            cachedDescriptionModule = selected;
            cachedDescriptionWidth = bw - 16;
            cachedDescription = textRenderer.trimToWidth(selected.getDescription(), Math.max(0, bw - 22));
            if (!cachedDescription.equals(selected.getDescription())) cachedDescription += "...";
        }
        Render2D.text(m, cachedDescription, bx + 8, y + 29, MUTED);
        int cursor = y + 52;
        int bottom = y + h - 12;

        if ("interface".equals(selected.getId())) {
            button(m, bx + 8, cursor, bw - 16, "Редактор HUD", mouseX, mouseY, () -> {
                if (client != null) client.setScreen(new InterfaceSettingsScreen(this));
            });
            return;
        }

        List<ModuleSetting> settings = selected.getSettings();
        if (settings.isEmpty()) {
            Render2D.text(m, "Нет настроек", bx + 8, cursor + 4, MUTED);
            return;
        }
        // Максимальная прокрутка: сколько настроек помещается с конца списка.
        int used = 0;
        int firstFitting = settings.size();
        while (firstFitting > 0 && used + settingHeight(settings.get(firstFitting - 1)) <= bottom - cursor) {
            used += settingHeight(settings.get(--firstFitting));
        }
        maxSettingScroll = Math.min(firstFitting, settings.size() - 1);
        settingScroll = Math.max(0, Math.min(settingScroll, maxSettingScroll));

        for (int i = settingScroll; i < settings.size(); i++) {
            ModuleSetting setting = settings.get(i);
            int height = settingHeight(setting);
            if (cursor + height > bottom) break;
            drawSetting(m, setting, bx + 8, cursor, bw - 16, mouseX, mouseY);
            cursor += height;
        }
        if (maxSettingScroll > 0) {
            drawScrollbar(m, bx + bw - 4, y + 52, bottom - y - 52,
                    settingScroll, maxSettingScroll, settings.size() - maxSettingScroll, settings.size());
        }
    }

    private boolean isAmbienceChips(ModuleSetting setting) {
        return selected != null && "ambience".equals(selected.getId())
                && setting.getType() == ModuleSetting.Type.MODE;
    }

    private int settingHeight(ModuleSetting setting) {
        if (isAmbienceChips(setting)) return "time".equals(setting.getId()) ? 62 : 46;
        return setting.getType() == ModuleSetting.Type.SLIDER ? 26 : 20;
    }

    private void drawSetting(MatrixStack m, ModuleSetting setting, int x, int y, int w,
                             int mouseX, int mouseY) {
        if (isAmbienceChips(setting)) {
            drawChips(m, setting, x, y, w, mouseX, mouseY);
            return;
        }
        switch (setting.getType()) {
            case TOGGLE -> {
                Render2D.text(m, trim(setting.getLabel(), w - 24), x, y + 4, TEXT);
                drawSwitch(m, selected.getId() + "." + setting.getId(), x + w - 18, y + 3,
                        setting.getBoolean());
                hits.add(new Hit(x, y, w, 18, button -> adjust(setting, 1)));
            }
            case MODE -> {
                String value = trim(setting.getDisplayValue(), w / 2);
                Render2D.text(m, trim(setting.getLabel(), w / 2 - 4), x, y + 4, TEXT);
                Render2D.text(m, value, x + w - textRenderer.getWidth(value), y + 4, accent());
                hits.add(new Hit(x, y, w, 18, button -> adjust(setting, button == 1 ? -1 : 1)));
            }
            case SLIDER -> {
                String value = setting.getDisplayValue();
                int valueWidth = textRenderer.getWidth(value);
                Render2D.text(m, trim(setting.getLabel(), w - valueWidth - 6), x, y + 2, TEXT);
                Render2D.text(m, value, x + w - valueWidth, y + 2, accent());
                double range = setting.getMax() - setting.getMin();
                double progress = range <= 0 ? 0 : (setting.getNumber() - setting.getMin()) / range;
                Render2D.roundRect(m, x, y + 15, w, 4, 2, 0xFF2A3148);
                Render2D.roundRect(m, x, y + 15, (int) Math.round(w * progress), 4, 2, accent());
                Render2D.roundRect(m, x + (int) Math.round((w - 6) * progress), y + 14, 6, 6, 3, 0xFFFFFFFF);
                hits.add(new Hit(x, y + 11, w, 12, button -> {
                    if (button != 0) return;
                    draggingSlider = setting;
                    sliderX = x;
                    sliderWidth = w;
                }));
            }
        }
    }

    /** Погода и время суток в виде плиток. */
    private void drawChips(MatrixStack m, ModuleSetting setting, int x, int y, int w,
                           int mouseX, int mouseY) {
        boolean time = "time".equals(setting.getId());
        String[] values = time ? new String[]{"server", "day", "sunset", "night", "midnight"}
                : new String[]{"clear", "rain", "storm", "snow"};
        String[] labels = time ? new String[]{"Сервер", "День", "Закат", "Ночь", "Полночь"}
                : new String[]{"Ясно", "Дождь", "Гроза", "Снег"};
        Render2D.text(m, setting.getLabel(), x, y, MUTED);
        int chipWidth = (w - 4) / 2;
        for (int i = 0; i < values.length; i++) {
            String value = values[i];
            int cx = x + (i % 2) * (chipWidth + 4);
            int cy = y + 11 + (i / 2) * 16;
            int cw = i == values.length - 1 && i % 2 == 0 ? w : chipWidth;
            boolean active = value.equals(setting.getMode());
            boolean hover = inside(mouseX, mouseY, cx, cy, cw, 14);
            Render2D.roundRect(m, cx, cy, cw, 14, 4,
                    active ? accent() : hover ? CARD_HOVER : CARD);
            Render2D.centeredText(m, labels[i], cx + cw / 2, cy + 3, active ? 0xFFFFFFFF : MUTED);
            hits.add(new Hit(cx, cy, cw, 14, button -> {
                setting.load(value);
                ModuleSettingsConfig.save();
                // Выбор плитки сразу включает модуль, кроме "Сервер".
                if (!"server".equals(value)) selected.setEnabled(true);
            }));
        }
    }

    private void adjust(ModuleSetting setting, int direction) {
        setting.adjust(direction);
        ModuleSettingsConfig.save();
    }

    private void button(MatrixStack m, int x, int y, int w, String label,
                        int mouseX, int mouseY, Runnable action) {
        boolean hover = inside(mouseX, mouseY, x, y, w, 20);
        Render2D.roundRect(m, x, y, w, 20, 5, hover ? 0xFF929FFF : accent());
        Render2D.centeredText(m, label, x + w / 2, y + 6, 0xFFFFFFFF);
        hits.add(new Hit(x, y, w, 20, ignored -> action.run()));
    }

    private void drawSwitch(MatrixStack m, String key, int x, int y, boolean on) {
        float target = on ? 1.0F : 0.0F;
        float value = switchAnimation.getOrDefault(key, target);
        value += (target - value) * 0.25F;
        switchAnimation.put(key, value);
        Render2D.roundRect(m, x, y, 18, 10, 5, on ? accent() : 0xFF333B52);
        Render2D.roundRect(m, x + 1 + Math.round(value * 8), y + 1, 8, 8, 4, 0xFFFFFFFF);
    }

    private void drawScrollbar(MatrixStack m, int x, int y, int h, int scroll, int max,
                               int visible, int total) {
        if (max <= 0 || total <= 0) return;
        int thumb = Math.max(12, h * visible / total);
        Render2D.roundRect(m, x, y + (h - thumb) * scroll / max, 2, thumb, 1, 0x66FFFFFF);
    }

    private void drawBindOverlay(MatrixStack m, int x, int y, int w, int h) {
        Render2D.roundRect(m, x, y, w, h, 9, 0xE60A0C14);
        Render2D.centeredText(m, "Бинд: " + bindTarget.getName(), x + w / 2, y + h / 2 - 22, accent());
        Render2D.centeredText(m, "Нажми клавишу или кнопку мыши", x + w / 2, y + h / 2 - 4, TEXT);
        Render2D.centeredText(m, "DEL - убрать   ESC - отмена", x + w / 2, y + h / 2 + 14, MUTED);
    }

    private String bindName(Module module) {
        int code = module.getKeyCode();
        if (code < 0) return "";
        if (code >= MOUSE_BIND_BASE) return "M" + (code - MOUSE_BIND_BASE + 1);
        return trim(InputUtil.fromKeyCode(code, 0).getLocalizedText().getString().toUpperCase(), 40);
    }

    private void finishBind(int code) {
        bindTarget.setKeyCode(code);
        ModuleBindConfig.save();
        bindTarget = null;
    }

    private void updateSlider(double mouseX) {
        double progress = Math.max(0, Math.min(1, (mouseX - sliderX) / Math.max(1, sliderWidth)));
        draggingSlider.setNumber(draggingSlider.getMin()
                + progress * (draggingSlider.getMax() - draggingSlider.getMin()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (bindTarget != null) {
            finishBind(MOUSE_BIND_BASE + button);
            return true;
        }
        for (Hit hit : hits) {
            if (hit.contains(mouseX, mouseY)) {
                hit.action().accept(button);
                if (draggingSlider != null) updateSlider(mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingSlider == null) return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        updateSlider(mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null) {
            draggingSlider = null;
            ModuleSettingsConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int step = amount < 0 ? 1 : -1;
        if (mouseX < panelX() + SIDEBAR + listWidth()) {
            moduleScroll = Math.max(0, Math.min(maxModuleScroll, moduleScroll + step));
        } else {
            settingScroll = Math.max(0, Math.min(maxSettingScroll, settingScroll + step));
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (bindTarget == null && !Character.isISOControl(chr)) {
            searchQuery += chr;
            moduleScroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindTarget != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) bindTarget = null;
            else if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) finishBind(-1);
            else finishBind(keyCode);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            moduleScroll = 0;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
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
