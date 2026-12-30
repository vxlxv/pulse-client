package dev.pulse.client.event;

/** A mouse button or the wheel was used while no screen is open. Cancelling keeps it from the game. */
public final class MouseEvent extends Event {
    /** -1 for the wheel. */
    public final int button;
    public final boolean buttonstate;
    public final double dwheel;

    public MouseEvent(int button, boolean buttonstate, double dwheel) {
        this.button = button;
        this.buttonstate = buttonstate;
        this.dwheel = dwheel;
    }
}
