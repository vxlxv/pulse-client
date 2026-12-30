package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DayCounter extends TextHudModule {
    private final BooleanSetting played = add(new BooleanSetting("played", "Played time", "Add the played time of the world", false));

    public DayCounter() {
        super("day_counter", "Day Counter", "The current Minecraft day and optional world played time", Category.HUD, "calendar");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.theWorld == null) return preview ? Collections.singletonList(new Line("DAY", "1")) : Collections.<Line>emptyList();
        long worldTime = mc.theWorld.getWorldTime();
        List<Line> lines = new ArrayList<>(2);
        lines.add(new Line("DAY", String.valueOf(InfoFormat.currentDay(worldTime))));
        if (played.on()) {
            long ticks = mc.theWorld.getWorldInfo().getWorldTotalTime();
            long hours = ticks / 72000L;
            long minutes = ticks / 1200L % 60L;
            lines.add(new Line("PLAYED", hours + "h " + minutes + "m"));
        }
        return lines;
    }
}
