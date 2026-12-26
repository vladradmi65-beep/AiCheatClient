package dev.aicheatclient.module;

public enum Category {
    RENDER("Render"),
    MISC("Misc"),
    COMBAT("Combat"),
    PLAYER("Player"),
    PVE("PVE");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
