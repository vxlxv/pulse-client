package dev.pulse.client.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.ui.PulseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.List;

/** Draws every enabled HUD element once per frame, and toasts above everything else. */
public final class HudRenderer {
    private static long frame;

    /** Increments once per rendered frame; use it to cache per-frame work. */
    public static long frame() { return frame; }

    @SubscribeEvent public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo || mc.currentScreen instanceof PulseScreen) return;
        if (mc.currentScreen != null && !PulseClient.settings().hudInScreens.on()) return;
        ScaledResolution resolution = event.resolution;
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
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.entityRenderer == null) return;
        ScaledResolution resolution = new ScaledResolution(mc);
        mc.entityRenderer.setupOverlayRendering();
        GlStateManager.disableDepth();
        Render2D.setPixelScale(resolution.getScaleFactor());
        PulseClient.notifications().render((float) resolution.getScaledWidth_double());
        GlStateManager.enableDepth();
    }
}
