package dev.rosesdlc.client.module;

public final class ClientModule {
    private final String name;
    private final ModuleCategory category;
    private final String description;
    private boolean enabled;
    private int keyCode;

    public ClientModule(String name, ModuleCategory category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    public String name() { return name; }
    public ModuleCategory category() { return category; }
    public String description() { return description; }
    public boolean enabled() { return enabled; }
    public int keyCode() { return keyCode; }
    public void setEnabled(boolean value) { enabled = value; }
    public void toggle() { enabled = !enabled; }
    public void setKeyCode(int value) { keyCode = value; }
}
