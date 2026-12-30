package dev.pulse.client.event;

/** A sound is about to be played. Cancelling silences it. */
public final class PlaySoundEvent extends Event {
    /** For example entity.pig.ambient. */
    public final String name;

    public PlaySoundEvent(String name) { this.name = name; }
}
