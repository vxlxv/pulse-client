package dev.pulse.client.event;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

/** Something that concerns an open screen. Cancelling input keeps it from the screen. */
public abstract class ScreenEvent extends Event {
    public final Screen gui;

    protected ScreenEvent(Screen gui) { this.gui = gui; }

    /** The screen was drawn; what is drawn now ends up on top. */
    public static final class Draw extends ScreenEvent {
        public Draw(Screen gui) { super(gui); }
    }

    /** A key was pressed or repeats while held. */
    public static final class Key extends ScreenEvent {
        public final KeyEvent input;
        public final int key;
        public final boolean repeat;

        public Key(Screen gui, KeyEvent input, boolean repeat) {
            super(gui);
            this.input = input;
            this.key = input.key();
            this.repeat = repeat;
        }
    }

    /** A character was typed. */
    public static final class Typed extends ScreenEvent {
        public final char character;

        public Typed(Screen gui, char character) {
            super(gui);
            this.character = character;
        }
    }

    /** A mouse button changed. The position is in GUI units. */
    public static final class Click extends ScreenEvent {
        public final int button;
        public final boolean pressed;
        public final double x;
        public final double y;

        public Click(Screen gui, int button, boolean pressed, double x, double y) {
            super(gui);
            this.button = button;
            this.pressed = pressed;
            this.x = x;
            this.y = y;
        }
    }
}
