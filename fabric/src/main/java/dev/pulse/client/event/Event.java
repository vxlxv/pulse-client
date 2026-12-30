package dev.pulse.client.event;

/** Something that happened in the game. Cancelling only has an effect where the event says so. */
public abstract class Event {
    private boolean canceled;

    public final boolean isCanceled() { return canceled; }

    public final void setCanceled(boolean canceled) { this.canceled = canceled; }
}
