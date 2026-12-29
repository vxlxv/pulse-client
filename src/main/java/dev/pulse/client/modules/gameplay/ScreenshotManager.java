package dev.pulse.client.modules.gameplay;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;

/** Adds the Screenshots page to the menu. */
public final class ScreenshotManager extends Module {
    public ScreenshotManager() {
        super("screenshot_manager", "Screenshot Manager", "Browse, copy and delete your screenshots in the Pulse menu", Category.UTILITY, "images");
    }

    @Override public boolean enabledByDefault() { return true; }
}
