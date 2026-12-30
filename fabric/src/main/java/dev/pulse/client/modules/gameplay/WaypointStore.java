package dev.pulse.client.modules.gameplay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.List;

/** All waypoints, in creation order, and their JSON form. */
final class WaypointStore {
    static final String DEATH = "Last death";
    private final List<Waypoint> waypoints = new ArrayList<>();

    List<Waypoint> in(String place) {
        List<Waypoint> found = new ArrayList<>();
        for (Waypoint waypoint : waypoints) if (waypoint.place.equals(place)) found.add(waypoint);
        return found;
    }

    void add(Waypoint waypoint) { waypoints.add(waypoint); }
    void remove(Waypoint waypoint) { waypoints.remove(waypoint); }

    /** Keeps one death marker per place. */
    void setDeath(Waypoint death) {
        waypoints.removeIf(waypoint -> waypoint.place.equals(death.place) && waypoint.name.equals(DEATH));
        waypoints.add(death);
    }

    /** "Waypoint 1", "Waypoint 2", ... with the first number not taken at this place. */
    String freeName(String place) {
        for (int i = 1; ; i++) {
            String candidate = "Waypoint " + i;
            if (in(place).stream().noneMatch(waypoint -> waypoint.name.equals(candidate))) return candidate;
        }
    }

    JsonObject toJson() {
        JsonArray list = new JsonArray();
        for (Waypoint waypoint : waypoints) {
            JsonObject json = new JsonObject();
            json.addProperty("name", waypoint.name);
            json.addProperty("place", waypoint.place);
            json.addProperty("dimension", waypoint.dimension);
            json.addProperty("x", waypoint.x);
            json.addProperty("y", waypoint.y);
            json.addProperty("z", waypoint.z);
            json.addProperty("color", waypoint.color);
            json.addProperty("visible", waypoint.visible);
            list.add(json);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("waypoints", list);
        return root;
    }

    void read(JsonObject root) {
        waypoints.clear();
        if (root == null || !root.has("waypoints") || !root.get("waypoints").isJsonArray()) return;
        for (JsonElement element : root.getAsJsonArray("waypoints")) {
            try {
                JsonObject json = element.getAsJsonObject();
                Waypoint waypoint = new Waypoint(json.get("name").getAsString(), json.get("place").getAsString(), json.get("dimension").getAsString(),
                        json.get("x").getAsInt(), json.get("y").getAsInt(), json.get("z").getAsInt(), json.get("color").getAsInt());
                waypoint.visible = json.get("visible").getAsBoolean();
                waypoints.add(waypoint);
            } catch (RuntimeException e) {
                LogManager.getLogger("Pulse/Waypoints").warn("Skipped a malformed waypoint: {}", e.toString());
            }
        }
    }
}
