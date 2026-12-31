package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class PhotoGrid extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Thirds", "Golden ratio", "Cross", "Diagonals"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0x60FFFFFF));

    public PhotoGrid() {
        super("photo_grid", "Photo Grid", "Guide lines that help to compose a screenshot or a build", Category.VISUAL, "grid-3x3");
    }

    /** Where the lines are, as shares of the picture. */
    static float[] lines(String style) {
        switch (style) {
            case "Thirds": return new float[] {1 / 3f, 2 / 3f};
            case "Golden ratio": return new float[] {0.382f, 0.618f};
            case "Cross": return new float[] {0.5f};
            default: return new float[0];
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        for (float share : lines(style.get())) {
            Render2D.rect(w * share, 0, 0.5f, h, color.argb());
            Render2D.rect(0, h * share, w, 0.5f, color.argb());
        }
        if (!style.is("Diagonals")) return;
        Render2D.line(0, 0, w, h, 0.5f, color.argb());
        Render2D.line(0, h, w, 0, 0.5f, color.argb());
    }
}
