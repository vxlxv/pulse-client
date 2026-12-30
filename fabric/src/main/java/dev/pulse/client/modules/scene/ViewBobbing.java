package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;

public final class ViewBobbing extends Module {
    private static ViewBobbing instance;

    private final BooleanSetting world = add(new BooleanSetting("world", "Camera", "Let the view sway while walking", false));
    private final BooleanSetting hand = add(new BooleanSetting("hand", "Hand", "Let the hand sway while walking", true));

    public ViewBobbing() {
        super("view_bobbing", "View Bobbing", "Choose whether the camera, the hand or neither sways. Needs View Bobbing on in the video settings", Category.VISUAL, "footprints");
        instance = this;
    }

    public static boolean camera() { return instance == null || !instance.isEnabled() || instance.world.on(); }
    public static boolean hand() { return instance == null || !instance.isEnabled() || instance.hand.on(); }
}
