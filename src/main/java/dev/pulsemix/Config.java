package dev.pulsemix;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public enum Cat { HUD("Интерфейс"), WORLD("Мир и небо"), COSMETIC("Косметика"), ANIM("Эффекты");
        public final String title; Cat(String t) { title = t; } }

    public enum Mod {
        WATERMARK(Cat.HUD, "Ватермарка", "Название, FPS и пинг", true),
        COORDS(Cat.HUD, "Координаты", "X Y Z внизу слева", true),
        KEYS(Cat.HUD, "Клавиши", "WASD и пробел на экране", true),
        ARMOR(Cat.HUD, "Броня", "Броня и прочность", true),
        POTIONS(Cat.HUD, "Зелья", "Эффекты и время", true),
        COOLDOWNS(Cat.HUD, "КД", "Перезарядка предметов", true),
        TARGET(Cat.HUD, "Таргет-HUD", "Имя и HP того, на кого смотришь", true),
        CROSSHAIR(Cat.HUD, "Точка прицела", "Цветная точка в центре", false),
        INV_PICTURE(Cat.HUD, "Картинка в инвентаре", "config/pulsemix/inventory.png", true),
        SUNSET(Cat.WORLD, "Закат", "Розовое закатное небо (только у тебя)", false),
        NIGHT(Cat.WORLD, "Звёздная ночь", "Ночное небо (только у тебя)", false),
        NO_RAIN(Cat.WORLD, "Без дождя", "Убирает дождь", false),
        HALO(Cat.COSMETIC, "Нимб", "Кольцо над головой", true),
        HAT(Cat.COSMETIC, "Конусная шляпа", "Видна от 3-го лица (F5)", false),
        WINGS(Cat.COSMETIC, "Крылья", "Видны от 3-го лица (F5)", false),
        ORBIT(Cat.COSMETIC, "Орбита", "Огоньки кружатся вокруг тебя", false),
        HORNS(Cat.COSMETIC, "Рожки", "Видны от 3-го лица (F5)", false),
        CROWN(Cat.COSMETIC, "Кристальный венец", "Зубцы, медленно парящие над головой", false),
        HELIX(Cat.COSMETIC, "Двойная спираль", "Две ленты света вокруг тела", false),
        PETALS(Cat.COSMETIC, "Звездопад", "Искры падают вокруг тебя", false),
        TRAIL(Cat.ANIM, "Пушинки при ходьбе", "След из частиц под ногами", true),
        JUMP(Cat.ANIM, "Круг при прыжке", "Кольцо от прыжка", true),
        DEATH(Cat.ANIM, "Анимация смерти", "Спираль при смерти игрока и твоей", true),
        DEATH_SPHERE(Cat.ANIM, "Смерть: сфера", "Взрыв из огоньков", false),
        DEATH_BEAM(Cat.ANIM, "Смерть: луч", "Столб света в небо", false);

        public final Cat cat; public final String title, desc; final boolean def;
        Mod(Cat c, String t, String d, boolean def) { cat = c; title = t; desc = d; this.def = def; }
    }

    static class Data { Set<String> on = new HashSet<>(); int color = 0; }
    static final int[] COLORS = {0x9B6CFF, 0xFF5CA8, 0x39D5FF, 0x58E680, 0xFFB547, 0xFF4D4D, 0xFFFFFF};
    static Data data = new Data();
    static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("pulsemix");
    static final Path FILE = DIR.resolve("config.json");

    public static boolean on(Mod m) { return data.on.contains(m.name()); }
    public static void toggle(Mod m) {
        if (!data.on.remove(m.name())) {
            data.on.add(m.name());
            if (m == Mod.SUNSET) data.on.remove("NIGHT");
            if (m == Mod.NIGHT) data.on.remove("SUNSET");
        }
        save();
    }
    public static int rgb() { return COLORS[Math.floorMod(data.color, COLORS.length)]; }
    public static int argb() { return 0xFF000000 | rgb(); }
    public static void nextColor() { data.color = (data.color + 1) % COLORS.length; save(); }

    static void load() {
        for (Mod m : Mod.values()) if (m.def) data.on.add(m.name());
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                Data d = new Gson().fromJson(Files.readString(FILE), Data.class);
                if (d != null && d.on != null) data = d;
            }
        } catch (Exception e) { System.err.println("[PulseMix] config: " + e); }
    }
    static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { System.err.println("[PulseMix] save: " + e); }
    }
}
