package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.init.Items;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class FovEffects extends Module {
    private final NumberSetting movement = add(new NumberSetting("movement", "Sprinting and speed", "0% keeps the view still", 0, 0, 100, 5, "%"));
    private final NumberSetting bow = add(new NumberSetting("bow", "Drawing a bow", "", 100, 0, 100, 5, "%"));

    public FovEffects() {
        super("fov_effects", "FOV Effects", "Weakens the change of your field of view when you sprint, have speed or draw a bow", Category.VISUAL, "ratio");
    }

    /** What drawing a bow for the given ticks multiplies the field of view with. */
    static float bowFactor(int ticks) {
        float pull = ticks / 20f;
        return 1 - (pull > 1 ? 1 : pull * pull) * 0.15f;
    }

    static float weaken(float factor, float percent) { return 1 + (factor - 1) * percent / 100; }

    @SubscribeEvent public void onFov(FOVUpdateEvent event) {
        boolean drawing = event.entity.isUsingItem() && event.entity.getItemInUse().getItem() == Items.bow;
        float bowPart = drawing ? bowFactor(event.entity.getItemInUseDuration()) : 1;
        event.newfov = weaken(event.newfov / bowPart, movement.asFloat()) * weaken(bowPart, bow.asFloat());
    }
}
