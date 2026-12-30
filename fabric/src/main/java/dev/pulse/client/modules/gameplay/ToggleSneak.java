package dev.pulse.client.modules.gameplay;

import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.KeyMapping;

public final class ToggleSneak extends ToggleKeyModule {
    private final BooleanSetting pauseFlying = add(new BooleanSetting("pauseFlying", "Pause while flying", "Otherwise you would sink", true));

    public ToggleSneak() {
        super("toggle_sneak", "Toggle Sneak", "Tap the sneak key once to keep sneaking", "chevrons-down", "Sneaking (toggled)", 124);
    }

    @Override KeyMapping key() { return mc.options.keyShift; }

    @Override boolean isBuiltIn() { return mc.options.toggleCrouch().get(); }
    @Override boolean isPaused() { return pauseFlying.on() && mc.player != null && mc.player.getAbilities().flying; }
}
