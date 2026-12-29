package dev.pulse.client.modules.gameplay;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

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

    abstract KeyBinding key();

    /** Return true to let go of the key for now without forgetting the state. */
    boolean isPaused() { return false; }

    void setActive(boolean on) {
        if (active && !on) release();
        active = on;
    }

    private void release() { KeyBinding.setKeyBindState(key().getKeyCode(), mc.currentScreen == null && Keybinds.isDown(key().getKeyCode())); }

    @Override protected void onDisable() { setActive(false); }

    @SubscribeEvent public void onKey(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent() && Keyboard.getEventKey() == key().getKeyCode()) setActive(!active);
    }

    @SubscribeEvent public void onMouse(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButton() >= 0 && Mouse.getEventButtonState() && Mouse.getEventButton() - 100 == key().getKeyCode()) setActive(!active);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !active || mc.thePlayer == null || mc.currentScreen != null) return;
        if (isPaused()) release();
        else KeyBinding.setKeyBindState(key().getKeyCode(), true);
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean show = preview || active && showLabel.on() && !isPaused();
        return show ? Collections.singletonList(new Line("", label)) : Collections.<Line>emptyList();
    }
}
