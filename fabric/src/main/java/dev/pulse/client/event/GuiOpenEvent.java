package dev.pulse.client.event;

import net.minecraft.client.gui.screens.Screen;

/** A screen is about to open; listeners may replace it. Null when the current one closes. */
public final class GuiOpenEvent extends Event {
    public Screen gui;

    public GuiOpenEvent(Screen gui) { this.gui = gui; }
}
