package dev.pulse.client.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

/** One persisted, user-editable value. Setting a value notifies the owning group, which schedules a save. */
public abstract class Setting<T> {
    private final String id;
    private final String name;
    private final String description;
    private final T defaultValue;
    private T value;
    private Runnable changeListener;
    private BooleanSupplier visibility = () -> true;

    protected Setting(String id, String name, String description, T defaultValue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public T defaultValue() { return defaultValue; }
    public T get() { return value; }

    public void set(T newValue) {
        T clean = sanitize(newValue);
        if (clean == null || clean.equals(value)) return;
        value = clean;
        if (changeListener != null) changeListener.run();
    }

    public void reset() { set(defaultValue); }

    /** Clamps or rejects (null) a value before it is stored. */
    protected T sanitize(T candidate) { return candidate; }

    public abstract JsonElement toJson();

    /** Reads a stored value; throws a RuntimeException on malformed input, which leaves the value untouched. */
    public abstract void fromJson(JsonElement json);

    void bindListener(Runnable listener) { this.changeListener = listener; }

    public boolean isVisible() { return visibility.getAsBoolean(); }

    void setVisibility(BooleanSupplier condition) { this.visibility = condition; }
}
