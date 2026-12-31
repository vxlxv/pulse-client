package dev.pulse.client.modules.track;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DeathCounter extends TextHudModule {
    private final DeathCounterLogic logic = new DeathCounterLogic();

    public DeathCounter() {
        super("death_counter", "Death Counter", "Deaths in this session and time survived since the last one", Category.HUD, "skull");
    }

    @Override protected void onEnable() { logic.start(System.currentTimeMillis()); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null) return;
        logic.update(mc.thePlayer.getHealth() > 0, System.currentTimeMillis());
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) {
            List<Line> lines = new ArrayList<>();
            lines.add(new Line("DEATHS", "3"));
            lines.add(new Line("SURVIVED", "12:40"));
            return lines;
        }
        if (mc.thePlayer == null) return Collections.emptyList();
        long now = System.currentTimeMillis();
        List<Line> lines = new ArrayList<>(2);
        lines.add(new Line("DEATHS", String.valueOf(logic.deaths())));
        lines.add(new Line("SURVIVED", TrackFormat.time(logic.survived(now))));
        return lines;
    }
}
