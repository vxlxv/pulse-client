package dev.pulse.client.render;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

/** Size of the screen in GUI units. */
public final class ScaledResolution {
    private final Window window = Minecraft.getInstance().getWindow();

    public int getScaledWidth() { return window.getGuiScaledWidth(); }
    public int getScaledHeight() { return window.getGuiScaledHeight(); }
    public double getScaledWidth_double() { return window.getWidth() / (double) window.getGuiScale(); }
    public double getScaledHeight_double() { return window.getHeight() / (double) window.getGuiScale(); }
    public int getScaleFactor() { return window.getGuiScale(); }
}
