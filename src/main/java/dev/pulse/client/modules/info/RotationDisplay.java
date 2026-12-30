package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.NumberSetting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RotationDisplay extends TextHudModule {
    private final NumberSetting decimals = add(new NumberSetting("decimals", "Decimals", "Decimal places for yaw and pitch", 1, 0, 2, 1));

    public RotationDisplay() {
        super("rotation", "Rotation Display", "Your yaw and pitch", Category.HUD, "crosshair");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.thePlayer == null) {
            return preview ? Collections.singletonList(new Line("ROT", "180.0 / 0.0")) : Collections.<Line>emptyList();
        }
        List<Line> lines = new ArrayList<>(2);
        lines.add(new Line("YAW", InfoFormat.angle(InfoFormat.yaw(mc.thePlayer.rotationYaw), decimals.asInt())));
        lines.add(new Line("PITCH", InfoFormat.angle(mc.thePlayer.rotationPitch, decimals.asInt())));
        return lines;
    }
}
