package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;
import java.util.List;

public final class SleepTimer extends TextHudModule {
    private long stableTime;
    private long stableAt;

    public SleepTimer() {
        super("sleep_timer", "Sleep Timer", "Time until beds can be used", Category.HUD, "bed");
    }

    @Override protected void onEnable() {
        stableTime = mc.theWorld == null ? 0 : mc.theWorld.getWorldTime();
        stableAt = System.currentTimeMillis();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null) return;
        long time = mc.theWorld.getWorldTime();
        if (time != stableTime) {
            stableTime = time;
            stableAt = System.currentTimeMillis();
        }
    }

    @Override public boolean hasContent() {
        if (mc.theWorld == null || mc.thePlayer == null || mc.thePlayer.dimension != 0) return false;
        long time = mc.theWorld.getWorldTime();
        boolean raining = mc.theWorld.isRaining();
        boolean thundering = mc.theWorld.isThundering();
        if (SleepTimerLogic.canSleep(time, raining, thundering)) return true;
        boolean stopped = SleepTimerLogic.stopped(stableTime, time, System.currentTimeMillis() - stableAt);
        boolean cycle = mc.theWorld.getGameRules().getBoolean("doDaylightCycle");
        return cycle || !stopped;
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) return Collections.singletonList(new Line("SLEEP", "3:20"));
        if (!hasContent()) return Collections.emptyList();
        long time = mc.theWorld.getWorldTime();
        long ticks = SleepTimerLogic.ticksUntil(time, mc.theWorld.isRaining(), mc.theWorld.isThundering());
        return Collections.singletonList(new Line("SLEEP", SleepTimerLogic.format(ticks)));
    }
}
