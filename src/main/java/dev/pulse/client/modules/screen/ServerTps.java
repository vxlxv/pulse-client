package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ServerTps extends TextHudModule {
    private static final TickRate RATE = new TickRate();

    public ServerTps() {
        super("server_tps", "Server TPS", "How smoothly the server runs, estimated from its time updates. 20 is full speed", Category.PERFORMANCE, "activity");
    }

    @Override protected void onEnable() { RATE.clear(); }

    /** Called on network threads. */
    public static void timeUpdate(long worldTime) { RATE.update(worldTime, System.nanoTime()); }

    @Override protected List<Line> lines(boolean preview) {
        double tps = mc.theWorld == null ? 0 : RATE.get(System.nanoTime());
        if (tps == 0) return preview ? Collections.singletonList(new Line("TPS", "20.0", Theme.SUCCESS)) : Collections.emptyList();
        return Collections.singletonList(new Line("TPS", String.format(Locale.ROOT, "%.1f", tps), tps > 18 ? Theme.SUCCESS : tps > 13 ? Theme.WARNING : Theme.DANGER));
    }
}
