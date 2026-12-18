package dev.rosesdlc.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() {}

    public static void registerDefaults() {
        if (initialized) return;
        initialized = true;
        add(ModuleCategory.COMBAT, "Attack Aura", "Not implemented: automated player targeting/attacking is excluded.");
        add(ModuleCategory.COMBAT, "Auto Explosion", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Auto Swap", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Auto Totem", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Hit Boxes", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "No Friend Damage", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "No Slot Change", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "No Velocity", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Packet Criticals", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Trigger Bot", "Not implemented: automated attacking is excluded.");
        add(ModuleCategory.COMBAT, "WTap", "Configuration placeholder.");
        add(ModuleCategory.COMBAT, "Web Trap", "Configuration placeholder.");

        addAll(ModuleCategory.MOVEMENT, "No Jump Delay", "No Push", "No Slow", "No Web", "Speed", "Sprint", "Strafe", "Super Firework", "Target Strafe", "Timer", "Wall Climb", "Water Leave");
        addAll(ModuleCategory.VISUALS, "Prediction", "Removals", "See Invisibles", "Shulker Preview", "Spawner Scanner", "Sword Animations", "Tags", "Third Person", "Tracers", "Trails", "Trajectory", "View Model");
        addAll(ModuleCategory.PLAYER, "Auto Respawn", "Auto Tool", "Blink", "Click Pearl", "Fast Break", "Fast Exp", "Item Release", "Item Scroller", "Lock Slots", "No Entity Trace", "No Interact", "Nuker");
        addAll(ModuleCategory.MISC, "Open Walls", "Party Point", "Potion Tracker", "Really World Helper", "SRPSpoofer", "Scoreboard Health", "Streamer Mode", "Tape Mouse", "Tick Rate Sync", "Toggle Sounds", "Use Tracker", "Voice Chat");
    }

    private static void add(ModuleCategory category, String name, String description) {
        MODULES.add(new ClientModule(name, category, description));
    }

    private static void addAll(ModuleCategory category, String... names) {
        for (String name : names) add(category, name, "Client module placeholder; implementation pending.");
    }

    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }
    public static List<ClientModule> in(ModuleCategory category) {
        return MODULES.stream().filter(module -> module.category() == category).toList();
    }
    public static ClientModule find(String name) {
        return MODULES.stream().filter(module -> module.name().equals(name)).findFirst().orElse(null);
    }
}
