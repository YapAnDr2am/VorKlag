package dev.vorklag.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    RENDER("Render"),
    CLIENT("Client");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
