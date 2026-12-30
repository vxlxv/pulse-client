package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class ItemSize extends Module {
    private static ItemSize instance;

    private final NumberSetting size = add(new NumberSetting("size", "Size", "", 1.5, 0.5, 3, 0.1, "x"));

    public ItemSize() {
        super("item_size", "Dropped Item Size", "Draws items on the ground larger or smaller", Category.VISUAL, "maximize-2");
        instance = this;
    }

    public static float factor() { return instance == null || !instance.isEnabled() ? 1 : instance.size.asFloat(); }
}
