package dev.pulse.client.config;

import dev.pulse.client.modules.hosting.HostSettings;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.SettingGroup;

import java.util.Arrays;
import java.util.List;

/** Options that apply to the whole client rather than to a profile. */
public final class ClientSettings {

    public final SettingGroup general = new SettingGroup("general", "General", "Behaviour of the client itself");
    public final BooleanSetting notifications = general.add(new BooleanSetting("notifications", "Notifications", "Show Pulse toasts in the corner of the screen", true));
    public final BooleanSetting toggleNotifications = general.add(new BooleanSetting("toggleNotifications", "Announce keybind toggles", "Show a toast when a keybind switches a module", true));
    public final BooleanSetting autoUpdate = general.add(new BooleanSetting("autoUpdate", "Automatic updates", "Download new versions of Pulse Client from GitHub and install them when the game closes", true));

    public final SettingGroup ui = new SettingGroup("interface", "Interface", "How Pulse screens look");
    public final AccentSettings accent = new AccentSettings(ui);
    public final BooleanSetting customMainMenu = ui.add(new BooleanSetting("customMainMenu", "Pulse main menu", "Replace the vanilla title screen", true));
    public final NumberSetting uiScale = ui.add(new NumberSetting("uiScale", "Interface scale", "Size of Pulse screens, independent of GUI scale", 1, 0.8, 1.3, 0.05, "x"));
    public final BooleanSetting animations = ui.add(new BooleanSetting("animations", "Animations", "Smooth transitions in Pulse screens", true));

    public final SettingGroup performance = new SettingGroup("performance", "Performance", "Trade features for speed");
    public final BooleanSetting limitUnfocused = performance.add(new BooleanSetting("limitUnfocused", "Limit background FPS", "Lower the frame rate while the window is not focused", true));
    public final NumberSetting unfocusedFps = performance.add(new NumberSetting("unfocusedFps", "Background FPS", "Frame limit while unfocused", 30, 5, 60, 5, " fps"), limitUnfocused::on);
    public final BooleanSetting hudInScreens = performance.add(new BooleanSetting("hudInScreens", "HUD behind screens", "Keep drawing the HUD while an inventory or menu is open", true));

    public final SettingGroup keys = new SettingGroup("keys", "Keybinds", "Client-wide keys; module keys are listed below");
    public final KeySetting openMenu = keys.add(new KeySetting("openMenu", "Open mod menu", "Opens the Pulse menu in game", Keyboard.KEY_RSHIFT));

    /** Edited on the Servers page. */
    public final HostSettings hosting = new HostSettings();

    public List<SettingGroup> groups() { return Arrays.asList(general, ui, performance, keys, hosting); }
}
