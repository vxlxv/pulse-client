package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;

public final class FpsCounter extends TextHudModule {
    private final BooleanSetting average = add(new BooleanSetting("average", "Average", "Mean over the last minute", false));
    private final BooleanSetting minimum = add(new BooleanSetting("minimum", "Minimum", "Lowest second of the last minute", false));
    private final BooleanSetting maximum = add(new BooleanSetting("maximum", "Maximum", "Highest second of the last minute", false));

    private final RollingStats stats = new RollingStats(60);
    private int ticks;

    public FpsCounter() {
        super("fps", "FPS Counter", "Frames per second, with optional average, minimum and maximum", Category.HUD, "gauge", 0, 0, 4, 4);
    }

    @Override public boolean enabledByDefault() { return true; }

    @Override protected void onEnable() {
        stats.clear();
        ticks = 0;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ++ticks % 20 == 0) stats.add(Minecraft.getDebugFPS());
    }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>(4);
        lines.add(new Line("FPS", String.valueOf(Minecraft.getDebugFPS())));
        if (average.on()) lines.add(new Line("AVG", String.valueOf(Math.round(stats.average()))));
        if (minimum.on()) lines.add(new Line("MIN", String.valueOf(Math.round(stats.min()))));
        if (maximum.on()) lines.add(new Line("MAX", String.valueOf(Math.round(stats.max()))));
        return lines;
    }
}
