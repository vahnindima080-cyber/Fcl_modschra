package dev.rosesdlc.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.rosesdlc.client.module.ClientModule;
import dev.rosesdlc.client.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rosesdlc.json");

    private ClientConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            Map<String, Entry> entries = GSON.fromJson(reader, Map.class);
            if (entries == null) return;
            entries.forEach((name, raw) -> {
                ClientModule module = ModuleManager.find(name);
                if (module != null && raw instanceof Map<?, ?> data) {
                    Object enabled = data.get("enabled");
                    Object bind = data.get("keyCode");
                    if (enabled instanceof Boolean value) module.setEnabled(value);
                    if (bind instanceof Number value) module.setKeyCode(value.intValue());
                }
            });
        } catch (Exception exception) {
            System.err.println("[ROSESDLC] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Map<String, Entry> entries = new LinkedHashMap<>();
            for (ClientModule module : ModuleManager.all()) {
                entries.put(module.name(), new Entry(module.enabled(), module.keyCode()));
            }
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(entries, writer);
            }
        } catch (Exception exception) {
            System.err.println("[ROSESDLC] Could not save config: " + exception.getMessage());
        }
    }

    private record Entry(boolean enabled, int keyCode) {}
}
