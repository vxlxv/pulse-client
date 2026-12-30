package dev.pulse.client.event;

/** Input while no screen is open. */
public abstract class InputEvent extends Event {
    /** A key was pressed; repeats are not reported. */
    public static final class KeyInputEvent extends InputEvent {
        public final int key;

        public KeyInputEvent(int key) { this.key = key; }
    }

    /** A mouse button was pressed. */
    public static final class MouseInputEvent extends InputEvent {
        public final int button;

        public MouseInputEvent(int button) { this.button = button; }
    }
}
