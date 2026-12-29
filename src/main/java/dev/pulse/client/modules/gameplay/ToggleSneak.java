package dev.pulse.client.modules.gameplay;

import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;

public final class ToggleSneak extends ToggleKeyModule {
    private final BooleanSetting pauseFlying = add(new BooleanSetting("pauseFlying", "Pause while flying", "Otherwise you would sink", true));

    public ToggleSneak() {
        super("toggle_sneak", "Toggle Sneak", "Tap the sneak key once to keep sneaking", "chevrons-down", "Sneaking (toggled)", 124);
    }

    @Override KeyBinding key() { return mc.gameSettings.keyBindSneak; }
    @Override boolean isPaused() { return pauseFlying.on() && mc.thePlayer != null && mc.thePlayer.capabilities.isFlying; }
}
