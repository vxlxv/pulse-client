package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public final class FovEffects extends Module {
    private static FovEffects instance;
    private final NumberSetting movement = add(new NumberSetting("movement", "Sprinting and speed", "0% keeps the view still", 0, 0, 100, 5, "%"));
    private final NumberSetting bow = add(new NumberSetting("bow", "Drawing a bow", "", 100, 0, 100, 5, "%"));

    public FovEffects() {
        super("fov_effects", "FOV Effects", "Weakens the change of your field of view when you sprint, have speed or draw a bow", Category.VISUAL, "ratio");
        instance = this;
    }

    /** What drawing a bow for the given ticks multiplies the field of view with. */
    static float bowFactor(int ticks) {
        float pull = ticks / 20f;
        return 1 - (pull > 1 ? 1 : pull * pull) * 0.15f;
    }

    static float weaken(float factor, float percent) { return 1 + (factor - 1) * percent / 100; }

    /** @param scale the game's own setting for these effects, which is already part of the factor */
    public static float apply(Player player, float factor, float scale) {
        if (instance == null || !instance.isEnabled() || scale <= 0 || player.isScoping()) return factor;
        boolean drawing = player.isUsingItem() && player.getUseItem().is(Items.BOW);
        float bowPart = drawing ? bowFactor(player.getTicksUsingItem()) : 1;
        float full = 1 + (factor - 1) / scale;
        return 1 + (weaken(full / bowPart, instance.movement.asFloat()) * weaken(bowPart, instance.bow.asFloat()) - 1) * scale;
    }
}
