package dev.aicheatclient.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() { }

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        register("watermark", "Watermark", "AiCheatClient brand with FPS and ping.", Category.RENDER, true, true);
        register("coordinates", "Coordinates", "Player block coordinates and facing.", Category.RENDER, true, false);
        register("fps", "FPS", "Live frames-per-second counter.", Category.RENDER, true, true);
        register("ambience", "Ambience", "Client-side clear, rain, storm and snow modes.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("mode", "Weather", "Local visual weather style.", "clear", "clear", "rain", "storm", "snow"));
        register("targethud", "TargetHUD", "Target health and distance practice panel.", Category.RENDER, true, false);
        register("cps", "CPS", "Live left-clicks-per-second counter.", Category.RENDER, true, false);
        register("keystrokes", "Keystrokes", "Live WASD and jump key visualizer.", Category.RENDER, true, false);
        register("speedometer", "Speedometer", "Horizontal movement speed in blocks per second.", Category.RENDER, true, false);
        register("customcrosshair", "CustomCrosshair", "Minimal configurable center crosshair.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("size", "Size", "Crosshair arm length.", 5, 2, 12, 1))
                .addSetting(ModuleSetting.slider("gap", "Gap", "Space around the center.", 3, 0, 8, 1))
                .addSetting(ModuleSetting.slider("thickness", "Thickness", "Crosshair line thickness.", 1, 1, 3, 1))
                .addSetting(ModuleSetting.mode("color", "Color", "Crosshair accent color.", "Blue", "Blue", "White", "Green", "Red"));
        register("armorhud", "ArmorHUD", "Armor items with optional remaining durability.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("durability", "Show Durability", "Show remaining durability below each item.", true));
        register("potionhud", "PotionHUD", "Active effects with amplifier and remaining time.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("duration", "Show Duration", "Show remaining effect duration.", true))
                .addSetting(ModuleSetting.slider("maxeffects", "Max Effects", "Maximum visible effect rows.", 5, 1, 10, 1));
        register("totemcounter", "TotemCounter", "Totem count from inventory and offhand.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("offhand", "Count Offhand", "Include the offhand slot.", true));
        register("cooldownhud", "CooldownHUD", "Shows remaining vanilla item cooldowns for pearls and chorus fruit.", Category.RENDER, true, false);
        register("hitinfohud", "HitInfoHUD", "Shows confirmed recent hit damage, target health and estimated hits remaining.", Category.RENDER, true, false);
        register("wintertheme", "WinterTheme", "New Year snowfall, festive lights and winter accents.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.slider("intensity", "Snow Intensity", "Amount of decorative snowfall.", 2, 1, 3, 1))
                .addSetting(ModuleSetting.toggle("garland", "Festive Garland", "Draw a subtle red, green and gold garland.", true));
        register("customhand", "CustomHand", "First-person cosmetic animation styles.", Category.RENDER, false, false);
        register("claushat", "ClausHat", "3D Santa hat cosmetic render.", Category.RENDER, false, false);

        register("holyworldhelper", "HolyWorldHelper", "Direct shortcuts for supported HolyWorld commands.", Category.MISC, true, false);
        register("funtimehelper", "FuntimeHelper", "Server command profile needs verified commands.", Category.MISC, false, false);
        register("reallyworldhelper", "ReallyWorldHelper", "Server command profile needs verified commands.", Category.MISC, false, false);

        register("killaura", "Killaura", "Disabled: automatic attacks against players are not included.", Category.COMBAT, false, false);
        register("aimassist", "AimAssist", "Disabled: automatic aiming at other players is not included.", Category.COMBAT, false, false);
        register("triggerbot", "TriggerBot", "Disabled: automatic player attacks are not included.", Category.COMBAT, false, false);
        register("practicetarget", "PracticeTarget", "Tracks nearby hostile mobs for target practice HUD only.", Category.COMBAT, true, false)
                .addSetting(ModuleSetting.slider("range", "Range", "Practice target scan distance.", 6, 3, 12, 1))
                .addSetting(ModuleSetting.mode("priority", "Priority", "How practice targets are selected.", "Distance", "Distance", "Lowest Health"));

        register("autosprint", "AutoSprint", "Sprint under vanilla conditions with optional omni movement.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.mode("direction", "Direction", "Forward only or any movement direction.", "Forward", "Forward", "Omni"));
        register("antiafk", "IdleReminder", "Shows an inactivity reminder; never simulates input.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.slider("threshold", "Reminder After", "Minutes without movement or view change.", 1, 1, 30, 1));
        register("fly", "Fly", "Creative or server-authorized flight only; no permission spoofing.", Category.PLAYER, false, false);

        register("automine", "AutoMine", "Selects the best hotbar tool while you manually mine.", Category.PVE, true, false)
                .addSetting(ModuleSetting.toggle("restore", "Restore Slot", "Return to the original slot when mining stops.", true));
        register("autofarm", "AutoFarm", "Automated crop interaction is not enabled in this build.", Category.PVE, false, false);
        register("nuker", "Nuker", "Area mining is not enabled in this build.", Category.PVE, false, false);
    }

    private static Module register(String id, String name, String description, Category category,
                                   boolean implemented, boolean enabled) {
        Module module = new Module(id, name, description, category, implemented, enabled);
        MODULES.add(module);
        return module;
    }

    public static List<Module> getAll() { return Collections.unmodifiableList(MODULES); }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) {
            if (module.getCategory() == category) result.add(module);
        }
        return result;
    }

    public static Module get(String id) {
        for (Module module : MODULES) {
            if (module.getId().equalsIgnoreCase(id)) return module;
        }
        return null;
    }
}
