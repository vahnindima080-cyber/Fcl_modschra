package dev.rosezero.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

final class RoseZeroConfig {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("rosezero.properties");

    private RoseZeroConfig() {}

    static Map<String, Boolean> load() {
        Map<String, Boolean> values = new HashMap<>();
        if (!Files.isRegularFile(FILE)) return values;

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            for (String key : properties.stringPropertyNames()) {
                values.put(key, Boolean.parseBoolean(properties.getProperty(key)));
            }
        } catch (IOException ignored) {
            // Keep defaults if the config cannot be read.
        }
        return values;
    }

    static void save(Map<String, Boolean> values) {
        Properties properties = new Properties();
        values.forEach((key, value) -> properties.setProperty(key, Boolean.toString(value)));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "ROSE / ZERO settings");
            }
        } catch (IOException ignored) {
            // The game remains usable if storage is unavailable.
        }
    }
}
