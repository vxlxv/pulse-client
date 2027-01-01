package dev.pulse.client.modules.visual;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.TextSetting;

public final class Watermark extends HudModule {
    private static final float LOGO = 14;

    private final TextSetting label = add(new TextSetting("label", "Text", "Empty shows only the logo", "Pulse Client", 40));
    private final BooleanSetting logo = add(new BooleanSetting("logo", "Logo", "", true));

    public Watermark() {
        super("watermark", "Watermark", "The Pulse logo and a text of your own on the screen, for screenshots and videos", Category.VISUAL, "stamp");
    }

    @Override public boolean hasContent() { return logo.on() || !label.get().isEmpty(); }

    @Override public float width(boolean preview) {
        float text = label.get().isEmpty() ? 0 : textWidth(label.get()) + 5;
        return 5 + (logo.on() ? LOGO + 5 : 0) + text;
    }

    @Override public float height(boolean preview) { return LOGO + 8; }

    @Override protected void draw(float partialTicks, boolean preview) {
        if (logo.on()) Render2D.logo(5, 4, LOGO);
        if (!label.get().isEmpty()) text(label.get(), logo.on() ? LOGO + 10 : 5, 5.5f, textColor.argb());
    }
}
