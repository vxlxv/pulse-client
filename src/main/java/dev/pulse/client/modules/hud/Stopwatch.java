package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public final class Stopwatch extends TextHudModule {
    private final KeySetting lapKey = add(new KeySetting("lapKey", "Lap key", "Records a lap while running", KeySetting.NONE));
    private final KeySetting resetKey = add(new KeySetting("resetKey", "Reset key", "Stops and clears the stopwatch", KeySetting.NONE));
    private final NumberSetting visibleLaps = add(new NumberSetting("visibleLaps", "Visible laps", "How many recent laps to list", 3, 0, 10, 1));

    private final StopwatchTimer timer = new StopwatchTimer();

    public Stopwatch() {
        super("stopwatch", "Stopwatch", "Stopwatch with laps; while enabled, the keybind starts and stops it", Category.UTILITY, "alarm-clock", 1, 0, 0, 62);
    }

    @Override public void onBindPressed() {
        setEnabled(true);
        timer.toggle(System.currentTimeMillis());
    }

    @Override protected void onDisable() { timer.reset(); }

    @SubscribeEvent public void onKey(InputEvent.KeyInputEvent event) {
        int key = Keyboard.getEventKey();
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent() || key == KeySetting.NONE) return;
        if (key == lapKey.key()) timer.lap(System.currentTimeMillis());
        else if (key == resetKey.key()) timer.reset();
    }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        lines.add(new Line("TIME", HudFormat.precise(timer.elapsed(System.currentTimeMillis())), timer.isRunning() ? Theme.SUCCESS : 0));
        List<Long> laps = timer.laps();
        for (int i = laps.size() - 1; i >= Math.max(0, laps.size() - visibleLaps.asInt()); i--) {
            lines.add(new Line("LAP " + (i + 1), HudFormat.precise(laps.get(i))));
        }
        return lines;
    }
}
