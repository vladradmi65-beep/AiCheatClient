package dev.aicheatclient.module;

import dev.aicheatclient.input.ModuleStateConfig;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Module {

    protected final MinecraftClient mc = MinecraftClient.getInstance();

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean implemented;
    private boolean enabled;
    private int keyCode = -1;

    private final List<ModuleSetting> settings = new ArrayList<>();

    public Module(String id, String name, String description, Category category,
                  boolean implemented, boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.implemented = implemented;
        this.enabled = enabled;
    }

    // ====== ЖИЗНЕННЫЙ ЦИКЛ ======

    /** Вызывается каждый клиентский тик, если модуль включён. Переопределяется в наследниках. */
    public void onTick() {
    }

    /** Вызывается при включении модуля. */
    public void onEnable() {
    }

    /** Вызывается при выключении модуля. */
    public void onDisable() {
    }

    // ====== НАСТРОЙКИ ======

    public Module addSetting(ModuleSetting setting) {
        settings.add(setting);
        return this;
    }

    public List<ModuleSetting> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    // ====== ХЕЛПЕРЫ ДЛЯ ЧТЕНИЯ НАСТРОЕК (использует килка и др.) ======

    public ModuleSetting getSetting(String id) {
        for (ModuleSetting s : settings) {
            if (s.getId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    public double getNumber(String id, double def) {
        ModuleSetting s = getSetting(id);
        return s == null ? def : s.getNumber();
    }

    public boolean getBoolean(String id, boolean def) {
        ModuleSetting s = getSetting(id);
        return s == null ? def : s.getBoolean();
    }

    public String getMode(String id, String def) {
        ModuleSetting s = getSetting(id);
        if (s == null) return def;
        String m = s.getMode();
        return m.isEmpty() ? def : m;
    }

    // ====== ВКЛ/ВЫКЛ ======

    public boolean isEnabled() {
        return enabled;
    }

    /** Load persisted state without firing lifecycle hooks during startup. */
    public void loadEnabled(boolean value) {
        this.enabled = value;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public void setEnabled(boolean value) {
        if (this.enabled == value) return;
        this.enabled = value;
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
        ModuleStateConfig.save();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    // ====== ГЕТТЕРЫ ======

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isImplemented() {
        return implemented;
    }
}
