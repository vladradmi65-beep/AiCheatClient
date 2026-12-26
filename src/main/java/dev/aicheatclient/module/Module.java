package dev.aicheatclient.module;

import dev.aicheatclient.input.ModuleStateConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean implemented;
    private final List<ModuleSetting> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode = -1;

    public Module(String id, String name, String description, Category category,
                  boolean implemented, boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.implemented = implemented;
        this.enabled = implemented && enabled;
    }

    public Module addSetting(ModuleSetting setting) { settings.add(setting); return this; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isImplemented() { return implemented; }
    public boolean isEnabled() { return enabled; }
    public int getKeyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }

    public List<ModuleSetting> getSettings() { return Collections.unmodifiableList(settings); }

    public ModuleSetting getSetting(String id) {
        for (ModuleSetting setting : settings) if (setting.getId().equalsIgnoreCase(id)) return setting;
        return null;
    }

    public double getNumber(String id, double fallback) {
        ModuleSetting setting = getSetting(id);
        return setting == null ? fallback : setting.getNumber();
    }

    public boolean getBoolean(String id, boolean fallback) {
        ModuleSetting setting = getSetting(id);
        return setting == null ? fallback : setting.getBoolean();
    }

    public String getMode(String id, String fallback) {
        ModuleSetting setting = getSetting(id);
        return setting == null ? fallback : setting.getMode();
    }

    public void setEnabled(boolean enabled) {
        if (implemented && this.enabled != enabled) {
            this.enabled = enabled;
            ModuleStateConfig.save();
        }
    }

    public void loadEnabled(boolean enabled) {
        this.enabled = implemented && enabled;
    }

    public void toggle() {
        if (implemented) setEnabled(!enabled);
    }
}
