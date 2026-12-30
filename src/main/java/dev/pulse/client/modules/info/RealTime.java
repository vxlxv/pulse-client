package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public final class RealTime extends TextHudModule {
    private final ModeSetting format = add(new ModeSetting("format", "Format", "", "24 hours", "12 hours"));
    private final BooleanSetting seconds = add(new BooleanSetting("seconds", "Seconds", "Include seconds", false));
    private final BooleanSetting date = add(new BooleanSetting("date", "Date", "Include the calendar date", false));

    public RealTime() {
        super("real_time", "Real-World Clock", "Your computer's real-world time", Category.HUD, "clock");
    }

    @Override protected List<Line> lines(boolean preview) {
        LocalDateTime now = preview ? LocalDateTime.of(2026, 1, 2, 0, 5, 9) : LocalDateTime.now();
        return Collections.singletonList(new Line("REAL",
                InfoFormat.realTime(now, format.is("12 hours"), seconds.on(), date.on())));
    }
}
