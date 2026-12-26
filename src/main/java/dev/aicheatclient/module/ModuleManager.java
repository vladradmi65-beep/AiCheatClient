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

        register("watermark", "Watermark", "AiCheatClient brand and live status.", Category.RENDER, true, true);
        register("coordinates", "Coordinates", "Player block and direction coordinates.", Category.RENDER, true, false);
        register("fps", "FPS", "Live frames-per-second counter.", Category.RENDER, true, true);
        register("ambience", "Ambience", "Client-side clear, rain, storm and snow modes.", Category.RENDER, true, false);
        register("targethud", "TargetHUD", "Compact target health and distance panel.", Category.RENDER, true, false);
        register("cps", "CPS", "Live left-clicks-per-second counter.", Category.RENDER, true, false);
        register("customcrosshair", "CustomCrosshair", "Minimal configurable center crosshair.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("size", "Size", "Crosshair arm length.", 5, 2, 12, 1))
                .addSetting(ModuleSetting.slider("gap", "Gap", "Space around the center.", 3, 0, 8, 1))
                .addSetting(ModuleSetting.slider("thickness", "Thickness", "Crosshair line thickness.", 1, 1, 3, 1))
                .addSetting(ModuleSetting.mode("color", "Color", "Crosshair accent color.", "Blue", "Blue", "White", "Green", "Red"));
        register("customhand", "CustomHand", "First-person hand animation styles.", Category.RENDER, false, false);
        register("claushat", "ClausHat", "3D Santa hat cosmetic render.", Category.RENDER, false, false);

        register("holyworldhelper", "HolyWorldHelper", "Direct shortcuts for supported HolyWorld commands.", Category.MISC, true, false);
        register("funtimehelper", "FuntimeHelper", "Server-specific helper tools.", Category.MISC, false, false);
        register("reallyworldhelper", "ReallyWorldHelper", "Server-specific helper tools.", Category.MISC, false, false);

        register("killaura", "Killaura", "Automatic vanilla attacks with configurable target selection.", Category.COMBAT, true, false)
                .addSetting(ModuleSetting.slider("range", "Range", "Client target selection range; server reach still applies.", 3.2, 2.0, 5.0, 0.1))
                .addSetting(ModuleSetting.toggle("players", "Players", "Allow player targets.", true))
                .addSetting(ModuleSetting.toggle("mobs", "Mobs", "Allow hostile and passive mob targets.", false))
                .addSetting(ModuleSetting.toggle("visible", "Visible Only", "Require line of sight to the target.", true))
                .addSetting(ModuleSetting.toggle("rotate", "Rotate", "Turn the camera toward the selected target.", true))
                .addSetting(ModuleSetting.slider("turnspeed", "Turn Speed", "Maximum camera turn in degrees per tick.", 28, 4, 90, 2))
                .addSetting(ModuleSetting.mode("priority", "Priority", "How a target is selected.", "Distance", "Distance", "Lowest Health"));
        register("aimassist", "AimAssist", "Smooth camera assistance while the attack key is held.", Category.COMBAT, true, false)
                .addSetting(ModuleSetting.slider("range", "Range", "Maximum target distance.", 4.0, 2.0, 6.0, 0.1))
                .addSetting(ModuleSetting.slider("fov", "FOV", "Maximum horizontal angle from the crosshair.", 42, 10, 100, 2))
                .addSetting(ModuleSetting.slider("speed", "Speed", "Maximum camera turn in degrees per tick.", 5, 1, 18, 1))
                .addSetting(ModuleSetting.toggle("players", "Players", "Allow player targets.", true))
                .addSetting(ModuleSetting.toggle("mobs", "Mobs", "Allow mob targets.", false));
        register("triggerbot", "TriggerBot", "Attacks a living entity under the crosshair using vanilla cooldown.", Category.COMBAT, true, false)
                .addSetting(ModuleSetting.slider("range", "Range", "Maximum attack distance.", 3.0, 2.0, 5.0, 0.1))
                .addSetting(ModuleSetting.toggle("players", "Players Only", "Ignore non-player entities.", true));

        register("autosprint", "AutoSprint", "Sprint while moving forward and allowed by vanilla movement rules.", Category.PLAYER, true, false);
        register("antiafk", "AntiAFK", "Idle reminder and activity indicator.", Category.PLAYER, false, false);
        register("fly", "Fly", "Movement module slot; requires game/server permission.", Category.PLAYER, false, false);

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
