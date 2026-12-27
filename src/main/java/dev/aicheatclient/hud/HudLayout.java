package dev.aicheatclient.hud;

import dev.aicheatclient.AiCheatClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Persistent HUD coordinates with viewport-safe accessors. */
public final class HudLayout {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("aicheatclient-hud.properties");
    private static final Map<String, Position> POSITIONS = new LinkedHashMap<>();
    private static final Map<String, Size> BOUNDS = new LinkedHashMap<>();

    static {
        BOUNDS.put("ambiencehud", new Size(220, 24));
        BOUNDS.put("watermark", new Size(250, 20));
        BOUNDS.put("coordinates", new Size(220, 20));
        BOUNDS.put("directionhud", new Size(110, 20));
        BOUNDS.put("biomehud", new Size(190, 20));
        BOUNDS.put("worldtimehud", new Size(160, 20));
        BOUNDS.put("pinghud", new Size(130, 20));
        BOUNDS.put("fps", new Size(90, 20));
        BOUNDS.put("targethud", new Size(190, 48));
        BOUNDS.put("cps", new Size(100, 20));
        BOUNDS.put("keystrokes", new Size(66, 66));
        BOUNDS.put("speedometer", new Size(170, 20));
        BOUNDS.put("armorhud", new Size(104, 30));
        BOUNDS.put("potionhud", new Size(220, 90));
        BOUNDS.put("totemcounter", new Size(84, 26));
        BOUNDS.put("cooldownhud", new Size(202, 64));
        BOUNDS.put("customcrosshair", new Size(16, 16));
        restoreDefaults();
    }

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
        POSITIONS.put("targethud", new Position(270, 38));
        POSITIONS.put("cps", new Position(8, 162));
        POSITIONS.put("keystrokes", new Position(8, 205));
        POSITIONS.put("speedometer", new Position(8, 280));
        POSITIONS.put("armorhud", new Position(270, 94));
        POSITIONS.put("potionhud", new Position(270, 132));
        POSITIONS.put("totemcounter", new Position(270, 232));
        POSITIONS.put("cooldownhud", new Position(370, 232));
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
        String key = id.toLowerCase(java.util.Locale.ROOT);
        if (!POSITIONS.containsKey(key)) return false;
        POSITIONS.put(key, new Position(Math.max(0, x), Math.max(0, y)));
        save();
        return true;
    }

    public static synchronized void movePreview(String id, int x, int y) {
        String key = id.toLowerCase(java.util.Locale.ROOT);
        if (!POSITIONS.containsKey(key)) return;
        POSITIONS.put(key, new Position(Math.max(0, x), Math.max(0, y)));
    }

    public static synchronized void resetAll() {
        restoreDefaults();
        save();
    }

    public static synchronized boolean reset(String id) {
        String key = id.toLowerCase(java.util.Locale.ROOT);
        if (!POSITIONS.containsKey(key)) return false;
        restoreOne(key);
        save();
        return true;
    }

    private static void restoreOne(String id) {
        Position defaults = defaultPosition(id);
        if (defaults != null) POSITIONS.put(id, defaults);
    }

    private static Position defaultPosition(String id) {
        return switch (id) {
            case "ambiencehud" -> new Position(270, 8);
            case "watermark" -> new Position(8, 8);
            case "coordinates" -> new Position(8, 30);
            case "directionhud" -> new Position(8, 52);
            case "biomehud" -> new Position(8, 74);
            case "worldtimehud" -> new Position(8, 96);
            case "pinghud" -> new Position(8, 118);
            case "fps" -> new Position(8, 140);
            case "targethud" -> new Position(270, 38);
            case "cps" -> new Position(8, 162);
            case "keystrokes" -> new Position(8, 205);
            case "speedometer" -> new Position(8, 280);
            case "armorhud" -> new Position(270, 94);
            case "potionhud" -> new Position(270, 132);
            case "totemcounter" -> new Position(270, 232);
            case "cooldownhud" -> new Position(370, 232);
            case "customcrosshair" -> new Position(8, 8);
            default -> null;
        };
    }

    public static synchronized int getX(String id) {
        Position position = POSITIONS.get(id);
        if (position == null) return 8;
        if ("customcrosshair".equals(id) && position.x == 8 && position.y == 8) return 8;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return position.x;
        int screenWidth = client.getWindow().getScaledWidth();
        Size size = BOUNDS.getOrDefault(id, new Size(180, 20));
        return clamp(position.x, 0, Math.max(0, screenWidth - size.width));
    }

    public static synchronized int getY(String id) {
        Position position = POSITIONS.get(id);
        if (position == null) return 8;
        if ("customcrosshair".equals(id) && position.x == 8 && position.y == 8) return 8;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return position.y;
        int screenHeight = client.getWindow().getScaledHeight();
        Size size = BOUNDS.getOrDefault(id, new Size(180, 20));
        return clamp(position.y, 0, Math.max(0, screenHeight - size.height));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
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

    private static final class Size {
        private final int width;
        private final int height;
        private Size(int width, int height) { this.width = width; this.height = height; }
    }
}