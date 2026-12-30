package dev.pulse.client.service;

import com.mojang.blaze3d.platform.InputConstants;
import dev.pulse.client.PulseClient;
import dev.pulse.client.event.InputEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.input.Mouse;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** Dispatches module keys. Uses Forge's in-game input events, so nothing triggers while typing in a screen. */
public final class Keybinds {
    private final Set<Module> held = new HashSet<>();

    @SubscribeEvent public void onKey(InputEvent.KeyInputEvent event) {
        press(event.key);
    }

    @SubscribeEvent public void onMouse(InputEvent.MouseInputEvent event) {
        press(event.button - 100);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || held.isEmpty()) return;
        for (Iterator<Module> it = held.iterator(); it.hasNext(); ) {
            Module module = it.next();
            if (Minecraft.getInstance().screen != null || !isDown(module.bind().key())) {
                it.remove();
                module.onBindReleased();
            }
        }
    }

    private void press(int key) {
        if (key == KeySetting.NONE) return;
        if (key == PulseClient.settings().openMenu.key()) {
            Minecraft.getInstance().setScreen(new PulseMenuScreen(null));
            return;
        }
        for (Module module : PulseClient.modules().all()) {
            if (module.bind().key() != key) continue;
            boolean before = module.isEnabled();
            module.onBindPressed();
            held.add(module);
            if (before != module.isEnabled() && PulseClient.settings().toggleNotifications.on()) {
                PulseClient.notifications().info(module.icon(), module.name(), module.isEnabled() ? "Enabled" : "Disabled");
            }
        }
    }

    public static boolean isDown(int key) {
        if (key == KeySetting.NONE) return false;
        if (key < 0) return Mouse.isButtonDown(key + 100);
        return Keyboard.isKeyDown(key);
    }

    public static String displayName(int key) { return key == KeySetting.NONE ? "None" : inputKey(key).getDisplayName().getString(); }

    private static InputConstants.Key inputKey(int key) { return key < 0 ? InputConstants.Type.MOUSE.getOrCreate(key + 100) : InputConstants.Type.KEYSYM.getOrCreate(key); }

    /** Key code of a binding of the game, in the same scheme as module keys. */
    public static int code(KeyMapping binding) {
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        return key.getType() == InputConstants.Type.MOUSE ? key.getValue() - 100 : Math.max(KeySetting.NONE, key.getValue());
    }

    /** Names of everything else that uses the same key. */
    public static List<String> conflicts(KeySetting setting) {
        List<String> result = new ArrayList<>();
        if (!setting.isBound()) return result;
        KeySetting menu = PulseClient.settings().openMenu;
        if (menu != setting && menu.key() == setting.key()) result.add(menu.name());
        for (Module module : PulseClient.modules().all()) {
            if (module.bind() != setting && module.bind().key() == setting.key()) result.add(module.name());
        }
        for (KeyMapping binding : Minecraft.getInstance().options.keyMappings) {
            if (code(binding) == setting.key()) result.add(I18n.get(binding.getName()));
        }
        return result;
    }
}
