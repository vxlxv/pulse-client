package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;

public final class BeaconBeams extends Module {
    private static BeaconBeams instance;

    private final ModeSetting hide = add(new ModeSetting("hide", "Hide", "", "All", "Near ones"));
    private final NumberSetting distance = add(new NumberSetting("distance", "Near means within", "", 16, 4, 64, 4, " blocks"), () -> hide.is("Near ones"));

    public BeaconBeams() {
        super("beacon_beams", "Hide Beacon Beams", "Removes the light beams of beacons, all of them or only near ones", Category.WORLD, "lightbulb-off");
        instance = this;
    }

    /** Position of the beacon relative to the camera. Height does not matter, as beams reach the sky. */
    public static boolean hides(double x, double z) {
        return instance != null && instance.isEnabled() && (instance.hide.is("All") || Math.hypot(x + 0.5, z + 0.5) < instance.distance.get());
    }
}
