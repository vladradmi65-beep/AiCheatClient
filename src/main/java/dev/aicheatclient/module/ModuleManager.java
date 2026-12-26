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

        register("watermark", "Watermark", "Стеклянный логотип с текущими FPS и задержкой.", Category.RENDER, true, true);
        register("coordinates", "Coordinates", "Координаты игрока и сторона света.", Category.RENDER, true, false);
        register("directionhud", "DirectionHUD", "Показывает направление по компасу.", Category.RENDER, true, false);
        register("biomehud", "BiomeHUD", "Название текущего биома.", Category.RENDER, true, false);
        register("worldtimehud", "WorldTimeHUD", "Игровые сутки и внутриигровое время.", Category.RENDER, true, false);
        register("pinghud", "PingHUD", "Текущая задержка соединения с сервером.", Category.RENDER, true, false);
        register("fps", "FPS", "Счётчик кадров в секунду.", Category.RENDER, true, true);
        register("ambience", "Ambience", "Локальная погода: ясно, дождь, гроза или снег.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("mode", "Weather", "Выбери внешний вид локальной погоды.", "clear", "clear", "rain", "storm", "snow"));
        register("targethud", "TargetHUD", "Показывает имя, здоровье и расстояние до существа под прицелом.", Category.RENDER, true, false);
        register("targetesp", "TargetESP", "Рисует визуальный 3D-эффект вокруг существа под прицелом.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("style", "Style", "Выбери форму 3D-эффекта.", "Pulse", "Outline", "Pulse", "Double", "Ring", "Crystals", "Orbits", "Ghosts", "Spirits"))
                .addSetting(ModuleSetting.toggle("softglow", "Soft Glow", "Добавляет мягкое свечение вокруг эффекта.", true))
                .addSetting(ModuleSetting.slider("speed", "Animation Speed", "Скорость движения частиц и орбит.", 1.0, 0.4, 2.0, 0.2));
        register("cps", "CPS", "Показывает количество нажатий ЛКМ в секунду.", Category.RENDER, true, false);
        register("keystrokes", "Keystrokes", "Показывает нажатия WASD и прыжка.", Category.RENDER, true, false);
        register("speedometer", "Speedometer", "Горизонтальная скорость в блоках в секунду.", Category.RENDER, true, false);
        register("customcrosshair", "CustomCrosshair", "Настраиваемый прицел в центре экрана.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("size", "Size", "Длина линий прицела.", 5, 2, 12, 1))
                .addSetting(ModuleSetting.slider("gap", "Gap", "Расстояние между линиями прицела.", 3, 0, 8, 1))
                .addSetting(ModuleSetting.slider("thickness", "Thickness", "Толщина линий прицела.", 1, 1, 3, 1));
        register("armorhud", "ArmorHUD", "Показывает надетую броню и её прочность.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("durability", "Show Durability", "Показывать оставшуюся прочность предметов.", true));
        register("potionhud", "PotionHUD", "Активные эффекты зелий и время их действия.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("duration", "Show Duration", "Показывать оставшееся время эффекта.", true))
                .addSetting(ModuleSetting.slider("maxeffects", "Max Effects", "Максимальное количество строк эффектов.", 5, 1, 10, 1));
        register("totemcounter", "TotemCounter", "Считает тотемы в инвентаре и второй руке.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("offhand", "Count Offhand", "Учитывать предмет во второй руке.", true));
        register("cooldownhud", "CooldownHUD", "Показывает оставшееся время перезарядки предметов.", Category.RENDER, true, false);
        register("wintertheme", "WinterTheme", "Новогоднее оформление: снег, гирлянды и зимние цвета.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.slider("intensity", "Snow Intensity", "Интенсивность декоративного снегопада.", 2, 1, 3, 1))
                .addSetting(ModuleSetting.toggle("garland", "Festive Garland", "Показывать красно-зелёно-золотую гирлянду.", true));

        register("autosprint", "AutoSprint", "Автоматически включает бег при выполнении игровых условий.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.mode("direction", "Direction", "Бег только вперёд или во всех направлениях.", "Forward", "Forward", "Omni"));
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
