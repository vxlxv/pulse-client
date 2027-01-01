package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.TextSetting;

import java.util.ArrayList;
import java.util.List;

public final class Notes extends TextHudModule {
    private final TextSetting line1 = add(new TextSetting("line1", "Line 1", "First line of your note", "", 160));
    private final TextSetting line2 = add(new TextSetting("line2", "Line 2", "Second line of your note", "", 160));
    private final TextSetting line3 = add(new TextSetting("line3", "Line 3", "Third line of your note", "", 160));
    private final TextSetting line4 = add(new TextSetting("line4", "Line 4", "Fourth line of your note", "", 160));

    public Notes() {
        super("notes", "Notes", "Up to four lines of text you choose", Category.HUD, "notebook-pen");
    }

    @Override public boolean hasContent() { return super.hasContent(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>(4);
        if (preview) {
            lines.add(new Line("", "Sample note"));
            lines.add(new Line("", "Second line"));
            return lines;
        }
        add(lines, line1.get());
        add(lines, line2.get());
        add(lines, line3.get());
        add(lines, line4.get());
        return lines;
    }

    private static void add(List<Line> lines, String text) {
        if (text != null && !text.trim().isEmpty()) lines.add(new Line("", text));
    }
}
