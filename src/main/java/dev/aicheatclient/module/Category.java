package dev.aicheatclient.module;

public enum Category {
    RENDER("Render"),
    PLAYER("Player");

    private final String title;

    Category(String title) { this.title = title; }
    public String getTitle() { return title; }
}
