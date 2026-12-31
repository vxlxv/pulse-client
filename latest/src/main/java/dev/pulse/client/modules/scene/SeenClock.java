package dev.pulse.client.modules.scene;

import net.minecraft.core.Holder;
import net.minecraft.world.clock.ClockInstance;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.WorldClock;

/** The clocks of the world with the time that Time Changer shows. */
public record SeenClock(ClockManager real) implements ClockManager {
    @Override public ClockInstance getInstance(Holder<WorldClock> definition) {
        return TimeChanger.isActive() ? new Fixed(TimeChanger.time()) : real.getInstance(definition);
    }

    private record Fixed(long totalTicks) implements ClockInstance {
        @Override public float partialTick() { return 0; }
        @Override public float rate() { return 0; }
        @Override public boolean isPaused() { return true; }
    }
}
