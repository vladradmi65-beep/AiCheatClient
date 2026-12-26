package dev.aicheatclient.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        register("watermark", "Watermark", "AiCheatClient brand and live status.", Category.RENDER, true, true);
        register("coordinates", "Coordinates", "Player block coordinates.", Category.RENDER, true, false);
        register("fps", "FPS", "Live frames-per-second counter.", Category.RENDER, true, true);
        register("ambience", "Ambience", "Client-side clear, rain, storm and snow modes.", Category.RENDER, true, false);
        register("customhand", "CustomHand", "First-person hand animation styles.", Category.RENDER, false, false);
        register("claushat", "ClausHat", "Santa hat cosmetic render; replaces ChinaHat.", Category.RENDER, false, false);

        register("holyworldhelper", "HolyWorldHelper", "Quick commands and shortcuts for HolyWorld.", Category.MISC, true, false);
        register("funtimehelper", "FuntimeHelper", "Server-specific helper tools.", Category.MISC, false, false);
        register("reallyworldhelper", "ReallyWorldHelper", "Server-specific helper tools.", Category.MISC, false, false);

        register("triggerbot", "TriggerBot", "Combat feature slot.", Category.COMBAT, false, false);
        register("aimassist", "AimAssist", "Combat feature slot.", Category.COMBAT, false, false);
        register("killaura", "Killaura", "Combat feature slot.", Category.COMBAT, false, false);

        register("autosprint", "AutoSprint", "Sprint while moving forward.", Category.PLAYER, true, false);
        register("antiafk", "AntiAFK", "Idle reminder and activity indicator.", Category.PLAYER, false, false);
        register("fly", "Fly", "Movement module slot; requires server/game permission.", Category.PLAYER, false, false);

        register("automine", "AutoMine", "Mining helper slot.", Category.PVE, false, false);
        register("autofarm", "AutoFarm", "Crop farming helper slot.", Category.PVE, false, false);
        register("nuker", "Nuker", "Area mining module slot.", Category.PVE, false, false);
    }

    private static void register(String id, String name, String description, Category category,
                                 boolean implemented, boolean enabled) {
        MODULES.add(new Module(id, name, description, category, implemented, enabled));
    }

    public static List<Module> getAll() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public static Module get(String id) {
        for (Module module : MODULES) {
            if (module.getId().equalsIgnoreCase(id)) {
                return module;
            }
        }
        return null;
    }
}
