package dev.pulse.client.modules.visual;

import dev.pulse.client.event.EventPriority;
import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;

import java.time.LocalTime;

public final class NightLight extends Module {
    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "", 40, 10, 100, 5, "%"));
    private final BooleanSetting evening = add(new BooleanSetting("evening", "Only in the evening", "By the clock of your computer", false));
    private final NumberSetting from = add(new NumberSetting("from", "From", "", 20, 0, 23, 1, ":00"), evening::on);
    private final NumberSetting until = add(new NumberSetting("until", "Until", "", 7, 0, 23, 1, ":00"), evening::on);

    public NightLight() {
        super("night_light", "Night Light", "Gives the game a warmer colour that is easier on the eyes at night", Category.VISUAL, "sun-dim");
    }

    /** Whether an hour lies in a span that may pass midnight. The same hour twice means the whole day. */
    static boolean within(int hour, int from, int until) {
        if (from == until) return true;
        return from < until ? hour >= from && hour < until : hour >= from || hour < until;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) public void onOverlay(HudRenderEvent event) {
        ScaledResolution resolution = new ScaledResolution();
        float w = resolution.getScaledWidth();
        float h = resolution.getScaledHeight();
        Render2D.setPixelScale(resolution.getScaleFactor());
        if (evening.on() && !within(LocalTime.now().getHour(), from.asInt(), until.asInt())) return;
        Render2D.rect(0, 0, w, h, Colors.alpha(0x60FF7A10, strength.get() / 100));
    }
}
