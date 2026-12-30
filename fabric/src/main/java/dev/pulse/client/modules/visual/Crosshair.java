package dev.pulse.client.modules.visual;

import dev.pulse.client.event.HudElementEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.world.phys.EntityHitResult;

public final class Crosshair extends Module {
    private final ModeSetting shape = add(new ModeSetting("shape", "Shape", "", "Cross", "Cross and dot", "Dot", "Circle", "T"));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "Length of the lines, or radius of the circle", 5, 1, 20, 0.5));
    private final NumberSetting gap = add(new NumberSetting("gap", "Gap", "Space around the centre", 2, 0, 10, 0.5));
    private final NumberSetting thickness = add(new NumberSetting("thickness", "Thickness", "", 1, 0.5, 5, 0.5));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xFFFFFFFF));
    private final BooleanSetting outline = add(new BooleanSetting("outline", "Outline", "Dark edge that keeps it visible on bright ground", true));
    private final BooleanSetting highlight = add(new BooleanSetting("highlight", "Highlight target", "Change colour while an entity is within reach", false));
    private final ColorSetting targetColor = add(new ColorSetting("targetColor", "Target colour", "", Theme.DANGER), highlight::on);
    private final BooleanSetting cooldown = add(new BooleanSetting("cooldown", "Attack cooldown", "A small bar below until your next hit has full strength", true));
    private final BooleanSetting thirdPerson = add(new BooleanSetting("thirdPerson", "Show in third person", "", false));

    public Crosshair() {
        super("crosshair", "Crosshair", "Replaces the crosshair with one you design yourself", Category.VISUAL, "crosshair");
    }

    @SubscribeEvent public void onOverlay(HudElementEvent event) {
        if (event.element != HudElementEvent.Element.CROSSHAIR) return;
        Minecraft mc = Minecraft.getInstance();
        boolean debugAxes = mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
        if (debugAxes || mc.player.isSpectator()) return;
        event.setCanceled(true);
        if (!mc.options.getCameraType().isFirstPerson() && !thirdPerson.on()) return;
        ScaledResolution resolution = new ScaledResolution();
        Render2D.setPixelScale(resolution.getScaleFactor());
        boolean onTarget = highlight.on() && mc.hitResult instanceof EntityHitResult;
        float x = resolution.getScaledWidth() / 2f;
        float y = resolution.getScaledHeight() / 2f;
        int main = onTarget ? targetColor.argb() : color.argb();
        if (outline.on()) draw(x, y, 0.5f, Colors.withAlpha(0, (main >>> 24) * 3 / 4));
        draw(x, y, 0, main);
        float ready = mc.player.getAttackStrengthScale(0);
        if (cooldown.on() && ready < 1) {
            Render2D.rounded(x - 8, y + 11, 16, 1.6f, 0.8f, 0x80000000);
            Render2D.rounded(x - 8, y + 11, Math.max(1.6f, 16 * ready), 1.6f, 0.8f, main);
        }
    }

    /** @param grow extra width on every side, used for the outline */
    private void draw(float x, float y, float grow, int argb) {
        float half = thickness.asFloat() / 2 + grow;
        float length = size.asFloat();
        if (shape.is("Circle")) {
            float radius = length + half;
            Render2D.outline(x - radius, y - radius, radius * 2, radius * 2, radius, half * 2, argb);
            return;
        }
        if (shape.is("Dot") || shape.is("Cross and dot")) Render2D.circle(x, y, half + 0.25f, argb);
        if (shape.is("Dot")) return;
        float near = gap.asFloat() - grow;
        float span = length + grow * 2;
        Render2D.rect(x - near - span, y - half, span, half * 2, argb);
        Render2D.rect(x + near, y - half, span, half * 2, argb);
        Render2D.rect(x - half, y + near, half * 2, span, argb);
        if (!shape.is("T")) Render2D.rect(x - half, y - near - span, half * 2, span, argb);
    }
}
