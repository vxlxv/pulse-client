package dev.pulse.client.module;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModuleManagerTest {
    private final List<Object> bus = new ArrayList<>();
    private final ModuleManager manager = new ModuleManager(bus::add, bus::remove);

    private Module module(String id, boolean broken, String... dependencies) {
        Module module = new Module(id, "Name " + id, "Shows things", Category.HUD, "x") {
            @Override public String[] dependencies() { return dependencies; }
            @Override protected void onEnable() { if (broken) throw new IllegalStateException("boom"); }
        };
        manager.register(module);
        return module;
    }

    @Test void busFollowsState() {
        Module a = module("a", false);
        a.toggle();
        assertEquals(1, bus.size());
        a.setEnabled(true);
        assertEquals(1, bus.size());
        a.toggle();
        assertTrue(bus.isEmpty());
    }

    @Test void brokenModuleIsSwitchedOff() {
        Module bad = module("bad", true);
        bad.setEnabled(true);
        assertFalse(bad.isEnabled());
        assertTrue(bus.isEmpty());
    }

    @Test void dependenciesFollow() {
        Module base = module("base", false);
        Module child = module("child", false, "base");
        child.setEnabled(true);
        assertTrue(base.isEnabled());
        base.setEnabled(false);
        assertFalse(child.isEnabled());
    }

    @Test void searchNeedsEveryTerm() {
        module("alpha", false);
        module("beta", false);
        assertEquals(1, manager.search("things ALPHA", null).size());
        assertEquals(2, manager.search("", Category.HUD).size());
        assertEquals(0, manager.search("", Category.WORLD).size());
    }

    @Test void duplicateIdsAreRejected() {
        module("a", false);
        assertThrows(IllegalStateException.class, () -> module("a", false));
    }
}
