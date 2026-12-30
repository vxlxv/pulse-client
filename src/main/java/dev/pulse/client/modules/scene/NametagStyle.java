package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;

public final class NametagStyle extends Module {
    private static NametagStyle instance;

    private final NumberSetting background = add(new NumberSetting("background", "Background", "", 0, 0, 100, 5, "%"));
    private final BooleanSetting shadow = add(new BooleanSetting("shadow", "Text shadow", "", true));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "", 1, 0.5, 1.5, 0.05, "x"));

    public NametagStyle() {
        super("nametag_style", "Nametag Style", "Background, shadow and size of the names above players and mobs", Category.VISUAL, "tags");
        instance = this;
    }

    private static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static float background(float vanilla) { return isActive() ? instance.background.asFloat() / 100 : vanilla; }
    public static float size(float vanilla) { return isActive() ? vanilla * instance.size.asFloat() : vanilla; }
    public static boolean shadow() { return isActive() && instance.shadow.on(); }
}
