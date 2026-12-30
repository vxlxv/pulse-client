package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public final class Snaplook extends Module {
    private final ModeSetting view = add(new ModeSetting("view", "View", "", "Behind you", "From the front"));

    private boolean active;
    private int previousView;

    public Snaplook() {
        super("snaplook", "Snaplook", "Hold the key to switch to third person, let go to switch back", Category.VISUAL, "camera", Keyboard.KEY_V);
    }

    @Override public void onBindPressed() {
        if (!isEnabled() || active) return;
        active = true;
        previousView = Minecraft.getMinecraft().gameSettings.thirdPersonView;
        Minecraft.getMinecraft().gameSettings.thirdPersonView = view.is("Behind you") ? 1 : 2;
    }

    @Override public void onBindReleased() {
        if (!active) return;
        active = false;
        Minecraft.getMinecraft().gameSettings.thirdPersonView = previousView;
    }

    @Override protected void onDisable() { onBindReleased(); }
}
