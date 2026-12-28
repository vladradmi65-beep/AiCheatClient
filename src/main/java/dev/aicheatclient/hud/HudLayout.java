package dev.aicheatclient.hud;

import dev.aicheatclient.AiCheatClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class HudLayout {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("aicheatclient-hud.properties");
    private static final Map<String, Position> POSITIONS = new LinkedHashMap<>();

    static { restoreDefaults(); }
    private HudLayout() { }

    private static void restoreDefaults() {
        POSITIONS.clear();
        POSITIONS.put("ambiencehud", new Position(270, 8));
        POSITIONS.put("watermark", new Position(8, 8));
        POSITIONS.put("coordinates", new Position(8, 30));
        POSITIONS.put("directionhud", new Position(8, 52));
        POSITIONS.put("biomehud", new Position(8, 74));
        POSITIONS.put("worldtimehud", new Position(8, 96));
        POSITIONS.put("pinghud", new Position(8, 118));
        POSITIONS.put("fps", new Position(8, 140));
        POSITIONS.put("targethud", new Position(8, 164));
        POSITIONS.put("cps", new Position(8, 120));
        POSITIONS.put("keystrokes", new Position(8, 380));
        POSITIONS.put("speedometer", new Position(8, 460));
        POSITIONS.put("armorhud", new Position(8, 220));
        POSITIONS.put("potionhud", new Position(8, 258));
        POSITIONS.put("totemcounter", new Position(8, 338));
        POSITIONS.put("cooldownhud", new Position(100, 338));
        POSITIONS.put("customcrosshair", new Position(8, 8));
    }

    public static synchronized void load() {
        restoreDefaults();
        if (!Files.exists(FILE)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            for (Map.Entry<String, Position> entry : POSITIONS.entrySet()) {
                String id = entry.getKey();
                Position defaults = entry.getValue();
                int x = parse(properties.getProperty(id + ".x"), defaults.x);
                int y = parse(properties.getProperty(id + ".y"), defaults.y);
                entry.setValue(new Position(x, y));
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not load HUD layout.", exception);
        }
    }

    private static int parse(String value, int fallback) {
        if (value == null) return fallback;
        try { return Math.max(0, Integer.parseInt(value)); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public static synchronized boolean move(String id, int x, int y) {
        String key = id.toLowerCase();
        if (!POSITIONS.containsKey(key)) return false;
        POSITIONS.put(key, new Position(Math.max(0, x), Math.max(0, y)));
        save();
        return true;
    }

    public static synchronized void movePreview(String id, int x, int y) {
        String key = id.toLowerCase();
        if (!POSITIONS.containsKey(key)) return;
        POSITIONS.put(key, new Position(Math.max(0, x), Math.max(0, y)));
    }

    public static synchronized void resetAll() {
        restoreDefaults();
        save();
    }

    public static synchronized boolean reset(String id) {
        String key = id.toLowerCase();
        if (!POSITIONS.containsKey(key)) return false;
        restoreOne(key);
        save();
        return true;
    }

    private static void restoreOne(String id) {
        switch (id) {
            case "ambiencehud" -> POSITIONS.put(id, new Position(270, 8));
            case "watermark" -> POSITIONS.put(id, new Position(8, 8));
            case "coordinates" -> POSITIONS.put(id, new Position(8, 30));
            case "directionhud" -> POSITIONS.put(id, new Position(8, 52));
            case "biomehud" -> POSITIONS.put(id, new Position(8, 74));
            case "worldtimehud" -> POSITIONS.put(id, new Position(8, 96));
            case "pinghud" -> POSITIONS.put(id, new Position(8, 118));
            case "fps" -> POSITIONS.put(id, new Position(8, 140));
            case "targethud" -> POSITIONS.put(id, new Position(8, 164));
            case "cps" -> POSITIONS.put(id, new Position(8, 120));
            case "keystrokes" -> POSITIONS.put(id, new Position(8, 380));
            case "speedometer" -> POSITIONS.put(id, new Position(8, 460));
            case "armorhud" -> POSITIONS.put(id, new Position(8, 220));
            case "potionhud" -> POSITIONS.put(id, new Position(8, 258));
            case "totemcounter" -> POSITIONS.put(id, new Position(8, 338));
            case "cooldownhud" -> POSITIONS.put(id, new Position(100, 338));
            case "customcrosshair" -> POSITIONS.put(id, new Position(8, 8));
            default -> { }
        }
    }

    public static synchronized int getX(String id) {
        Position position = POSITIONS.get(id);
        return position == null ? 8 : position.x;
    }

    public static synchronized int getY(String id) {
        Position position = POSITIONS.get(id);
        return position == null ? 8 : position.y;
    }

    public static synchronized Set<String> getIds() { return Set.copyOf(POSITIONS.keySet()); }

    public static synchronized void save() {
        Properties properties = new Properties();
        for (Map.Entry<String, Position> entry : POSITIONS.entrySet()) {
            properties.setProperty(entry.getKey() + ".x", Integer.toString(entry.getValue().x));
            properties.setProperty(entry.getKey() + ".y", Integer.toString(entry.getValue().y));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "AiCheatClient HUD positions");
            }
        } catch (IOException exception) {
            AiCheatClient.LOGGER.warn("Could not save HUD layout.", exception);
        }
    }

    private static final class Position {
        private final int x;
        private final int y;
        private Position(int x, int y) { this.x = x; this.y = y; }
    }
}
