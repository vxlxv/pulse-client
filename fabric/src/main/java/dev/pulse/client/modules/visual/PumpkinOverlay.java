package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;

public final class PumpkinOverlay extends Module {
    private static PumpkinOverlay instance;

    public PumpkinOverlay() {
        super("pumpkin_overlay", "No Pumpkin Overlay", "Removes the dark frame while wearing a pumpkin", Category.VISUAL, "eye");
        instance = this;
    }

    public static boolean isHidden() { return instance != null && instance.isEnabled(); }
}
