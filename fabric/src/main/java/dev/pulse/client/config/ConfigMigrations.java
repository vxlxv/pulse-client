package dev.pulse.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Upgrades stored profiles one version at a time. Entry i migrates version i+1 to i+2. */
public final class ConfigMigrations {
    private static final List<Consumer<JsonObject>> STEPS = Collections.emptyList();
    public static final int CURRENT = STEPS.size() + 1;

    private ConfigMigrations() { }

    public static void migrate(JsonObject profile) { migrate(profile, STEPS); }

    static void migrate(JsonObject profile, List<Consumer<JsonObject>> steps) {
        JsonElement stored = profile.get("version");
        int version = 1;
        if (stored != null && stored.isJsonPrimitive() && stored.getAsJsonPrimitive().isNumber()) version = Math.max(1, stored.getAsInt());
        for (int i = version - 1; i < steps.size(); i++) steps.get(i).accept(profile);
        profile.addProperty("version", Math.max(version, steps.size() + 1));
    }
}
