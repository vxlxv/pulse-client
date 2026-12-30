package dev.pulse.client.modules.gameplay;

import dev.pulse.client.event.InputEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.KeyMapping;

import java.util.Collections;
import java.util.List;

/** Keeps a vanilla movement key pressed after it was tapped. The game sees nothing but a held key. */
abstract class ToggleKeyModule extends TextHudModule {
    private final String label;
    private final BooleanSetting showLabel = add(new BooleanSetting("showLabel", "Show label", "Small status text while active", true));
    private boolean active;

    ToggleKeyModule(String id, String name, String description, String icon, String label, double offsetY) {
        super(id, name, description, Category.MOVEMENT, icon, 0, 0, 120, offsetY);
        this.label = label;
    }

    abstract KeyMapping key();

    /** The game can do this by itself; then its own option is in charge. */
    abstract boolean isBuiltIn();

    /** Return true to let go of the key for now without forgetting the state. */
    boolean isPaused() { return false; }

    void setActive(boolean on) {
        if (active && !on) release();
        active = on;
    }

    private void release() { key().setDown(mc.screen == null && Keybinds.isDown(Keybinds.code(key()))); }

    @Override protected void onDisable() { setActive(false); }

    @SubscribeEvent public void onKey(InputEvent.KeyInputEvent event) {
        if (!isBuiltIn() && event.key == Keybinds.code(key())) setActive(!active);
    }

    @SubscribeEvent public void onMouse(InputEvent.MouseInputEvent event) {
        if (!isBuiltIn() && event.button - 100 == Keybinds.code(key())) setActive(!active);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !active || mc.player == null || mc.screen != null) return;
        if (isPaused()) release();
        else key().setDown(true);
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean show = preview || active && showLabel.on() && !isPaused();
        return show ? Collections.singletonList(new Line("", label)) : Collections.<Line>emptyList();
    }
}
