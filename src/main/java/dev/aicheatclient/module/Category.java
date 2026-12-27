package dev.aicheatclient.module;

public enum Category {
    PLAYER("Player"),
    RENDER("Render"),
    INTERFACE("Interface");

    private final String name;

    Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
