package dev.aicheatclient.module;

public enum Category {
    PLAYER("Player"),
    COMBAT("Combat"),
    RENDER("Render"),
    INTERFACE("Interface");

    private final String name;

    Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Display label used by the ClickGUI and module preview. */
    public String getTitle() {
        return name;
    }
}
