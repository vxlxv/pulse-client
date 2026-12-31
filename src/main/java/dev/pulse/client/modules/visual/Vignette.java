package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class Vignette extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the strength", 0xA0000000));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "How far it reaches into the picture", 30, 10, 50, 5, "%"));

    public Vignette() {
        super("vignette", "Vignette", "Fades the edges of the picture into a colour", Category.VISUAL, "focus");
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        float x = w * size.asFloat() / 100;
        float y = h * size.asFloat() / 100;
        int edge = color.argb();
        int clear = Colors.withAlpha(edge, 0);
        Render2D.horizontalGradient(0, 0, x, h, 0, edge, clear);
        Render2D.horizontalGradient(w - x, 0, x, h, 0, clear, edge);
        Render2D.verticalGradient(0, 0, w, y, 0, edge, clear);
        Render2D.verticalGradient(0, h - y, w, y, 0, clear, edge);
    }
}
