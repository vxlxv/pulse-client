package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ColorSetting;

public final class MenuBackground extends Module {
    private static MenuBackground instance;

    private final ColorSetting top = add(new ColorSetting("top", "Upper colour", "Opacity sets how dark the world gets", 0x602A1650));
    private final ColorSetting bottom = add(new ColorSetting("bottom", "Lower colour", "", 0x80062A33));

    public MenuBackground() {
        super("menu_background", "Menu Background", "Colour and darkness behind inventories and menus in the game", Category.VISUAL, "panel-top");
        instance = this;
    }

    public static int top(int vanilla) { return instance == null || !instance.isEnabled() ? vanilla : instance.top.argb(); }
    public static int bottom(int vanilla) { return instance == null || !instance.isEnabled() ? vanilla : instance.bottom.argb(); }
}
