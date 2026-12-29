package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public final class Zoom extends Module {
    private static final double SPEED = 16;
    private static Zoom instance;

    private final NumberSetting factor = add(new NumberSetting("factor", "Magnification", "", 4, 1.5, 12, 0.5, "x"));
    private final BooleanSetting animate = add(new BooleanSetting("animate", "Smooth transition", "", true));
    private final BooleanSetting wheel = add(new BooleanSetting("wheel", "Adjust with mouse wheel", "Until you let go of the key", true));
    private final BooleanSetting smoothCamera = add(new BooleanSetting("smoothCamera", "Cinematic camera", "Smooths mouse movement while zoomed in", false));

    private final ZoomState state = new ZoomState();
    private boolean held;
    private boolean cameraChanged;
    private long lastFrame;

    public Zoom() {
        super("zoom", "Zoom", "Hold a key to look closer", Category.VISUAL, "zoom-in", Keyboard.KEY_C);
        instance = this;
    }

    @Override public boolean enabledByDefault() { return true; }

    /** Divisor for the field of view; exactly 1 while not zooming. */
    public static float magnification() { return instance == null || !instance.isEnabled() ? 1 : (float) instance.state.value(); }

    @Override public void onBindPressed() {
        if (!isEnabled() || held) return;
        held = true;
        state.start(factor.get());
        GameSettings options = Minecraft.getMinecraft().gameSettings;
        if (smoothCamera.on() && !options.smoothCamera) {
            options.smoothCamera = true;
            cameraChanged = true;
        }
    }

    @Override public void onBindReleased() {
        held = false;
        state.stop();
        if (cameraChanged) Minecraft.getMinecraft().gameSettings.smoothCamera = false;
        cameraChanged = false;
    }

    @Override protected void onDisable() {
        onBindReleased();
        state.reset();
    }

    @SubscribeEvent public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        long now = System.nanoTime();
        state.update(Math.min(0.1, (now - lastFrame) / 1.0e9), animate.on() ? SPEED : 0);
        lastFrame = now;
    }

    @SubscribeEvent public void onWheel(MouseEvent event) {
        if (!held || !wheel.on() || event.dwheel == 0) return;
        state.scroll(event.dwheel);
        // Otherwise the wheel would also switch the hotbar slot.
        event.setCanceled(true);
    }
}
