package dev.pulse.client.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.pulse.client.module.Module;
import dev.pulse.client.module.ModuleManager;
import dev.pulse.client.setting.SettingGroup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

/**
 * Persists everything the user can change.
 *
 * <pre>
 * pulse/client.json          active profile, server bindings, favourites, client-wide settings
 * pulse/profiles/NAME.json   one module configuration each
 * </pre>
 *
 * Changes are debounced: {@link #tick()} writes at most once per {@link #SAVE_DELAY_MS} after the last change.
 * All methods must be called from one thread; only the file write itself runs on the executor.
 */
public final class ConfigManager {
    public static final String DEFAULT_PROFILE = "Default";
    static final long SAVE_DELAY_MS = 1500;
    private static final int MAX_RECENT = 8;
    private static final Logger LOG = LogManager.getLogger("Pulse/Config");

    private final Path root;
    private final ModuleManager modules;
    private final Collection<? extends SettingGroup> clientSettings;
    private final Executor io;

    private final Map<String, String> serverProfiles = new LinkedHashMap<>();
    private final Set<String> favorites = new LinkedHashSet<>();
    private final List<String> recent = new ArrayList<>();
    private String baseProfile = DEFAULT_PROFILE;
    private String activeProfile = DEFAULT_PROFILE;
    private long dirtySince = -1;
    private boolean loading;

    public ConfigManager(Path root, ModuleManager modules, Collection<? extends SettingGroup> clientSettings, Executor io) {
        this.root = root;
        this.modules = modules;
        this.clientSettings = clientSettings;
        this.io = io;
        modules.setChangeListener(this::markDirty);
        for (SettingGroup group : clientSettings) group.setChangeListener(this::markDirty);
    }

    public Path root() { return root; }

    public void load() {
        loading = true;
        try {
            JsonObject json = JsonFiles.read(root.resolve("client.json"));
            if (json == null) json = new JsonObject();
            List<String> warnings = new ArrayList<>();
            JsonObject groups = object(json, "client");
            for (SettingGroup group : clientSettings) group.fromJson(object(groups, group.id()), warnings);
            serverProfiles.clear();
            for (Map.Entry<String, JsonElement> entry : object(json, "serverProfiles").entrySet()) {
                if (isString(entry.getValue())) serverProfiles.put(entry.getKey(), entry.getValue().getAsString());
            }
            favorites.clear();
            favorites.addAll(strings(json, "favorites"));
            recent.clear();
            recent.addAll(strings(json, "recent"));
            JsonElement stored = json.get("profile");
            baseProfile = stored != null && isString(stored) && isValidName(stored.getAsString()) ? stored.getAsString() : DEFAULT_PROFILE;
            report(warnings);
            applyProfile(baseProfile);
        } finally {
            loading = false;
        }
    }

    // --- profiles ---

    public String activeProfile() { return activeProfile; }

    public List<String> profiles() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.add(DEFAULT_PROFILE);
        names.add(activeProfile);
        Path dir = root.resolve("profiles");
        if (Files.isDirectory(dir)) {
            try (Stream<Path> files = Files.list(dir)) {
                files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".json"))
                        .forEach(n -> names.add(n.substring(0, n.length() - 5)));
            } catch (IOException e) {
                LOG.warn("Could not list profiles: {}", e.toString());
            }
        }
        return new ArrayList<>(names);
    }

    public static boolean isValidName(String name) {
        return name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,31}") && !name.endsWith(" ")
                && !name.toUpperCase(Locale.ROOT).matches("CON|PRN|AUX|NUL|COM[0-9]|LPT[0-9]");
    }

    /** Switches the user's chosen profile. */
    public void switchProfile(String name) {
        requireValid(name);
        saveNow();
        baseProfile = name;
        applyProfile(name);
        markDirty();
    }

    /** Copies the current configuration into a new profile and switches to it. Returns false if the name is taken or invalid. */
    public boolean createProfile(String name) {
        if (!isValidName(name) || containsIgnoreCase(profiles(), name)) return false;
        saveNow();
        activeProfile = name;
        baseProfile = name;
        saveNow();
        return true;
    }

    public boolean deleteProfile(String name) {
        if (!isValidName(name) || name.equals(DEFAULT_PROFILE)) return false;
        if (name.equals(activeProfile)) switchProfile(DEFAULT_PROFILE);
        if (name.equals(baseProfile)) baseProfile = DEFAULT_PROFILE;
        serverProfiles.values().removeIf(name::equals);
        Path file = profileFile(name);
        io.execute(() -> {
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                LOG.warn("Could not delete profile {}: {}", file, e.toString());
            }
        });
        markDirty();
        return true;
    }

    public void resetActiveProfile() {
        for (Module module : modules.all()) module.resetToDefaults();
        markDirty();
    }

    // --- per-server profiles ---

    public String profileForServer(String address) { return serverProfiles.get(normalize(address)); }

    /** Binds a profile to a server; null removes the binding. */
    public void bindServer(String address, String profile) {
        if (profile == null) serverProfiles.remove(normalize(address));
        else serverProfiles.put(normalize(address), profile);
        markDirty();
    }

    public void onServerJoined(String address) {
        String bound = profileForServer(address);
        if (bound != null && isValidName(bound) && !bound.equals(activeProfile)) {
            saveNow();
            applyProfile(bound);
        }
    }

    public void onServerLeft() {
        if (activeProfile.equals(baseProfile)) return;
        saveNow();
        applyProfile(baseProfile);
    }

    static String normalize(String address) {
        String clean = address.trim().toLowerCase(Locale.ROOT);
        return clean.endsWith(":25565") ? clean.substring(0, clean.length() - 6) : clean;
    }

    // --- mod menu state ---

    public boolean isFavorite(Module module) { return favorites.contains(module.id()); }

    public void toggleFavorite(Module module) {
        if (!favorites.remove(module.id())) favorites.add(module.id());
        markDirty();
    }

    public List<String> recentModules() { return Collections.unmodifiableList(recent); }

    public void touchRecent(Module module) {
        recent.remove(module.id());
        recent.add(0, module.id());
        while (recent.size() > MAX_RECENT) recent.remove(recent.size() - 1);
        markDirty();
    }

    // --- saving ---

    public void markDirty() {
        if (!loading) dirtySince = System.currentTimeMillis();
    }

    public void tick() {
        if (dirtySince >= 0 && System.currentTimeMillis() - dirtySince >= SAVE_DELAY_MS) saveNow();
    }

    /** Snapshots on the calling thread and writes on the IO executor. */
    public void saveNow() {
        dirtySince = -1;
        String client = JsonFiles.render(clientJson());
        String profile = JsonFiles.render(profileJson());
        Path clientFile = root.resolve("client.json");
        Path profileFile = profileFile(activeProfile);
        io.execute(() -> {
            try {
                JsonFiles.write(profileFile, profile);
                JsonFiles.write(clientFile, client);
            } catch (IOException e) {
                LOG.error("Could not save configuration", e);
            }
        });
    }

    private void applyProfile(String name) {
        boolean outer = loading;
        loading = true;
        try {
            JsonObject json = JsonFiles.read(profileFile(name));
            if (json == null) json = new JsonObject();
            ConfigMigrations.migrate(json);
            JsonObject stored = object(json, "modules");
            List<String> warnings = new ArrayList<>();
            for (Module module : modules.all()) module.fromJson(object(stored, module.id()), warnings);
            report(warnings);
            activeProfile = name;
        } finally {
            loading = outer;
        }
    }

    private JsonObject profileJson() {
        JsonObject stored = new JsonObject();
        for (Module module : modules.all()) stored.add(module.id(), module.toJson());
        JsonObject json = new JsonObject();
        json.addProperty("version", ConfigMigrations.CURRENT);
        json.add("modules", stored);
        return json;
    }

    private JsonObject clientJson() {
        JsonObject json = new JsonObject();
        json.addProperty("version", 1);
        json.addProperty("profile", baseProfile);
        JsonObject servers = new JsonObject();
        for (Map.Entry<String, String> entry : serverProfiles.entrySet()) servers.addProperty(entry.getKey(), entry.getValue());
        json.add("serverProfiles", servers);
        json.add("favorites", array(favorites));
        json.add("recent", array(recent));
        JsonObject groups = new JsonObject();
        for (SettingGroup group : clientSettings) groups.add(group.id(), group.toJson());
        json.add("client", groups);
        return json;
    }

    private Path profileFile(String name) { return root.resolve("profiles").resolve(name + ".json"); }

    private static void requireValid(String name) {
        if (!isValidName(name)) throw new IllegalArgumentException("Invalid profile name: " + name);
    }

    private static boolean containsIgnoreCase(List<String> names, String name) {
        for (String existing : names) {
            if (existing.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private static void report(List<String> warnings) {
        for (String warning : warnings) LOG.warn("Ignored invalid value, using default: {}", warning);
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static boolean isString(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
    }

    private static List<String> strings(JsonObject parent, String key) {
        List<String> result = new ArrayList<>();
        JsonElement value = parent.get(key);
        if (value != null && value.isJsonArray()) {
            for (JsonElement element : value.getAsJsonArray()) {
                if (isString(element)) result.add(element.getAsString());
            }
        }
        return result;
    }

    private static JsonArray array(Collection<String> values) {
        JsonArray array = new JsonArray();
        for (String value : values) array.add(new JsonPrimitive(value));
        return array;
    }
}
