package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

/** Changes only the look of the sky and the light. The time of the world stays what the server says. */
public final class TimeChanger extends Module {
    private static final int TICKS_PER_HOUR = 1000;
    private static TimeChanger instance;

    private final NumberSetting hour = add(new NumberSetting("hour", "Time of day", "", 12, 0, 23.75, 0.25, " h"));

    public TimeChanger() {
        super("time_changer", "Time Changer", "Shows the world at a time of day you choose", Category.VISUAL, "sun-moon");
        instance = this;
    }

    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static long time() { return ticks(instance.hour.get()); }

    /** Minecraft's day begins at six in the morning. */
    static long ticks(double hour) { return Math.floorMod(Math.round((hour - 6) * TICKS_PER_HOUR), 24 * TICKS_PER_HOUR); }
}
