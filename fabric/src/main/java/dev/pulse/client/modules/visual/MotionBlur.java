package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

/** Mixes each picture of the world with the previous one. The HUD and menus stay sharp. */
public final class MotionBlur extends Module {
    private static MotionBlur instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "The same at every frame rate", 40, 5, 90, 5, "%"));
    /** The previous picture, or null. */
    private RenderTarget previous;
    private long lastFrame;

    public MotionBlur() {
        super("motion_blur", "Motion Blur", "Lets movements leave a soft trail", Category.VISUAL, "wind");
        instance = this;
    }

    @Override protected void onDisable() {
        if (previous != null) previous.destroyBuffers();
        previous = null;
    }

    /** Share of the old picture that is left after the given time. The setting refers to 60 frames per second. */
    static float remaining(double strength, double seconds) { return (float) Math.pow(strength, seconds * 60); }

    /** Called when the world is finished and nothing of the interface has been drawn. */
    public static void afterWorld() { if (instance != null && instance.isEnabled()) instance.blend(); }

    private void blend() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        long now = System.nanoTime();
        double seconds = (now - lastFrame) / 1.0e9;
        lastFrame = now;
        boolean usable = previous != null && previous.width == main.width && previous.height == main.height;
        if (!usable) {
            if (previous != null) previous.destroyBuffers();
            previous = MotionBlurPass.target(main.width, main.height);
        } else if (seconds < 0.25) {
            MotionBlurPass.blend(previous, main, remaining(strength.get() / 100, seconds));
        }
        MotionBlurPass.copy(main, previous);
    }
}
