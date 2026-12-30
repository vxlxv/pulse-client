package dev.pulse.client.event;

import dev.pulse.client.render.Gfx;
import net.minecraft.client.gui.GuiGraphics;

/** The game is about to draw one part of its own HUD. Cancelling hides it. */
public final class HudElementEvent extends Event {
    public enum Element { HEALTH, FOOD, ARMOR, AIR, EXPERIENCE, HOTBAR, MOUNT_HEALTH, CROSSHAIR }

    public final Element element;

    public HudElementEvent(Element element) { this.element = element; }

    /** @return whether the part should be left out */
    public static boolean hides(GuiGraphics graphics, Element element) {
        HudElementEvent event = new HudElementEvent(element);
        Gfx.with(graphics, () -> EventBus.INSTANCE.post(event));
        return event.isCanceled();
    }
}
