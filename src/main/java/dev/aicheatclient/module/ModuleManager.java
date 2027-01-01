package dev.aicheatclient.module;

import dev.aicheatclient.AiCheatClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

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

        // ====== САМОРЕГИСТРАЦИЯ ТИКА FABRIC ======
        // Теперь не надо ничего писать в главном классе — всё работает отсюда!
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());

        // ====== COMBAT ======
        MODULES.add(new AttackAuraModule());

        // ====== PLAYER ======
        register("autosprint", "Автобег", "Автоматически включает бег при выполнении игровых условий.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.mode("direction", "Направление", "Выбери направление автоматического бега.", "Forward", "Forward", "Omni"));

        // ====== RENDER ======
        register("watermark", "Логотип", "Стеклянный логотип с текущими FPS и задержкой.", Category.RENDER, true, true);
        register("coordinates", "Координаты", "Координаты игрока и сторона света.", Category.RENDER, true, false);
        register("directionhud", "Компас", "Показывает направление по компасу.", Category.RENDER, true, false);
        register("biomehud", "Биом", "Название текущего биома.", Category.RENDER, true, false);
        register("worldtimehud", "Время мира", "Игровые сутки и внутриигровое время.", Category.RENDER, true, false);
        register("pinghud", "Пинг", "Текущая задержка соединения с сервером.", Category.RENDER, true, false);
        register("fps", "FPS", "Счётчик кадров в секунду.", Category.RENDER, true, true);

        register("ambience", "Окружение", "Локальная погода: ясно, дождь, гроза или снег.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.mode("mode", "Погода", "Выбери локальную погоду.", "snow", "clear", "rain", "storm", "snow"))
                .addSetting(ModuleSetting.mode("time", "Время суток", "Локальное время суток (только визуально).", "server", "server", "day", "sunset", "night", "midnight"))
                .addSetting(ModuleSetting.slider("snowdensity", "Плотность снега", "Плотность локального снегопада в процентах.", 58, 10, 100, 1))
                .addSetting(ModuleSetting.toggle("footprints", "Следы на снегу", "Оставлять постепенно исчезающие отпечатки шагов.", true));

        register("targethud", "Информация о цели", "Показывает имя, здоровье и расстояние до существа под прицелом.", Category.RENDER, true, true);

        register("itemesp", "Item ESP", "Контуры выброшенных предметов в пределах видимости.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дальность", "Максимальная дальность отображения предметов.", 32, 4, 128, 4))
                .addSetting(ModuleSetting.toggle("tracers", "Трассеры", "Линии от камеры к выброшенным предметам.", false));

        register("nametags", "NameTags", "Показывает имена и здоровье видимых существ над их головами.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дальность", "Максимальная дальность отображения имён.", 32, 4, 96, 4))
                .addSetting(ModuleSetting.toggle("health", "Здоровье", "Показывать здоровье рядом с именем.", true))
                .addSetting(ModuleSetting.toggle("distance", "Дистанция", "Показывать расстояние до существа.", false));

        register("soundesp", "Sound ESP", "Короткие визуальные маркеры в местах воспроизводимых сервером звуков.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дальность", "Максимальная дальность отображения звуков.", 48, 4, 128, 4));

        register("entityesp", "Entity ESP", "Контуры видимых игроков, мобов и животных с настраиваемыми трассерами.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дальность", "Максимальная дальность отображения.", 48, 4, 128, 4))
                .addSetting(ModuleSetting.toggle("players", "Игроки", "Показывать видимых игроков.", true))
                .addSetting(ModuleSetting.toggle("hostiles", "Враждебные мобы", "Показывать видимых враждебных мобов.", true))
                .addSetting(ModuleSetting.toggle("animals", "Животные", "Показывать видимых животных.", false))
                .addSetting(ModuleSetting.toggle("tracers", "Трассеры", "Рисовать линии от камеры к сущностям.", false))
                .addSetting(ModuleSetting.toggle("healthcolor", "Цвет по здоровью", "Менять цвет контура в зависимости от здоровья.", true));

        register("shaderesp", "Shader ESP", "Многослойный мягкий контур видимых существ.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дальность", "Максимальная дальность отображения.", 32, 4, 96, 4))
                .addSetting(ModuleSetting.toggle("players", "Игроки", "Показывать игроков.", true));

        register("targetesp", "Подсветка цели", "Рисует визуальный 3D-эффект только вокруг видимого существа под прицелом.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.mode("style", "Стиль", "Выбери форму 3D-подсветки существа под прицелом.", "Pulse", "Outline", "Pulse", "Double", "Ring", "Crystals", "Orbits", "Ghosts", "Spirits"))
                .addSetting(ModuleSetting.toggle("softglow", "Мягкое свечение", "Добавляет мягкий световой контур.", true))
                .addSetting(ModuleSetting.slider("speed", "Скорость анимации", "Скорость движения частиц и орбит.", 1.0, 0.4, 2.0, 0.2));

        register("cps", "CPS", "Показывает количество нажатий ЛКМ в секунду.", Category.RENDER, true, false);
        register("keystrokes", "Клавиши", "Показывает нажатия WASD и прыжка.", Category.RENDER, true, false);
        register("speedometer", "Скорость", "Горизонтальная скорость в блоках в секунду.", Category.RENDER, true, false);

        register("customcrosshair", "Свой прицел", "Настраиваемый прицел в центре экрана.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("size", "Размер", "Длина линий прицела.", 5, 2, 12, 1))
                .addSetting(ModuleSetting.slider("gap", "Промежуток", "Расстояние от центра прицела до линий.", 3, 0, 8, 1))
                .addSetting(ModuleSetting.slider("thickness", "Толщина", "Толщина линий прицела.", 1, 1, 3, 1));

        register("armorhud", "Броня", "Показывает надетую броню и её прочность.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("durability", "Показывать прочность", "Показывать оставшуюся прочность предметов.", true));

        register("potionhud", "Эффекты зелий", "Активные эффекты зелий и время их действия.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("duration", "Показывать время", "Показывать оставшееся время эффекта.", true))
                .addSetting(ModuleSetting.slider("maxeffects", "Максимум эффектов", "Максимальное количество строк эффектов.", 5, 1, 10, 1));

        register("totemcounter", "Счётчик тотемов", "Считает тотемы в инвентаре и второй руке.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.toggle("offhand", "Учитывать вторую руку", "Учитывать предмет во второй руке.", true));

        register("cooldownhud", "Перезарядка", "Показывает оставшееся время перезарядки предметов.", Category.RENDER, true, false);

        register("wintertheme", "Новогодняя тема", "Новогоднее оформление: снег, гирлянды и зимние цвета.", Category.RENDER, true, true)
                .addSetting(ModuleSetting.slider("intensity", "Сила снегопада", "Интенсивность декоративного снегопада.", 2, 1, 3, 1))
                .addSetting(ModuleSetting.toggle("garland", "Новогодняя гирлянда", "Показывать красно-зелёно-золотую гирлянду.", true));

        // ====== INTERFACE ======
        Module interfaceModule = register("interface", "Интерфейс",
                "Единый центр управления HUD: включение элементов и настройка их расположения.",
                Category.INTERFACE, true, true);
        interfaceModule
                .addSetting(ModuleSetting.toggle("ambiencehud", "Ambience HUD", "Погода и время с анимированной иконкой.", true))
                .addSetting(ModuleSetting.toggle("watermark", "Логотип", "Стеклянная плашка с названием клиента, FPS и пингом.", true))
                .addSetting(ModuleSetting.toggle("coordinates", "Координаты", "Координаты игрока и сторона света.", true))
                .addSetting(ModuleSetting.toggle("directionhud", "Компас", "Текущее направление движения.", false))
                .addSetting(ModuleSetting.toggle("biomehud", "Биом", "Название текущего биома.", false))
                .addSetting(ModuleSetting.toggle("worldtimehud", "Время мира", "Игровые сутки и внутриигровые часы.", false))
                .addSetting(ModuleSetting.toggle("pinghud", "Пинг", "Задержка соединения с сервером.", false))
                .addSetting(ModuleSetting.toggle("fps", "FPS", "Текущая частота кадров.", false))
                .addSetting(ModuleSetting.toggle("targethud", "Информация о цели", "Имя, здоровье и расстояние до существа под прицелом.", true))
                .addSetting(ModuleSetting.toggle("cps", "CPS", "Счётчик нажатий левой кнопки мыши.", false))
                .addSetting(ModuleSetting.toggle("keystrokes", "Клавиши", "Отображение WASD и прыжка.", false))
                .addSetting(ModuleSetting.toggle("speedometer", "Скорость", "Скорость передвижения в блоках в секунду.", false))
                .addSetting(ModuleSetting.toggle("armorhud", "Броня", "Надетая броня и её прочность.", false))
                .addSetting(ModuleSetting.toggle("potionhud", "Эффекты зелий", "Активные эффекты и время их действия.", false))
                .addSetting(ModuleSetting.toggle("totemcounter", "Счётчик тотемов", "Количество тотемов в инвентаре и второй руке.", false))
                .addSetting(ModuleSetting.toggle("cooldownhud", "Перезарядка", "Оставшееся время перезарядки предметов.", false))
                .addSetting(ModuleSetting.toggle("customcrosshair", "Свой прицел", "Заменяет стандартный прицел на настраиваемый.", false));
    }

    /** Вызывается каждый клиентский тик */
    public static void tick() {
        for (Module module : MODULES) {
            if (module.isEnabled()) {
                try {
                    module.onTick();
                } catch (RuntimeException exception) {
                    // Не даём одному модулю уронить клиент, но оставляем причину в логе.
                    AiCheatClient.LOGGER.error("Module '{}' failed during client tick.", module.getId(), exception);
                    module.setEnabled(false);
                }
            }
        }
    }

    private static Module register(String id, String name, String description, Category category,
                                   boolean implemented, boolean enabled) {
        Module module = new Module(id, name, description, category, implemented, enabled);
        module.addSetting(ModuleSetting.mode("palette", "Цветовая схема", "Общая цветовая палитра модуля.", "Ice", "Ice", "Ocean", "Violet", "Emerald", "Crimson", "Gold", "Rainbow"));
        MODULES.add(module);
        return module;
    }

    public static List<Module> getAll() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) {
            if (module.getCategory() != category) continue;
            if (category == Category.RENDER && isInterfaceHud(module.getId())) continue;
            result.add(module);
        }
        return result;
    }

    private static boolean isInterfaceHud(String id) {
        return switch (id) {
            case "watermark", "coordinates", "directionhud", "biomehud", "worldtimehud",
                    "pinghud", "fps", "targethud", "cps", "keystrokes", "speedometer",
                    "armorhud", "potionhud", "totemcounter", "cooldownhud", "customcrosshair" -> true;
            default -> false;
        };
    }

    public static Module get(String id) {
        for (Module module : MODULES) {
            if (module.getId().equalsIgnoreCase(id)) return module;
        }
        return null;
    }
}
