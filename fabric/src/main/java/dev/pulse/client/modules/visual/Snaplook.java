package dev.pulse.client.modules.visual;

import dev.pulse.client.input.Keyboard;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

public final class Snaplook extends Module {
    private final ModeSetting view = add(new ModeSetting("view", "View", "", "Behind you", "From the front"));

    private boolean active;
    private CameraType previousView;

    public Snaplook() {
        super("snaplook", "Snaplook", "Hold the key to switch to third person, let go to switch back", Category.VISUAL, "camera", Keyboard.KEY_V);
    }

    @Override public void onBindPressed() {
        if (!isEnabled() || active) return;
        active = true;
        previousView = Minecraft.getInstance().options.getCameraType();
        Minecraft.getInstance().options.setCameraType(view.is("Behind you") ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
    }

    @Override public void onBindReleased() {
        if (!active) return;
        active = false;
        Minecraft.getInstance().options.setCameraType(previousView);
    }

    @Override protected void onDisable() { onBindReleased(); }
}
