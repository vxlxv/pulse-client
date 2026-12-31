package dev.pulse.client.config;

import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.SettingGroup;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The two colours that buttons, switches and highlights fade between. */
public final class AccentSettings {
    public static final String CUSTOM = "Custom";
    private static final Map<String, int[]> PAIRS = new LinkedHashMap<>();

    static {
        PAIRS.put("Pulse", new int[] {Theme.PURPLE, Theme.CYAN});
        PAIRS.put("Ocean", new int[] {0xFF3B82F6, 0xFF2DD4BF});
        PAIRS.put("Emerald", new int[] {0xFF10B981, 0xFFA3E635});
        PAIRS.put("Sunset", new int[] {0xFFF43F5E, 0xFFFB923C});
        PAIRS.put("Gold", new int[] {0xFFF59E0B, 0xFFFDE047});
        PAIRS.put("Crimson", new int[] {0xFFDC2626, 0xFFF87171});
        PAIRS.put("Rose", new int[] {0xFFEC4899, 0xFFC084FC});
        PAIRS.put("Silver", new int[] {0xFF8E9AAF, 0xFFD5DBE7});
    }

    public final ModeSetting palette = new ModeSetting("accent", "Accent colour", "Colours of Pulse, and of all modules whose own colours you have not changed", names());
    public final ColorSetting first = new ColorSetting("accentFirst", "First colour", "", Theme.PURPLE);
    public final ColorSetting second = new ColorSetting("accentSecond", "Second colour", "", Theme.CYAN);

    AccentSettings(SettingGroup group) {
        group.add(palette);
        group.add(first, () -> palette.is(CUSTOM));
        group.add(second, () -> palette.is(CUSTOM));
        Theme.accent(() -> colors(palette.get())[0], () -> colors(palette.get())[1]);
    }

    /** Both colours of an option. */
    public int[] colors(String option) {
        int[] pair = PAIRS.get(option);
        return pair == null ? new int[] {first.get(), second.get()} : pair;
    }

    private static String[] names() {
        List<String> names = new ArrayList<>(PAIRS.keySet());
        names.add(CUSTOM);
        return names.toArray(new String[0]);
    }
}
