package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;

public final class SpeedLines extends Module {
    private static final int LINES = 40;

    private final NumberSetting from = add(new NumberSetting("from", "From a speed of", "Sprinting is about 5.6", 7, 3, 20, 0.5, " blocks/s"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0x90FFFFFF));

    private float strength;
    private int ticks;

    public SpeedLines() {
        super("speed_lines", "Speed Lines", "Lines at the edge of the picture while you move fast", Category.VISUAL, "chevrons-right");
    }

    /** 0 at the chosen speed, 1 at twice that speed. */
    static float strength(double speed, double from) { return (float) Math.max(0, Math.min(1, speed / from - 1)); }

    @Override protected void onDisable() { strength = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        double speed = 0;
        if (mc.thePlayer != null) {
            double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
            double dy = mc.thePlayer.posY - mc.thePlayer.prevPosY;
            double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
            speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20;
        }
        strength += (strength(speed, from.get()) - strength) * 0.3f;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        if (strength < 0.02f) return;
        Random random = new Random(ticks / 2);
        for (int i = 0; i < LINES; i++) {
            double angle = Math.PI * 2 * (i + random.nextDouble()) / LINES;
            double inner = 0.75 + random.nextDouble() * 0.3;
            float x = (float) Math.cos(angle) * w * 0.72f;
            float y = (float) Math.sin(angle) * h * 0.72f;
            Render2D.line(w / 2 + x * (float) inner, h / 2 + y * (float) inner, w / 2 + x, h / 2 + y, 0.8f, Colors.alpha(color.argb(), strength));
        }
    }
}
