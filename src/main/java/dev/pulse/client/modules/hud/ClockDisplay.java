package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class ClockDisplay extends TextHudModule {
    private final ModeSetting format = add(new ModeSetting("format", "Format", "", "24 hours", "12 hours"));
    private final BooleanSetting realTime = add(new BooleanSetting("realTime", "Real time", "Also show your computer's clock", false));

    public ClockDisplay() {
        super("clock", "In-game Clock", "The time of day in the current world", Category.HUD, "clock", 2, 0, -4, 4);
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean twelve = format.is("12 hours");
        List<Line> lines = new ArrayList<>(2);
        if (mc.theWorld != null || preview) lines.add(new Line("TIME", HudFormat.worldTime(mc.theWorld == null ? 6000 : mc.theWorld.getWorldTime(), twelve)));
        if (realTime.on()) {
            LocalTime now = LocalTime.now();
            lines.add(new Line("REAL", HudFormat.clock(now.getHour(), now.getMinute(), twelve)));
        }
        return lines;
    }
}
