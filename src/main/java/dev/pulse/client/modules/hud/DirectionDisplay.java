package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.util.MathHelper;

public final class DirectionDisplay extends HudModule {
    private static final float STRIP = 140;
    private static final float DEGREES_PER_UNIT = 1.15f;

    private final ModeSetting style = add(new ModeSetting("style", "Style", "Sliding compass or plain text", "Compass", "Text"));
    private final BooleanSetting degrees = add(new BooleanSetting("degrees", "Degrees", "Show the exact heading", true));

    public DirectionDisplay() {
        super("direction", "Direction Display", "Compass with your current heading", Category.HUD, "compass", 1, 0, 0, 4);
    }

    @Override public String[] keywords() { return new String[] {"compass", "heading", "facing"}; }

    @Override public float width(boolean preview) { return style.is("Text") ? textWidth(label(heading(1))) + 12 : STRIP; }

    @Override public float height(boolean preview) { return style.is("Text") ? 18 : degrees.on() ? 30 : 20; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float heading = heading(partialTicks);
        if (style.is("Text")) {
            text(label(heading), 6, 3.5f, textColor.argb());
            return;
        }
        for (int mark = 0; mark < 360; mark += 15) {
            float offset = HudFormat.angleBetween(heading, mark) / DEGREES_PER_UNIT;
            float edge = 1 - Math.abs(offset) / (STRIP / 2 - 4);
            if (edge <= 0) continue;
            float x = STRIP / 2 + offset;
            float fade = Math.min(1, edge * 2.5f);
            if (mark % 45 == 0) {
                String point = HudFormat.compassPoint(mark);
                int color = mark == 0 ? Theme.secondary() : mark % 90 == 0 ? textColor.argb() : Theme.TEXT_MUTED;
                text(point, x - textWidth(point) / 2, 5, Colors.alpha(color, fade));
            } else {
                Render2D.rect(x - 0.4f, 9, 0.8f, 4, Colors.alpha(Theme.TEXT_FAINT, fade));
            }
        }
        Render2D.rounded(STRIP / 2 - 5, 1.5f, 10, 1.5f, 0.75f, Theme.primary());
        if (degrees.on()) {
            String value = Math.round(heading) % 360 + "\u00b0";
            text(value, STRIP / 2 - textWidth(value) / 2, 17, Theme.TEXT_MUTED);
        }
    }

    private String label(float heading) {
        return HudFormat.compassPoint(heading) + (degrees.on() ? "  " + Math.round(heading) % 360 + "\u00b0" : "");
    }

    private static float heading(float partialTicks) {
        if (mc.thePlayer == null) return 0;
        float yaw = mc.thePlayer.prevRotationYaw + MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw - mc.thePlayer.prevRotationYaw) * partialTicks;
        return HudFormat.bearing(yaw);
    }
}
