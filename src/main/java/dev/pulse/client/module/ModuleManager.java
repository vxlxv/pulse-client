package dev.pulse.client.module;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Central registry. Owns lifecycle transitions, so a module that throws is switched off instead of crashing the game. */
public final class ModuleManager {
    private static final Logger LOG = LogManager.getLogger("Pulse/Modules");

    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final Consumer<Object> subscribe;
    private final Consumer<Object> unsubscribe;
    private Runnable changeListener = () -> { };

    /** The two callbacks attach and detach a module from the game's event bus. */
    public ModuleManager(Consumer<Object> subscribe, Consumer<Object> unsubscribe) {
        this.subscribe = subscribe;
        this.unsubscribe = unsubscribe;
    }

    public void register(Module module) {
        if (modules.putIfAbsent(module.id(), module) != null) throw new IllegalStateException("Duplicate module id " + module.id());
        module.attach(this);
        module.setChangeListener(() -> changeListener.run());
    }

    public void setChangeListener(Runnable listener) { this.changeListener = listener; }

    public Collection<Module> all() { return Collections.unmodifiableCollection(modules.values()); }

    public Module get(String id) { return modules.get(id); }

    public <M extends Module> M get(Class<M> type) {
        for (Module module : modules.values()) {
            if (module.getClass() == type) return type.cast(module);
        }
        throw new IllegalArgumentException("Not registered: " + type.getName());
    }

    /** Matches name, description, category and keywords; every whitespace-separated term must match. */
    public List<Module> search(String query, Category category) {
        String[] terms = query.trim().toLowerCase(Locale.ROOT).split("\\s+");
        List<Module> result = new ArrayList<>();
        for (Module module : modules.values()) {
            if (category != null && module.category() != category) continue;
            String haystack = (module.name() + ' ' + module.description() + ' ' + module.category().title + ' '
                    + String.join(" ", module.keywords())).toLowerCase(Locale.ROOT);
            boolean matches = true;
            for (String term : terms) matches &= haystack.contains(term);
            if (matches) result.add(module);
        }
        return result;
    }

    void changeState(Module module, boolean enable) {
        if (enable) {
            for (String id : module.dependencies()) {
                Module dependency = modules.get(id);
                if (dependency == null) {
                    LOG.error("{} needs missing module {}", module.id(), id);
                    return;
                }
                dependency.setEnabled(true);
            }
        } else {
            for (Module other : modules.values()) {
                if (other.isEnabled() && other != module && dependsOn(other, module.id())) other.setEnabled(false);
            }
            unsubscribe.accept(module);
        }
        try {
            module.applyState(enable);
            if (enable) subscribe.accept(module);
        } catch (RuntimeException | LinkageError e) {
            LOG.error("Module {} failed to {}", module.id(), enable ? "enable" : "disable", e);
            if (enable) {
                unsubscribe.accept(module);
                module.forceDisabled();
            }
        }
        changeListener.run();
    }

    private static boolean dependsOn(Module module, String id) {
        for (String dependency : module.dependencies()) {
            if (dependency.equals(id)) return true;
        }
        return false;
    }
}
