package dev.pulse.client.module;

public enum Category {
    COMBAT("Combat", "swords"),
    HUD("HUD", "layout-dashboard"),
    VISUAL("Visual", "eye"),
    MOVEMENT("Movement", "footprints"),
    PLAYER("Player", "user"),
    WORLD("World", "globe"),
    UTILITY("Utility", "wrench"),
    MINIGAMES("Minigames", "trophy"),
    SOCIAL("Social", "users"),
    INTEGRATIONS("Integrations", "plug"),
    PERFORMANCE("Performance", "gauge");

    public final String title;
    /** Lucide icon name. */
    public final String icon;

    Category(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }
}
