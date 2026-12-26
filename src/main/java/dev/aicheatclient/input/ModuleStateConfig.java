package dev.aicheatclient.input;

import dev.aicheatclient.AiCheatClient;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ModuleStateConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("aicheatclient-modules.properties");

    private ModuleStateConfig() { }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            for (Module module : ModuleManager.getAll()) {
                String value = properties.getProperty(module.getId());
                if ("true".equalsIgnoreCase(value)) module.loadEnabled(true);
                else if ("false".equalsIgnoreCase(value)) module.loadEnabled(false);
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not load module states.", exception);
        }
    }

    public static void save() {
        Properties properties = new Properties();
        for (Module module : ModuleManager.getAll()) {
            properties.setProperty(module.getId(), Boolean.toString(module.isEnabled()));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "AiCheatClient module states");
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not save module states.", exception);
        }
    }
}
