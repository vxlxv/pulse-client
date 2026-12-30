package dev.pulse.client.event;

import net.minecraft.world.entity.Entity;

/** The player attacked an entity. */
public final class AttackEntityEvent extends Event {
    public final Entity target;

    public AttackEntityEvent(Entity target) { this.target = target; }
}
