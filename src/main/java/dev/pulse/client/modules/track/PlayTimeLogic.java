package dev.pulse.client.modules.track;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Play-time totals and per-day values retained for 30 local days. */
final class PlayTimeLogic {
    private final List<Day> days = new ArrayList<>();
    private long totalWorld;
    private long totalServer;
    private long lastNow = -1;

    void clear() {
        days.clear();
        totalWorld = 0;
        totalServer = 0;
        lastNow = -1;
    }

    void read(JsonObject json) {
        clear();
        if (json != null) {
            if (json.has("totalWorld")) totalWorld = json.get("totalWorld").getAsLong();
            if (json.has("totalServer")) totalServer = json.get("totalServer").getAsLong();
            if (json.has("days") && json.get("days").isJsonObject()) {
                for (java.util.Map.Entry<String, com.google.gson.JsonElement> entry : json.get("days").getAsJsonObject().entrySet()) {
                    JsonObject value = entry.getValue().getAsJsonObject();
                    days.add(new Day(entry.getKey(), value.has("world") ? value.get("world").getAsLong() : 0,
                            value.has("server") ? value.get("server").getAsLong() : 0));
                }
            }
        }
        Collections.sort(days, (a, b) -> a.name.compareTo(b.name));
        trim();
    }

    void addWorld(long millis, long now) { add(millis, now, true); }
    void addServer(long millis, long now) { add(millis, now, false); }

    private void add(long millis, long now, boolean world) {
        if (millis <= 0) return;
        if (world) totalWorld += millis;
        else totalServer += millis;
        String day = MidnightLogic.day(now);
        Day value = day(day);
        if (world) value.world += millis;
        else value.server += millis;
        lastNow = now;
        trim();
    }

    private Day day(String name) {
        for (Day day : days) if (day.name.equals(name)) return day;
        Day day = new Day(name, 0, 0);
        days.add(day);
        return day;
    }

    private void trim() {
        Collections.sort(days, (a, b) -> a.name.compareTo(b.name));
        while (days.size() > 30) days.remove(0);
    }

    long worldToday(long now) { return dayValue(MidnightLogic.day(now)).world; }
    long serverToday(long now) { return dayValue(MidnightLogic.day(now)).server; }
    long worldTotal() { return totalWorld; }
    long serverTotal() { return totalServer; }

    private Day dayValue(String name) {
        for (Day day : days) if (day.name.equals(name)) return day;
        return new Day(name, 0, 0);
    }

    JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("totalWorld", totalWorld);
        json.addProperty("totalServer", totalServer);
        JsonObject daysJson = new JsonObject();
        for (Day day : days) {
            JsonObject value = new JsonObject();
            value.addProperty("world", day.world);
            value.addProperty("server", day.server);
            daysJson.add(day.name, value);
        }
        json.add("days", daysJson);
        return json;
    }

    private static final class Day {
        final String name;
        long world;
        long server;

        Day(String name, long world, long server) {
            this.name = name;
            this.world = world;
            this.server = server;
        }
    }
}
