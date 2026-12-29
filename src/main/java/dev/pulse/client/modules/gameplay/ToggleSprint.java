package dev.pulse.client.modules.gameplay;

import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;

public final class ToggleSprint extends ToggleKeyModule {
    private final BooleanSetting startActive = add(new BooleanSetting("startActive", "Sprint right away", "Active as soon as the module is on, without tapping the key", true));

    public ToggleSprint() {
        super("toggle_sprint", "Toggle Sprint", "Tap the sprint key once to keep sprinting", "chevrons-right", "Sprinting (toggled)", 104);
    }

    @Override KeyBinding key() { return mc.gameSettings.keyBindSprint; }
    @Override protected void onEnable() { setActive(startActive.on()); }
}
