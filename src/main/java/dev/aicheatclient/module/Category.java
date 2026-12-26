package dev.aicheatclient.module;

public enum Category {
    RENDER("Визуалы"),
    INTERFACE("Интерфейс"),
    PLAYER("Игрок");

    private final String title;

    Category(String title) { this.title = title; }
    public String getTitle() { return title; }
}
