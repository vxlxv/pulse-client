package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

/** A number clamped to [min, max] and snapped to step. */
public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private final String unit;

    public NumberSetting(String id, String name, String description, double defaultValue, double min, double max, double step) {
        this(id, name, description, defaultValue, min, max, step, "");
    }

    public NumberSetting(String id, String name, String description, double defaultValue, double min, double max, double step, String unit) {
        super(id, name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        this.unit = unit;
    }

    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }
    public int asInt() { return (int) Math.round(get()); }
    public float asFloat() { return get().floatValue(); }

    public String display() {
        String text = step >= 1 ? String.valueOf(Math.round(get())) : String.format(Locale.ROOT, step < 0.1 ? "%.2f" : "%.1f", get());
        return text + unit;
    }

    @Override protected Double sanitize(Double candidate) {
        if (candidate == null || candidate.isNaN() || candidate.isInfinite()) return null;
        double snapped = min + Math.round((candidate - min) / step) * step;
        snapped = Math.round(snapped * 1.0e6) / 1.0e6;
        return Math.max(min, Math.min(max, snapped));
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(get()); }
    @Override public void fromJson(JsonElement json) { set(json.getAsDouble()); }
}
