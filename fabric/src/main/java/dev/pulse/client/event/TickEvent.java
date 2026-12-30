package dev.pulse.client.event;

public abstract class TickEvent extends Event {
    public enum Phase { START, END }

    public final Phase phase;

    protected TickEvent(Phase phase) { this.phase = phase; }

    /** 20 times per second, also in menus. */
    public static final class ClientTickEvent extends TickEvent {
        public ClientTickEvent(Phase phase) { super(phase); }
    }

    /** Once per frame, around everything that is drawn. */
    public static final class RenderTickEvent extends TickEvent {
        public final float renderTickTime;

        public RenderTickEvent(Phase phase, float renderTickTime) {
            super(phase);
            this.renderTickTime = renderTickTime;
        }
    }
}
