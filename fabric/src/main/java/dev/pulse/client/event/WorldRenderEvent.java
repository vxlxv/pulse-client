package dev.pulse.client.event;

/** The world is about to be drawn. Shapes added now with {@link dev.pulse.client.render.WorldShapes} become part of it. */
public final class WorldRenderEvent extends Event {
    public final float partialTicks;

    public WorldRenderEvent(float partialTicks) { this.partialTicks = partialTicks; }
}
