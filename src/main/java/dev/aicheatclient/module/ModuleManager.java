package dev.aicheatclient.module;

import dev.aicheatclient.render.EntityCache;
import net.minecraft.client.MinecraftClient;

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

        register("musicplayer", "Музыкальный плеер", "Показывает состояние локального музыкального плеера.", Category.RENDER, true, false);
        register("watermark", "Логотип", "Стеклянный логотип с текущими FPS и задержкой.", Category.RENDER, true, true);
        register("coordinates", "Координаты", "Координаты игрока и сторона света.", Category.RENDER, true, false);
        register("directionhud", "Компас", "Показывает направление по компасу.", Category.RENDER, true, false);
        register("biomehud", "Биом", "Название текущего биома.", Category.RENDER, true, false);
        register("worldtimehud", "Время мира", "Игровые сутки и внутриигровое время.", Category.RENDER, true, false);
        register("pinghud", "Пинг", "Текущая задержка соединения с сервером.", Category.RENDER, true, false);
        register("fps", "FPS", "Счётчик кадров в секунду.", Category.RENDER, true, true);
        register("ambience", "Окружение", "Локальная погода: ясно, дождь, гроза или снег.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("mode", "Погода", "Выбери локальную погоду.", "clear", "clear", "rain", "storm", "snow"))
                .addSetting(ModuleSetting.mode("time", "Время суток", "Локальное время суток (только визуально).", "server", "server", "day", "sunset", "night", "midnight"))
                .addSetting(ModuleSetting.slider("snowdensity", "Плотность снега", "Количество объёмных снежинок вокруг игрока.", 2, 1, 4, 1))
                .addSetting(ModuleSetting.toggle("footprints", "Следы на снегу", "Оставлять постепенно исчезающие отпечатки шагов.", true));
        register("targethud", "Информация о цели", "Показывает имя, здоровье и расстояние до существа под прицелом.", Category.RENDER, true, false);
        register("nametags", "Неймплейты", "Расширенные имена игроков в мировом рендере.", Category.RENDER, true, false).addSetting(ModuleSetting.slider("distance", "Дальность", "Максимальная дальность отображения.", 32, 5, 64, 1)).addSetting(ModuleSetting.slider("scale", "Масштаб", "Масштаб плашки над игроком.", 1.0, 0.5, 3.0, 0.1)).addSetting(ModuleSetting.toggle("health", "Здоровье", "Показывать полосу и значение здоровья.", true)).addSetting(ModuleSetting.toggle("ping", "Пинг", "Показывать задержку игрока из списка сервера.", true)).addSetting(ModuleSetting.toggle("distancetext", "Дистанция", "Показывать расстояние в блоках.", true)).addSetting(ModuleSetting.toggle("item", "Предмет в руке", "Показывать предмет в основной руке.", false)).addSetting(ModuleSetting.toggle("armor", "Броня", "Показывать суммарную броню.", true)).addSetting(ModuleSetting.toggle("self", "Над собой", "Показывать плашку над собой в режиме от третьего лица.", false)).addSetting(ModuleSetting.toggle("invisible", "Невидимые", "Показывать невидимых игроков.", false)).addSetting(ModuleSetting.mode("mode", "Режим", "Подробность информации.", "Detailed", "Detailed", "Simple"));
        register("targetesp", "Подсветка цели", "Рисует визуальный 3D-эффект вокруг существа под прицелом.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.mode("style", "Стиль", "Выбери форму 3D-подсветки существа под прицелом.", "Pulse", "Outline", "Pulse", "Double", "Ring", "Crystals", "Orbits", "Ghosts", "Spirits", "Corners"))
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

        Module interfaceModule = register("interface", "Интерфейс",
                "Единый центр управления HUD: включение элементов и настройка их расположения.",
                Category.INTERFACE, true, true);
        interfaceModule
                .addSetting(ModuleSetting.mode("theme", "Общая тема", "Единая палитра для всех HUD и визуальных элементов.", "Per-module", "Per-module", "Ice", "Ocean", "Violet", "Emerald", "Crimson", "Gold", "Rainbow"))
                .addSetting(ModuleSetting.toggle("musicplayer", "Музыкальный плеер", "Показывать название и состояние локальной музыки.", false))
                .addSetting(ModuleSetting.toggle("arraylist", "Список модулей", "Анимированный список активных модулей справа.", true))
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
                .addSetting(ModuleSetting.toggle("customcrosshair", "Свой прицел", "Заменяет стандартный прицел на настраиваемый.", false))
                ;
        register("zoom", "Зум", "Плавное приближение камеры без изменения настроек управления.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("fov", "Поле зрения", "Поле зрения при включённом приближении.", 30, 20, 70, 2));
        register("fullbright", "Яркость", "Временно повышает яркость изображения и возвращает исходное значение.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("gamma", "Уровень яркости", "Уровень локальной яркости.", 16, 1, 16, 1));

        register("jumpcircles", "Круги прыжка", "Косметическое кольцо в месте отрыва игрока от земли.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("radius", "Радиус", "Максимальный радиус кольца.", 1.2, 0.5, 2.5, 0.1))
                .addSetting(ModuleSetting.slider("lifetime", "Длительность", "Длительность анимации в секундах.", 0.8, 0.3, 1.5, 0.1));
        register("playertrails", "Следы движения", "Декоративный след за перемещением собственного персонажа.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("length", "Длина", "Количество точек в следе.", 18, 6, 36, 2));
        register("hitparticles", "Частицы урона", "Небольшой эффект рядом с игроком при получении им урона.", Category.RENDER, true, false)
                .addSetting(ModuleSetting.slider("amount", "Количество", "Количество декоративных частиц.", 8, 4, 16, 2));

        register("aimassist", "AimAssist", "Плавная доводка прицела с выбором типов целей.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.slider("range", "Дистанция", "Радиус поиска цели.", 4.5, 3.0, 7.0, 0.1))
                .addSetting(ModuleSetting.slider("speed", "Скорость", "Скорость плавной доводки.", 0.2, 0.05, 1.0, 0.05))
                .addSetting(ModuleSetting.slider("fov", "FOV", "Угол поиска цели.", 90.0, 10.0, 360.0, 5.0))
                .addSetting(ModuleSetting.toggle("players", "Игроки", "Наводиться на игроков.", true))
                .addSetting(ModuleSetting.toggle("mobs", "Мобы", "Наводиться на враждебных и прочих мобов.", false))
                .addSetting(ModuleSetting.toggle("animals", "Животные", "Наводиться на животных.", false))
                .addSetting(ModuleSetting.toggle("invisible", "Невидимые", "Разрешить выбор невидимых сущностей.", false));

        register("autosprint", "Автобег", "Автоматически включает бег при выполнении игровых условий.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.mode("direction", "Направление", "Выбери направление автоматического бега.", "Forward", "Forward", "Omni"));

        register("killaura", "KillAura", "Модуль KillAura. Настройки отображаются в ClickGUI.", Category.PLAYER, true, false)
                .addSetting(ModuleSetting.slider("attackrange", "Радиус атаки", "Дистанция атаки.", 3.1, 3.0, 6.0, 0.1))
                .addSetting(ModuleSetting.slider("aimrange", "Радиус наведения", "Дистанция поиска цели.", 4.5, 3.0, 7.0, 0.1))
                .addSetting(ModuleSetting.slider("rotspeed", "Скорость поворота", "Скорость доводки прицела.", 0.5, 0.1, 1.0, 0.1))
                .addSetting(ModuleSetting.slider("fov", "Угол обзора", "Угол обзора модуля.", 180, 30, 180, 5))
                .addSetting(ModuleSetting.mode("priority", "Приоритет", "Приоритет выбора цели.", "Distance", "Distance", "Health"))
                .addSetting(ModuleSetting.toggle("players", "Игроки", "Показывать настройку игроков.", true))
                .addSetting(ModuleSetting.toggle("mobs", "Мобы", "Показывать настройку мобов.", false))
                .addSetting(ModuleSetting.toggle("animals", "Животные", "Показывать настройку животных.", false))
                .addSetting(ModuleSetting.toggle("invis", "Невидимки", "Показывать настройку невидимых сущностей.", false))
                .addSetting(ModuleSetting.toggle("walls", "Сквозь стены", "Настройка проверки видимости.", false))
                .addSetting(ModuleSetting.toggle("cooldown", "Кулдаун 1.9", "Настройка задержки удара.", true));
    }

    private static Module register(String id, String name, String description, Category category,
                                   boolean implemented, boolean enabled) {
        Module module = new Module(id, name, description, category, implemented, enabled);
        module.addSetting(ModuleSetting.mode("palette", "Цветовая схема", "Общая цветовая палитра модуля.", "Ice", "Ice", "Ocean", "Violet", "Emerald", "Crimson", "Gold", "Rainbow"));
        MODULES.add(module);
        return module;
    }

    public static List<Module> getAll() { return Collections.unmodifiableList(MODULES); }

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
            case "musicplayer", "watermark", "coordinates", "directionhud", "biomehud", "worldtimehud",
                    "pinghud", "fps", "targethud", "cps", "keystrokes", "speedometer",
                    "armorhud", "potionhud", "totemcounter", "cooldownhud", "customcrosshair", "arraylist" -> true;
            default -> false;
        };
    }

    /** Refreshes the shared entity snapshot once per client tick. */
    public static void tick(MinecraftClient client) {
        EntityCache.tick(client);
        KillAuraController.tick(client);
        AimAssistController.tick(client);
    }

    public static Module get(String id) {
        for (Module module : MODULES) if (module.getId().equalsIgnoreCase(id)) return module;
        return null;
    }
}
