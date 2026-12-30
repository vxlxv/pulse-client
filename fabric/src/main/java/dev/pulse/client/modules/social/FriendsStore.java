package dev.pulse.client.modules.social;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.config.JsonFiles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Executor;

/** The local friends list, keyed by case-insensitive name and saved on every change. Main thread only. */
public final class FriendsStore {
    public static final String DEFAULT_CATEGORY = "Friends";
    private static final Logger LOG = LogManager.getLogger("Pulse/Friends");

    private final Path file;
    private final Executor io;
    private final Map<String, Friend> friends = new TreeMap<>();

    FriendsStore(Path file, Executor io) {
        this.file = file;
        this.io = io;
        JsonObject root = JsonFiles.read(file);
        if (root == null || !root.has("friends") || !root.get("friends").isJsonArray()) return;
        for (JsonElement element : root.getAsJsonArray("friends")) {
            try {
                JsonObject json = element.getAsJsonObject();
                String name = json.get("name").getAsString();
                if (isValidName(name)) store(name, json.get("note").getAsString(), json.get("category").getAsString(), json.get("favorite").getAsBoolean());
            } catch (RuntimeException e) {
                LOG.warn("Skipped a malformed friend entry: {}", e.toString());
            }
        }
    }

    public static boolean isValidName(String name) { return name.matches("[A-Za-z0-9_]{1,16}"); }

    public boolean contains(String name) { return friends.containsKey(key(name)); }
    public Friend get(String name) { return friends.get(key(name)); }
    public Collection<Friend> all() { return friends.values(); }

    /** Adds a friend, or replaces the entry with the same name. Returns false for an invalid name. */
    public boolean put(String name, String note, String category, boolean favorite) {
        if (!isValidName(name)) return false;
        store(name, note, category, favorite);
        save();
        return true;
    }

    public void remove(String name) {
        if (friends.remove(key(name)) != null) save();
    }

    public List<String> categories() {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Friend friend : friends.values()) names.add(friend.category);
        return new ArrayList<>(names);
    }

    /** Favourites first, then by name. A null category matches all. */
    public List<Friend> search(String query, String category) {
        String term = query.trim().toLowerCase(Locale.ROOT);
        List<Friend> found = new ArrayList<>();
        for (Friend friend : friends.values()) {
            if (category != null && !friend.category.equalsIgnoreCase(category)) continue;
            if ((friend.name + ' ' + friend.note).toLowerCase(Locale.ROOT).contains(term)) found.add(friend);
        }
        found.sort(Comparator.comparing((Friend friend) -> !friend.favorite).thenComparing(friend -> key(friend.name)));
        return found;
    }

    private void store(String name, String note, String category, boolean favorite) {
        String group = category.trim().isEmpty() ? DEFAULT_CATEGORY : category.trim();
        friends.put(key(name), new Friend(name, note.trim(), group, favorite));
    }

    private static String key(String name) { return name.toLowerCase(Locale.ROOT); }

    private void save() {
        JsonArray list = new JsonArray();
        for (Friend friend : friends.values()) {
            JsonObject json = new JsonObject();
            json.addProperty("name", friend.name);
            json.addProperty("note", friend.note);
            json.addProperty("category", friend.category);
            json.addProperty("favorite", friend.favorite);
            list.add(json);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("friends", list);
        String content = JsonFiles.render(root);
        io.execute(() -> {
            try {
                JsonFiles.write(file, content);
            } catch (IOException e) {
                LOG.error("Could not save friends", e);
            }
        });
    }
}
