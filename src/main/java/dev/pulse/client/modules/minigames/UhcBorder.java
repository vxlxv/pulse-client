package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import net.minecraft.world.border.WorldBorder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class UhcBorder extends TextHudModule {
    /** Minecraft's border is 60 million blocks wide until a server sets one. */
    static final double NONE = 5.0e7;

    private final GameTracker tracker;

    UhcBorder(GameTracker tracker) {
        super("uhc_border", "UHC Border Timer", "Shows UHC border size and shrink timing from WorldBorder", Category.MINIGAMES, "scan", 1, 0, 152.5, 188);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        if (preview) {
            lines.add(new Line("State", "Shrinking", Theme.WARNING));
            lines.add(new Line("Time", "08:32"));
            lines.add(new Line("Size", "824 -> 100"));
            return lines;
        }
        if (!"UHC".equals(tracker.mode()) || mc.theWorld == null) return lines;
        WorldBorder border = mc.theWorld.getWorldBorder();
        if (border.getDiameter() > NONE) {
            lines.add(new Line("Border", "none"));
            return lines;
        }
        long time = border.getTimeUntilTarget();
        boolean shrinking = time > 0 && border.getTargetSize() < border.getDiameter();
        boolean outside = mc.thePlayer != null
                && Math.abs(mc.thePlayer.posX - border.getCenterX()) > border.getTargetSize() / 2
                || mc.thePlayer != null
                && Math.abs(mc.thePlayer.posZ - border.getCenterZ()) > border.getTargetSize() / 2;
        int stateColor = outside ? Theme.DANGER : shrinking ? Theme.WARNING : Theme.SUCCESS;
        lines.add(new Line("State", shrinking ? "Shrinking" : "Stable", stateColor));
        lines.add(new Line("Time", format(time)));
        lines.add(new Line("Size", Math.round(border.getDiameter()) + " -> " + Math.round(border.getTargetSize())));
        return lines;
    }

    private static String format(long millis) {
        long seconds = Math.max(0, millis / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override public float width(boolean preview) { return 145; }
}
