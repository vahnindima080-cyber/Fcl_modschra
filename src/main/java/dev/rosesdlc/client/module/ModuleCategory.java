package dev.rosesdlc.client.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    VISUALS("Visuals"),
    PLAYER("Player"),
    MISC("Miscellaneous");

    private final String title;
    ModuleCategory(String title) { this.title = title; }
    public String title() { return title; }
}
