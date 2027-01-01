package dev.pulse.client.modules.extra;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.List;

public final class SleepTimer extends TextHudModule {
    private long stableTime;
    private long stableAt;

    public SleepTimer() {
        super("sleep_timer", "Sleep Timer", "Time until beds can be used", Category.HUD, "bed");
    }

    @Override protected void onEnable() {
        stableTime = mc.level == null ? 0 : mc.level.getDayTime();
        stableAt = System.currentTimeMillis();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.level == null) return;
        long time = mc.level.getDayTime();
        if (time != stableTime) {
            stableTime = time;
            stableAt = System.currentTimeMillis();
        }
    }

    @Override public boolean hasContent() {
        if (mc.level == null || mc.player == null || mc.level.dimension() != Level.OVERWORLD) return false;
        long time = mc.level.getDayTime();
        boolean raining = mc.level.isRaining();
        boolean thundering = mc.level.isThundering();
        if (SleepTimerLogic.canSleep(time, raining, thundering)) return true;
        boolean stopped = SleepTimerLogic.stopped(stableTime, time, System.currentTimeMillis() - stableAt);
        return !stopped;
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) return Collections.singletonList(new Line("SLEEP", "3:20"));
        if (!hasContent()) return Collections.emptyList();
        long time = mc.level.getDayTime();
        long ticks = SleepTimerLogic.ticksUntil(time, mc.level.isRaining(), mc.level.isThundering());
        return Collections.singletonList(new Line("SLEEP", SleepTimerLogic.format(ticks)));
    }
}
