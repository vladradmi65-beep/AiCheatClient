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

public final class ModuleBindConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("aicheatclient-binds.properties");

    private ModuleBindConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            for (Module module : ModuleManager.getAll()) {
                String value = properties.getProperty(module.getId());
                if (value == null) {
                    continue;
                }
                try {
                    module.setKeyCode(Integer.parseInt(value));
                } catch (NumberFormatException exception) {
                    AiCheatClient.LOGGER.warn("Ignoring invalid keybind for {}", module.getId());
                }
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not load module keybinds.", exception);
        }
    }

    public static void save() {
        Properties properties = new Properties();
        for (Module module : ModuleManager.getAll()) {
            if (module.getKeyCode() >= 0) {
                properties.setProperty(module.getId(), Integer.toString(module.getKeyCode()));
            }
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "AiCheatClient module keybinds");
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not save module keybinds.", exception);
        }
    }
}
