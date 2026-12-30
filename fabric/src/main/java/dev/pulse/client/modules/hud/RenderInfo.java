package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RenderInfo extends TextHudModule {
    /** Vanilla's own debug text, e.g. "E: 3/40, SD: 12". */
    private static final Pattern RATIO = Pattern.compile("^E: (\\d+)/(\\d+)");

    public RenderInfo() {
        super("render_info", "Render Information", "Chunks and entities being drawn, and the render distance", Category.PERFORMANCE, "boxes", 2, 0, -4, 64);
    }

    @Override public String[] keywords() { return new String[] {"chunks"}; }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.level == null) {
            return preview ? Arrays.asList(new Line("CHUNKS", "120 / 1024"), new Line("ENTITIES", "8 / 24"), new Line("DISTANCE", "8")) : Collections.<Line>emptyList();
        }
        return Arrays.asList(new Line("CHUNKS", mc.levelRenderer.countRenderedSections() + " / " + (int) mc.levelRenderer.getTotalSections()),
                new Line("ENTITIES", ratio(mc.levelRenderer.getEntityStatistics())), new Line("DISTANCE", String.valueOf(mc.options.renderDistance().get())));
    }

    static String ratio(String debug) {
        Matcher matcher = RATIO.matcher(debug == null ? "" : debug);
        return matcher.find() ? matcher.group(1) + " / " + matcher.group(2) : "?";
    }
}
