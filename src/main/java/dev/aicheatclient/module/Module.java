package dev.aicheatclient.module;

public final class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final boolean implemented;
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

    public boolean isEnabled() {
        return enabled;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public void setEnabled(boolean enabled) {
        if (implemented) {
            this.enabled = enabled;
        }
    }

    public void toggle() {
        if (implemented) {
            enabled = !enabled;
        }
    }
}
