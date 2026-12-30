package dev.pulse.client.hud;

import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;

import java.util.List;

/** A HUD element made of "label value" lines. */
public abstract class TextHudModule extends HudModule {
    private static final float PAD_X = 6;
    private static final float PAD_Y = 4;
    private static final float GAP = 4;

    public static final class Line {
        final String label;
        final String value;
        final int valueColor;

        /** @param label may be empty; valueColor 0 uses the element's text colour */
        public Line(String label, String value, int valueColor) {
            this.label = label;
            this.value = value;
            this.valueColor = valueColor;
        }

        public Line(String label, String value) { this(label, value, 0); }
    }

    public final ColorSetting labelColor = add(new ColorSetting("labelColor", "Label colour", "", Theme.PURPLE));

    private List<Line> cached;
    private long cachedFrame = -1;
    private boolean cachedPreview;

    protected TextHudModule(String id, String name, String description, Category category, String icon, int anchorX, int anchorY, double offsetX, double offsetY) {
        super(id, name, description, category, icon, anchorX, anchorY, offsetX, offsetY);
    }

    /** An element that takes the first free place when it is switched on. */
    protected TextHudModule(String id, String name, String description, Category category, String icon) {
        super(id, name, description, category, icon);
    }

    /** Lines to show now. With preview, return sample lines if there is no live data. */
    protected abstract List<Line> lines(boolean preview);

    private List<Line> current(boolean preview) {
        if (cachedFrame != HudRenderer.frame() || cachedPreview != preview) {
            cached = lines(preview);
            cachedFrame = HudRenderer.frame();
            cachedPreview = preview;
        }
        return cached;
    }

    @Override public boolean hasContent() { return !current(false).isEmpty(); }

    @Override public float width(boolean preview) {
        float width = 0;
        for (Line line : current(preview)) width = Math.max(width, lineWidth(line));
        return width + PAD_X * 2;
    }

    @Override public float height(boolean preview) { return current(preview).size() * lineHeight() + PAD_Y * 2 - 1; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float y = PAD_Y - 0.5f;
        for (Line line : current(preview)) {
            float x = PAD_X;
            if (!line.label.isEmpty()) {
                text(line.label, x, y, labelColor.argb());
                x += textWidth(line.label) + GAP;
            }
            text(line.value, x, y, line.valueColor == 0 ? textColor.argb() : line.valueColor);
            y += lineHeight();
        }
    }

    private float lineWidth(Line line) {
        return line.label.isEmpty() ? textWidth(line.value) : textWidth(line.label) + GAP + textWidth(line.value);
    }
}
