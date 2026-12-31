package dev.pulse.client.modules.track;

import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Tasks;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PlayTime extends TextHudModule {
    private final PlayTimeLogic logic = new PlayTimeLogic();
    private long lastNow = -1;
    private int ticks;

    public PlayTime() {
        super("play_time", "Play Time", "Time in worlds and servers today and in total while this module is enabled", Category.HUD, "calendar-days");
    }

    @Override protected void onEnable() {
        lastNow = System.currentTimeMillis();
        ticks = 0;
        logic.read(JsonFiles.read(file()));
    }

    @Override protected void onDisable() {
        record(System.currentTimeMillis());
        save();
    }

    private static Path file() { return PulseClient.config().root().resolve("play-time.json"); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.isGamePaused()) {
            lastNow = System.currentTimeMillis();
            return;
        }
        long now = System.currentTimeMillis();
        if (lastNow >= 0) {
            long elapsed = Math.max(0, now - lastNow);
            if (mc.isSingleplayer()) logic.addWorld(elapsed, now);
            else logic.addServer(elapsed, now);
        }
        lastNow = now;
        if (++ticks >= 1200) {
            ticks = 0;
            save();
        }
    }

    private void record(long now) {
        if (lastNow >= 0) {
            long elapsed = Math.max(0, now - lastNow);
            if (mc.isSingleplayer()) logic.addWorld(elapsed, now);
            else logic.addServer(elapsed, now);
        }
        lastNow = now;
    }

    private void save() { JsonFiles.writeLater(file(), logic.toJson()); }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) {
            List<Line> lines = new ArrayList<>();
            lines.add(new Line("WORLD TODAY", "1:12"));
            lines.add(new Line("SERVER TODAY", "42:10"));
            lines.add(new Line("WORLD TOTAL", "18:24"));
            lines.add(new Line("SERVER TOTAL", "5:03"));
            return lines;
        }
        long now = System.currentTimeMillis();
        List<Line> lines = new ArrayList<>(4);
        lines.add(new Line("WORLD TODAY", TrackFormat.time(logic.worldToday(now))));
        lines.add(new Line("SERVER TODAY", TrackFormat.time(logic.serverToday(now))));
        lines.add(new Line("WORLD TOTAL", TrackFormat.time(logic.worldTotal())));
        lines.add(new Line("SERVER TOTAL", TrackFormat.time(logic.serverTotal())));
        return lines;
    }
}
