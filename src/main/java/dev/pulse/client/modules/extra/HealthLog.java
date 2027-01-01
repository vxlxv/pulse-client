package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public final class HealthLog extends TextHudModule {
    private final NumberSetting entries = add(new NumberSetting("entries", "Entries", "Newest health changes shown", 5, 3, 8, 1));
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Disappear after", "Time before a change disappears", 15, 5, 60, 1, " s"));
    private static final int SETTLING = 20;

    private final HealthLogLogic health = new HealthLogLogic();
    private World lastWorld;
    private float lastTotal = -1;
    private boolean wasAlive = true;

    public HealthLog() {
        super("health_log", "Health Log", "Recent changes to your health and absorption", Category.HUD, "heart-pulse");
    }

    @Override protected void onEnable() {
        health.reset();
        lastWorld = mc.theWorld;
        lastTotal = mc.thePlayer == null ? -1 : total();
        wasAlive = mc.thePlayer == null || mc.thePlayer.getHealth() > 0;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.theWorld == null || mc.thePlayer == null) {
            health.reset();
            lastWorld = null;
            lastTotal = -1;
            wasAlive = false;
            return;
        }
        // The real health arrives shortly after joining or respawning; that is no change.
        if (lastWorld != mc.theWorld || mc.thePlayer.ticksExisted < SETTLING) {
            lastWorld = mc.theWorld;
            lastTotal = total();
            health.reset();
            wasAlive = mc.thePlayer.getHealth() > 0;
            return;
        }
        float total = total();
        boolean alive = mc.thePlayer.getHealth() > 0;
        if (!alive) {
            lastTotal = total();
            wasAlive = false;
            return;
        }
        if (!wasAlive) {
            lastTotal = total;
            wasAlive = true;
            health.reset();
            return;
        }
        health.update(lastTotal, total, System.currentTimeMillis(), entries.asInt(), (long) (seconds.asFloat() * 1000));
        lastTotal = total;
    }

    private float total() { return (mc.thePlayer.getHealth() + mc.thePlayer.getAbsorptionAmount()) / 2.0f; }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) {
            List<Line> sample = new ArrayList<>(2);
            sample.add(new Line("", "-2.5", Theme.DANGER));
            sample.add(new Line("", "+1", Theme.SUCCESS));
            return sample;
        }
        List<Line> lines = new ArrayList<>(entries.asInt());
        long now = System.currentTimeMillis();
        health.prune(now, entries.asInt(), (long) (seconds.asFloat() * 1000));
        for (HealthLogLogic.Entry entry : health.entries()) {
            int color = entry.change < 0 ? Theme.DANGER : Theme.SUCCESS;
            lines.add(new Line("", HealthLogLogic.format(entry.change), color));
        }
        return lines;
    }
}
