package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class EntityShadows extends Module {
    private static EntityShadows instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "0% removes them", 50, 0, 200, 10, "%"));

    public EntityShadows() {
        super("entity_shadows", "Entity Shadows", "Makes the round shadows under players, mobs and items weaker or darker", Category.VISUAL, "cloud");
        instance = this;
    }

    public static float strength(float vanilla) { return instance == null || !instance.isEnabled() ? vanilla : vanilla * instance.strength.asFloat() / 100; }
}
