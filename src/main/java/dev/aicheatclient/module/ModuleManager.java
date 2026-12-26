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

        register("watermark", "Watermark", "Glass brand panel with live FPS and ping.", Category.RENDER, true, true);
        register("coordinates", "Coordinates", "Player coordinates and facing direction.", Category.RENDER, true, false);
        register("directionhud", "DirectionHUD", "Large, readable compass direction.", Category.RENDER, true, false);
        register("biomehud", "BiomeHUD", "Current biome name at your position.", Category.RENDER, true, false);
        register("worldtimehud", "WorldTimeHUD", "World clock with day and time.", Category.RENDER, true, false);
        register("pinghud", "PingHUD", "Live connection latency to the server.", Category.RENDER, true, false);
        register("fps", "FPS", "Live frames-per-second counter.", Category.RENDER, true, true);
        register("ambience", "Ambience", "Client-side clear, rain, storm and snow visuals.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("mode", "Weather", "Local visual weather style.", "clear", "clear", "rain", "storm", "snow"));
        register("targethud", "TargetHUD", "Displays the living entity currently under your crosshair.", Category.RENDER, true, false);
        register("targetesp", "TargetESP", "Highlights only the entity currently under your crosshair.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("style", "Style", "3D effect around the crosshair entity.", "Pulse", "Outline", "Pulse", "Double", "Ring", "Crystals", "Orbits", "Ghosts", "Spirits"))
                .addSetting(ModuleSetting.toggle("softglow", "Soft Glow", "Adds a subtle secondary contour.", true))
                .addSetting(ModuleSetting.slider("speed", "Animation Speed", "Speed of orbit and particle motion.", 1.0, 0.4, 2.0, 0.2));
        register("cps", "CPS", "Visual left-clicks-per-second counter.", Category.RENDER, true, false);
        register("keystrokes", "Keystrokes", "Live WASD and jump key visualizer.", Category.RENDER, true, false);
        register("speedometer", "Speedometer", "Horizontal movement speed in blocks per second.", Category.RENDER, true, false);
        register("customcrosshair", "CustomCrosshair", "Minimal configurable center crosshair.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("size", "Size", "Crosshair arm length.", 5, 2, 12, 1))
                .addSetting(ModuleSetting.slider("gap", "Gap", "Space around the center.", 3, 0, 8, 1))
                .addSetting(ModuleSetting.slider("thickness", "Thickness", "Crosshair line thickness.", 1, 1, 3, 1));
        register("armorhud", "ArmorHUD", "Armor items with optional remaining durability.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("durability", "Show Durability", "Show remaining durability below each item.", true));
        register("potionhud", "PotionHUD", "Active effects with amplifier and remaining time.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("duration", "Show Duration", "Show remaining effect duration.", true))
                .addSetting(ModuleSetting.slider("maxeffects", "Max Effects", "Maximum visible effect rows.", 5, 1, 10, 1));
        register("totemcounter", "TotemCounter", "Totem count from inventory and offhand.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("offhand", "Count Offhand", "Include the offhand slot.", true));
        register("cooldownhud", "CooldownHUD", "Shows remaining vanilla item cooldowns.", Category.RENDER, true, false);
        register("wintertheme", "WinterTheme", "New Year snowfall, festive lights and winter accents.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.slider("intensity", "Snow Intensity", "Amount of decorative snowfall.", 2, 1, 3, 1))
                .addSetting(ModuleSetting.toggle("garland", "Festive Garland", "Draw a subtle red, green and gold garland.", true));

        register("autosprint", "AutoSprint", "Vanilla-condition sprint convenience; the only gameplay utility.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.mode("direction", "Direction", "Forward only or any movement direction.", "Forward", "Forward", "Omni"));
    }

    private static Module register(String id, String name, String description, Category category,
                                   boolean implemented, boolean enabled) {
        Module module = new Module(id, name, description, category, implemented, enabled);
        module.addSetting(ModuleSetting.mode("palette", "Palette", "Shared accent palette for this module.", "Ice", "Ice", "Ocean", "Violet", "Emerald", "Crimson", "Gold", "Rainbow"));
        MODULES.add(module);
        return module;
    }

    public static List<Module> getAll() { return Collections.unmodifiableList(MODULES); }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) if (module.getCategory() == category) result.add(module);
        return result;
    }

    public static Module get(String id) {
        for (Module module : MODULES) if (module.getId().equalsIgnoreCase(id)) return module;
        return null;
    }
}
