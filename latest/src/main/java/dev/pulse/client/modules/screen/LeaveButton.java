package dev.pulse.client.modules.screen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;

/** The button of the pause menu that leaves the world. */
public final class LeaveButton {
    private LeaveButton() { }

    /** Null if there is none. */
    public static Button of(Screen screen) {
        return screen.children().stream().filter(DraftIconButton.class::isInstance).map(Button.class::cast).findFirst().orElse(null);
    }
}
