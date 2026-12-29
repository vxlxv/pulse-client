package dev.pulse.client.service;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** Dispatches module keys. Uses Forge's in-game input events, so nothing triggers while typing in a screen. */
public final class Keybinds {
    private final Set<Module> held = new HashSet<>();

    @SubscribeEvent public void onKey(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) press(Keyboard.getEventKey());
    }

    @SubscribeEvent public void onMouse(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButton() >= 0 && Mouse.getEventButtonState()) press(Mouse.getEventButton() - 100);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || held.isEmpty()) return;
        for (Iterator<Module> it = held.iterator(); it.hasNext(); ) {
            Module module = it.next();
            if (Minecraft.getMinecraft().currentScreen != null || !isDown(module.bind().key())) {
                it.remove();
                module.onBindReleased();
            }
        }
    }

    private void press(int key) {
        if (key == KeySetting.NONE) return;
        if (key == PulseClient.settings().openMenu.key()) {
            Minecraft.getMinecraft().displayGuiScreen(new PulseMenuScreen(null));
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
        if (key < 0) return Mouse.isCreated() && key + 100 < Mouse.getButtonCount() && Mouse.isButtonDown(key + 100);
        return Keyboard.isCreated() && Keyboard.isKeyDown(key);
    }

    public static String displayName(int key) { return key == KeySetting.NONE ? "None" : GameSettings.getKeyDisplayString(key); }

    /** Names of everything else that uses the same key. */
    public static List<String> conflicts(KeySetting setting) {
        List<String> result = new ArrayList<>();
        if (!setting.isBound()) return result;
        KeySetting menu = PulseClient.settings().openMenu;
        if (menu != setting && menu.key() == setting.key()) result.add(menu.name());
        for (Module module : PulseClient.modules().all()) {
            if (module.bind() != setting && module.bind().key() == setting.key()) result.add(module.name());
        }
        for (KeyBinding binding : Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (binding.getKeyCode() == setting.key()) result.add(I18n.format(binding.getKeyDescription()));
        }
        return result;
    }
}
