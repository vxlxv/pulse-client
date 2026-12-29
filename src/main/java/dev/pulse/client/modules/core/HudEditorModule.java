package dev.pulse.client.modules.core;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.ui.screen.HudEditorScreen;
import net.minecraft.client.Minecraft;

final class HudEditorModule extends Module {
    HudEditorModule() {
        super("hud_editor", "HUD Editor", "Opens the HUD editor with its keybind to move, resize and restyle elements", Category.HUD, "move");
    }

    @Override public boolean enabledByDefault() { return true; }

    @Override public void onBindPressed() {
        if (isEnabled()) Minecraft.getMinecraft().displayGuiScreen(new HudEditorScreen(null));
    }
}
