package dev.pulse.client.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.PulseFont;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.ui.PulseScreen;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.List;

/** Draws every enabled HUD element once per frame, and toasts above everything else. */
public final class HudRenderer {
    private static long frame;

    /** Increments once per rendered frame; use it to cache per-frame work. */
    public static long frame() { return frame; }

    @SubscribeEvent public void onOverlay(HudRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen() || mc.screen instanceof PulseScreen) return;
        if (mc.screen != null && !PulseClient.settings().hudInScreens.on()) return;
        ScaledResolution resolution = new ScaledResolution();
        float w = (float) resolution.getScaledWidth_double();
        float h = (float) resolution.getScaledHeight_double();
        List<HudModule> broken = null;
        for (Module module : PulseClient.modules().all()) {
            if (!module.isEnabled() || !(module instanceof HudModule)) continue;
            HudModule element = (HudModule) module;
            try {
                if (element.hasContent()) element.render(w, h, resolution.getScaleFactor(), event.partialTicks, false);
            } catch (RuntimeException e) {
                LogManager.getLogger("Pulse/HUD").error("{} failed to render and was disabled", element.id(), e);
                if (broken == null) broken = new ArrayList<>();
                broken.add(element);
            }
        }
        if (broken != null) for (HudModule element : broken) {
            element.setEnabled(false);
            PulseClient.notifications().error(element.name(), "Stopped working and was disabled");
        }
    }

    @SubscribeEvent public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            frame++;
            return;
        }
        PulseFont.releaseRetired();
    }

    /** Called when the rest of the frame has been collected. */
    public static void drawNotifications() {
        ScaledResolution resolution = new ScaledResolution();
        Render2D.setPixelScale(resolution.getScaleFactor());
        PulseClient.notifications().render((float) resolution.getScaledWidth_double());
    }
}
