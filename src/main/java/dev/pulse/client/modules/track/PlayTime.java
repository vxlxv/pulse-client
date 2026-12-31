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
    /** A longer gap between two ticks means that the computer slept. */
    private static final long LONGEST_GAP = 5_000;
    private static final int SAVE_TICKS = 1200;

    private final PlayTimeLogic logic = new PlayTimeLogic();
    private boolean loaded;
    private boolean changed;
    private long lastNow = -1;
    private int ticks;

    public PlayTime() {
        super("play_time", "Play Time", "Time in worlds and servers today and in total while this module is enabled", Category.HUD, "calendar-days");
    }

    @Override protected void onEnable() {
        lastNow = -1;
        if (!loaded) logic.read(JsonFiles.read(file()));
        loaded = true;
    }

    @Override protected void onDisable() { save(); }

    private static Path file() { return PulseClient.config().root().resolve("play-time.json"); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long now = System.currentTimeMillis();
        if (mc.thePlayer == null || mc.theWorld == null || mc.isGamePaused()) {
            lastNow = -1;
            save();
            return;
        }
        long elapsed = lastNow < 0 ? 0 : now - lastNow;
        lastNow = now;
        if (elapsed <= 0 || elapsed > LONGEST_GAP) return;
        if (mc.isSingleplayer()) logic.addWorld(elapsed, now);
        else logic.addServer(elapsed, now);
        changed = true;
        if (++ticks >= SAVE_TICKS) save();
    }

    /** Also called when the game closes. */
    public void save() {
        ticks = 0;
        if (!changed) return;
        changed = false;
        JsonFiles.writeLater(file(), logic.toJson());
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) {
            List<Line> lines = new ArrayList<>();
            lines.add(new Line("WORLD TODAY", "1:12:05"));
            lines.add(new Line("SERVER TODAY", "42:10"));
            lines.add(new Line("WORLD TOTAL", "18:24:51"));
            lines.add(new Line("SERVER TOTAL", "5:03:27"));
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
