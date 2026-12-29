package dev.pulse.client.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.config.ConfigManager;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.module.Module;
import dev.pulse.client.module.ModuleManager;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/** Named snapshots of every HUD element's state, position and style, independent of configuration profiles. */
public final class HudLayouts {
    private final Path file;
    private final ModuleManager modules;
    private final Executor io;
    private final JsonObject layouts;
    private String current;

    public HudLayouts(Path file, ModuleManager modules, Executor io) {
        this.file = file;
        this.modules = modules;
        this.io = io;
        JsonObject stored = JsonFiles.read(file);
        layouts = new JsonObject();
        if (stored != null) for (Map.Entry<String, JsonElement> entry : stored.entrySet()) {
            if (entry.getValue().isJsonObject() && ConfigManager.isValidName(entry.getKey())) layouts.add(entry.getKey(), entry.getValue());
        }
    }

    public List<String> names() {
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : layouts.entrySet()) names.add(entry.getKey());
        return names;
    }

    /** The layout applied or saved last in this session, or null. */
    public String current() { return current; }

    /** Creates or overwrites a layout. Returns false for an invalid name. */
    public boolean save(String name) {
        if (!ConfigManager.isValidName(name)) return false;
        JsonObject layout = new JsonObject();
        for (Module module : modules.all()) if (module instanceof HudModule) layout.add(module.id(), withoutBind(module.toJson()));
        layouts.add(name, layout);
        current = name;
        write();
        return true;
    }

    public void apply(String name) {
        JsonElement layout = layouts.get(name);
        if (layout == null) return;
        List<String> warnings = new ArrayList<>();
        for (Module module : modules.all()) {
            JsonElement state = layout.getAsJsonObject().get(module.id());
            if (!(module instanceof HudModule) || state == null || !state.isJsonObject()) continue;
            int bind = module.bind().key();
            module.fromJson(state.getAsJsonObject(), warnings);
            module.bind().set(bind);
        }
        for (String warning : warnings) LogManager.getLogger("Pulse/HUD").warn("Layout {}: {}", name, warning);
        current = name;
    }

    /** Applies the layout after the current one and returns its name, or null if there are none. */
    public String next() {
        List<String> names = names();
        if (names.isEmpty()) return null;
        String name = names.get((names.indexOf(current) + 1) % names.size());
        apply(name);
        return name;
    }

    public void delete(String name) {
        layouts.remove(name);
        if (name.equals(current)) current = null;
        write();
    }

    private static JsonObject withoutBind(JsonObject module) {
        module.getAsJsonObject("settings").remove("bind");
        return module;
    }

    private void write() {
        String content = JsonFiles.render(layouts);
        io.execute(() -> {
            try {
                JsonFiles.write(file, content);
            } catch (IOException e) {
                LogManager.getLogger("Pulse/HUD").error("Could not save layouts", e);
            }
        });
    }
}
