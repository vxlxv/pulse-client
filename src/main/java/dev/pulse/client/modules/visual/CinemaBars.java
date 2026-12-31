package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.ModeSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class CinemaBars extends Module {
    private static final float FADE_MS = 500;

    private final ModeSetting format = add(new ModeSetting("format", "Format", "", "2.39 : 1", "2 : 1", "1.85 : 1", "4 : 3"));

    private long since;

    public CinemaBars() {
        super("cinema_bars", "Cinema Bars", "Black bars like in a film, for videos and screenshots", Category.VISUAL, "clapperboard");
    }

    @Override protected void onEnable() { since = System.currentTimeMillis(); }

    /** Width of the bars at the sides and height of those above and below; one of them is 0. */
    static float[] bars(float w, float h, String format) {
        String[] parts = format.split(" : ");
        float ratio = Float.parseFloat(parts[0]) / Float.parseFloat(parts[1]);
        return new float[] {Math.max(0, (w - h * ratio) / 2), Math.max(0, (h - w / ratio) / 2)};
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        float shown = Math.min(1, (System.currentTimeMillis() - since) / FADE_MS);
        float[] bars = bars(w, h, format.get());
        float x = bars[0] * shown;
        float y = bars[1] * shown;
        if (x > 0) {
            Render2D.rect(0, 0, x, h, 0xFF000000);
            Render2D.rect(w - x, 0, x, h, 0xFF000000);
        }
        if (y > 0) {
            Render2D.rect(0, 0, w, y, 0xFF000000);
            Render2D.rect(0, h - y, w, y, 0xFF000000);
        }
    }
}
