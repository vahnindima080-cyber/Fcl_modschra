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
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rosezero.properties");
    private RoseZeroConfig() {}

    static Map<String, String> load() {
        Map<String, String> values = new HashMap<>();
        if (!Files.isRegularFile(FILE)) return values;
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            for (String key : properties.stringPropertyNames()) values.put(key, properties.getProperty(key));
        } catch (IOException ignored) {}
        return values;
    }

    static void save(Map<String, String> values) {
        Properties properties = new Properties();
        values.forEach(properties::setProperty);
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) { properties.store(writer, "ROSE / ZERO settings"); }
        } catch (IOException ignored) {}
    }
}
