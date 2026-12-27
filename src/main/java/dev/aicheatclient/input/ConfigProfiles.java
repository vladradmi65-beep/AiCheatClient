package dev.aicheatclient.input;

import dev.aicheatclient.AiCheatClient;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.module.ModuleSetting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Named local profiles for module toggles, settings and keybinds. */
public final class ConfigProfiles {
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("aicheatclient").resolve("profiles");
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,24}");

    private ConfigProfiles() { }

    public static boolean save(String name) {
        Path file = profilePath(name);
        if (file == null) return false;
        Properties values = new Properties();
        for (Module module : ModuleManager.getAll()) {
            String prefix = module.getId() + ".";
            values.setProperty(prefix + "enabled", Boolean.toString(module.isEnabled()));
            values.setProperty(prefix + "bind", Integer.toString(module.getKeyCode()));
            for (ModuleSetting setting : module.getSettings()) {
                values.setProperty(prefix + "setting." + setting.getId(), setting.serialize());
            }
        }
        try {
            Files.createDirectories(DIRECTORY);
            try (OutputStream output = Files.newOutputStream(file)) {
                values.store(output, "AiCheatClient profile: " + name);
            }
            return true;
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not save profile {}.", name, exception);
            return false;
        }
    }

    public static boolean load(String name) {
        Path file = profilePath(name);
        if (file == null || !Files.isRegularFile(file)) return false;
        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            values.load(input);
            for (Module module : ModuleManager.getAll()) {
                String prefix = module.getId() + ".";
                String enabled = values.getProperty(prefix + "enabled");
                if ("true".equalsIgnoreCase(enabled) || "false".equalsIgnoreCase(enabled)) {
                    module.loadEnabled(Boolean.parseBoolean(enabled));
                }
                String bind = values.getProperty(prefix + "bind");
                if (bind != null) {
                    try { module.setKeyCode(Integer.parseInt(bind)); }
                    catch (NumberFormatException ignored) { }
                }
                for (ModuleSetting setting : module.getSettings()) {
                    setting.load(values.getProperty(prefix + "setting." + setting.getId()));
                }
            }
            ModuleStateConfig.save();
            ModuleSettingsConfig.save();
            ModuleBindConfig.save();
            return true;
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not load profile {}.", name, exception);
            return false;
        }
    }

    public static boolean delete(String name) {
        Path file = profilePath(name);
        if (file == null) return false;
        try { return Files.deleteIfExists(file); }
        catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not delete profile {}.", name, exception);
            return false;
        }
    }

    public static List<String> list() {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(DIRECTORY)) return names;
        try (Stream<Path> files = Files.list(DIRECTORY)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".properties"))
                    .map(path -> path.getFileName().toString().replaceFirst("\\.properties$", ""))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(names::add);
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not list profiles.", exception);
        }
        return names;
    }

    private static Path profilePath(String name) {
        if (name == null || !NAME.matcher(name).matches()) return null;
        return DIRECTORY.resolve(name + ".properties");
    }
}
