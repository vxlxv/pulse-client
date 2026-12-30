package dev.pulse.client.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import java.util.ArrayList;
import java.util.List;

/** Finds room on the screen for elements that have no fixed default position. */
final class HudPlacement {
    static final double UNPLACED = -1;
    private static final float MARGIN = 4;
    private static final float STEP = 4;

    private HudPlacement() { }

    static void place(HudModule element) {
        ScaledResolution screen = new ScaledResolution(Minecraft.getMinecraft());
        float w = screen.getScaledWidth();
        float h = screen.getScaledHeight();
        float width = element.width(true) * element.scale.asFloat();
        float height = element.height(true) * element.scale.asFloat();
        // Elements that are switched off keep their place if there is enough room.
        float[] place = find(width, height, w, h, taken(element, w, h, true));
        if (place == null) place = find(width, height, w, h, taken(element, w, h, false));
        if (place == null) place = new float[] {MARGIN, MARGIN};
        element.moveTo(place[0], place[1], w, h);
    }

    /** Whether the element would cover another one that is switched on. */
    static boolean collides(HudModule element) {
        ScaledResolution screen = new ScaledResolution(Minecraft.getMinecraft());
        float w = screen.getScaledWidth();
        float h = screen.getScaledHeight();
        return !isFree(element.x(w, true), element.y(h, true), element.width(true) * element.scale.asFloat(), element.height(true) * element.scale.asFloat(), taken(element, w, h, false));
    }

    private static List<float[]> taken(HudModule element, float w, float h, boolean withDisabled) {
        List<float[]> taken = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) {
            if (module == element || !(module instanceof HudModule) || ((HudModule) module).isUnplaced() || !withDisabled && !module.isEnabled()) continue;
            HudModule other = (HudModule) module;
            taken.add(new float[] {other.x(w, true), other.y(h, true), other.width(true) * other.scale.asFloat(), other.height(true) * other.scale.asFloat()});
        }
        // Crosshair, hotbar with hearts, and the open chat stay free.
        taken.add(new float[] {w / 2 - 70, h / 2 - 50, 140, 100});
        taken.add(new float[] {w / 2 - 95, h - 60, 190, 60});
        return taken;
    }

    /** Searches down the left edge, then the right edge, then inwards. Rectangles are x, y, width, height. Null if nothing is free. */
    static float[] find(float w, float h, float screenW, float screenH, List<float[]> taken) {
        for (float inset = MARGIN; inset <= (screenW - w) / 2; inset += STEP) {
            for (float x : new float[] {inset, screenW - inset - w}) {
                for (float y = MARGIN; y + h <= screenH - MARGIN; y += STEP) if (isFree(x, y, w, h, taken)) return new float[] {x, y};
            }
        }
        return null;
    }

    private static boolean isFree(float x, float y, float w, float h, List<float[]> taken) {
        for (float[] other : taken) if (x < other[0] + other[2] && other[0] < x + w && y < other[1] + other[3] && other[1] < y + h) return false;
        return true;
    }
}
