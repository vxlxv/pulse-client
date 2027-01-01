package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ColorFilter extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Sunset", "Cold", "Old photo", "Forest", "Dream", "Own colour"));
    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "", 15, 5, 50, 1, "%"));
    private final ColorSetting own = add(new ColorSetting("own", "Own colour", "", Theme.PURPLE), () -> style.is("Own colour"));

    public ColorFilter() {
        super("color_filter", "Color Filter", "Lays a light tint over the picture for a mood", Category.VISUAL, "palette");
    }

    /** The tint from top to bottom. */
    static int[] tint(String style) {
        switch (style) {
            case "Cold": return new int[] {0xFF3D8BFF, 0xFF9AD8FF};
            case "Old photo": return new int[] {0xFFB08D57, 0xFF7A5A2E};
            case "Forest": return new int[] {0xFF2E8B57, 0xFFB7D66B};
            case "Dream": return new int[] {0xFFFF8AD8, 0xFF8A7BFF};
            default: return new int[] {0xFFFF6A3D, 0xFFFFC04D};
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        int[] tint = style.is("Own colour") ? new int[] {own.argb(), own.argb()} : tint(style.get());
        double opacity = strength.get() / 100;
        Render2D.verticalGradient(0, 0, w, h, 0, Colors.alpha(tint[0], opacity), Colors.alpha(tint[1], opacity));
    }
}
