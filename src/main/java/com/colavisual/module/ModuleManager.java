package com.colavisual.module;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();
        MODULES.add(new Module("Dynamic Island", "Верхня плашка з назвою Cola та FPS", Category.HUD, true));
        MODULES.add(new Module("Keystrokes", "Натискання WASD та ЛКМ/ПКМ", Category.HUD, true));
        MODULES.add(new Module("Coordinates", "Координати XYZ гравця", Category.HUD, true));
        MODULES.add(new Module("Armor HUD", "Міцність одягненої броні", Category.HUD, false));
        MODULES.add(new Module("Potion HUD", "Активні зілля з таймером", Category.HUD, false));

        MODULES.add(new Module("Target HUD", "Вікно з ніком та HP ворога", Category.COMBAT, true));
        MODULES.add(new Module("Target ESP", "Кільце підсвічування цілі", Category.COMBAT, true));
        MODULES.add(new Module("Custom Crosshair", "Червоний приціл Cola по центру", Category.COMBAT, false));
        MODULES.add(new Module("Hit Sound", "Звук влучання по гравцю", Category.COMBAT, false));

        MODULES.add(new Module("Hit Particles", "Іскри при ударі ворога", Category.PARTICLES, true));
        MODULES.add(new Module("Jump Circles", "Кола на землі при стрибку", Category.PARTICLES, true));
        MODULES.add(new Module("Ambient Fireflies", "Світлячки навколо гравця", Category.PARTICLES, false));
        MODULES.add(new Module("Custom Fog", "Карамельно-темний туман", Category.PARTICLES, false));
        MODULES.add(new Module("World Time", "Вічний захід сонця у світі", Category.PARTICLES, false));

        MODULES.add(new Module("Fullbright", "Максимальна яскравість у темряві", Category.PLAYER, true));
        MODULES.add(new Module("Swing Animation", "Плавна PvP-анімація меча", Category.PLAYER, true));
        MODULES.add(new Module("China Hat", "Конусний капелюх над головою", Category.PLAYER, false));
        MODULES.add(new Module("Trails", "Світловий шлейф під час бігу", Category.PLAYER, false));
        MODULES.add(new Module("No Hurt Cam", "Без тряски екрана при уроні", Category.PLAYER, true));
    }

    public static boolean isEnabled(String name) {
        for (Module m : MODULES) {
            if (m.name.equalsIgnoreCase(name)) {
                return m.enabled;
            }
        }
        return false;
    }

    public static List<Module> getByCategory(Category category) {
        return MODULES.stream()
                .filter(m -> m.category == category)
                .collect(Collectors.toList());
    }
}
