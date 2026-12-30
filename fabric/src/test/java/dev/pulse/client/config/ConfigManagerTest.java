package dev.pulse.client.config;

import com.google.gson.JsonObject;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.module.ModuleManager;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.SettingGroup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class ConfigManagerTest {
    @TempDir Path dir;

    static final class Probe extends Module {
        final BooleanSetting flag = add(new BooleanSetting("flag", "Flag", "", true));
        final NumberSetting size = add(new NumberSetting("size", "Size", "", 1, 0.5, 3, 0.1));
        final ModeSetting mode = add(new ModeSetting("mode", "Mode", "", "A", "B"));
        final ColorSetting color = add(new ColorSetting("color", "Color", "", 0xFF112233));
        Probe() { super("probe", "Probe", "", Category.HUD, "x"); }
    }

    private final Probe probe = new Probe();
    private final SettingGroup client = new SettingGroup("general", "General", "");

    private ConfigManager open() {
        ModuleManager modules = new ModuleManager(m -> { }, m -> { });
        Probe target = probe;
        modules.register(target);
        ConfigManager config = new ConfigManager(dir, modules, Collections.singletonList(client), Runnable::run);
        config.load();
        return config;
    }

    @Test void survivesRestart() {
        ConfigManager config = open();
        probe.setEnabled(true);
        probe.size.set(2.04);
        probe.mode.set("B");
        probe.color.set(0x80ABCDEF);
        probe.bind().set(35);
        config.toggleFavorite(probe);
        config.saveNow();

        Probe fresh = new Probe();
        ModuleManager modules = new ModuleManager(m -> { }, m -> { });
        modules.register(fresh);
        ConfigManager reopened = new ConfigManager(dir, modules, Collections.emptyList(), Runnable::run);
        reopened.load();
        assertTrue(fresh.isEnabled());
        assertEquals(2.0, fresh.size.get());
        assertEquals("B", fresh.mode.get());
        assertEquals(0x80ABCDEF, fresh.color.argb());
        assertEquals(35, fresh.bind().key());
        assertTrue(reopened.isFavorite(fresh));
    }

    @Test void corruptFileIsKeptAndDefaultsAreUsed() throws Exception {
        Files.createDirectories(dir.resolve("profiles"));
        Files.write(dir.resolve("profiles/Default.json"), "{ nope".getBytes());
        Files.write(dir.resolve("client.json"), "[]".getBytes());
        open();
        assertFalse(probe.isEnabled());
        assertTrue(probe.flag.on());
        assertTrue(Files.exists(dir.resolve("profiles/Default.json.broken")));
        assertTrue(Files.exists(dir.resolve("client.json.broken")));
    }

    @Test void invalidValuesFallBackIndividually() throws Exception {
        Files.createDirectories(dir.resolve("profiles"));
        Files.write(dir.resolve("profiles/Default.json"), ("{\"version\":1,\"modules\":{\"probe\":{\"enabled\":\"yes\",\"settings\":"
                + "{\"flag\":3,\"size\":99,\"mode\":\"Z\",\"color\":\"red\",\"bind\":{}}}}}").getBytes());
        open();
        assertFalse(probe.isEnabled());
        assertTrue(probe.flag.on());
        assertEquals(3.0, probe.size.get());
        assertEquals("A", probe.mode.get());
        assertEquals(0xFF112233, probe.color.argb());
        assertEquals(0, probe.bind().key());
    }

    @Test void profilesAreIndependent() {
        ConfigManager config = open();
        probe.size.set(1.5);
        assertTrue(config.createProfile("PvP"));
        assertFalse(config.createProfile("pvp"));
        assertFalse(config.createProfile("../evil"));
        assertFalse(config.createProfile("NUL"));
        probe.size.set(2.5);
        config.switchProfile("Default");
        assertEquals(1.5, probe.size.get());
        config.switchProfile("PvP");
        assertEquals(2.5, probe.size.get());
        assertEquals(Arrays.asList("Default", "PvP"), config.profiles());
        assertTrue(config.deleteProfile("PvP"));
        assertEquals("Default", config.activeProfile());
        assertFalse(config.deleteProfile("Default"));
    }

    @Test void serverProfileAppliesOnlyWhileConnected() {
        ConfigManager config = open();
        config.createProfile("PvP");
        probe.size.set(3.0);
        config.switchProfile("Default");
        probe.size.set(1.0);
        config.bindServer("Play.Example.net:25565", "PvP");
        config.onServerJoined("play.example.net");
        assertEquals("PvP", config.activeProfile());
        assertEquals(3.0, probe.size.get());
        config.onServerLeft();
        assertEquals("Default", config.activeProfile());
        assertEquals(1.0, probe.size.get());
    }

    @Test void migrationsRunInOrder() {
        JsonObject json = new JsonObject();
        ConfigMigrations.migrate(json, Arrays.asList(
                j -> j.addProperty("trail", "a"),
                j -> j.addProperty("trail", j.get("trail").getAsString() + "b")));
        assertEquals("ab", json.get("trail").getAsString());
        assertEquals(3, json.get("version").getAsInt());
    }
}
