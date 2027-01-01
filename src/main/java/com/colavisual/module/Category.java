package com.colavisual.module;

public enum Category {
    HUD("HUD & Інтерфейс"),
    COMBAT("PvP & Ціль"),
    PARTICLES("Частинки & Світ"),
    PLAYER("Гравець & Камера");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
