package dev.pulse.client.event;

/** The game has drawn its own HUD. */
public final class HudRenderEvent extends Event {
    public final float partialTicks;

    public HudRenderEvent(float partialTicks) { this.partialTicks = partialTicks; }
}
