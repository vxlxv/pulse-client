package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.renderer.GlStateManager;

public final class HandPosition extends Module {
    private static HandPosition instance;

    private final NumberSetting right = add(new NumberSetting("right", "Sideways", "", 0, -1, 1, 0.05));
    private final NumberSetting up = add(new NumberSetting("up", "Height", "", 0, -0.6, 0.6, 0.05));
    private final NumberSetting near = add(new NumberSetting("near", "Closeness", "", 0, -1, 0.6, 0.05));
    private final NumberSetting size = add(new NumberSetting("size", "Item size", "", 0.8, 0.3, 1.6, 0.05, "x"));

    public HandPosition() {
        super("hand_position", "Hand Position", "Moves and resizes the item in your hand", Category.VISUAL, "hand");
        instance = this;
    }

    public static void move() {
        if (instance == null || !instance.isEnabled()) return;
        GlStateManager.translate(instance.right.asFloat(), instance.up.asFloat(), instance.near.asFloat());
    }

    public static void resize() {
        if (instance == null || !instance.isEnabled()) return;
        float size = instance.size.asFloat();
        GlStateManager.scale(size, size, size);
    }
}
