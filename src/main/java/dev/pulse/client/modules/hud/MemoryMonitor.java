package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ModeSetting;

import java.util.Collections;
import java.util.List;

public final class MemoryMonitor extends TextHudModule {
    private final ModeSetting display = add(new ModeSetting("display", "Display", "", "Both", "Percent", "Megabytes"));

    public MemoryMonitor() {
        super("memory", "Memory Monitor", "How much of the game's memory is in use", Category.PERFORMANCE, "memory-stick", 2, 0, -4, 24);
    }

    @Override public String[] keywords() { return new String[] {"ram"}; }

    @Override protected List<Line> lines(boolean preview) {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory() >> 20;
        long max = runtime.maxMemory() >> 20;
        long percent = used * 100 / max;
        String text = display.is("Percent") ? percent + "%" : display.is("Megabytes") ? used + " / " + max + " MB" : percent + "%  " + used + " MB";
        return Collections.singletonList(new Line("MEM", text, percent > 90 ? Theme.DANGER : 0));
    }
}
