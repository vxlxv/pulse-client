package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.ModeSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Collections;
import java.util.List;

public final class Speedometer extends TextHudModule {
    private final ModeSetting unit = add(new ModeSetting("unit", "Unit", "", "Blocks/s", "km/h"));
    private final ModeSetting axes = add(new ModeSetting("axes", "Measure", "Whether falling and climbing count", "Horizontal", "All directions"));
    private double speed;

    public Speedometer() {
        super("speedometer", "Speedometer", "How fast you are moving", Category.HUD, "zap", 0, 0, 4, 104);
    }

    @Override protected void onEnable() { speed = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused()) return;
        double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
        double dy = axes.is("Horizontal") ? 0 : mc.thePlayer.posY - mc.thePlayer.prevPosY;
        double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
        speed += (Math.sqrt(dx * dx + dy * dy + dz * dz) * 20 - speed) * 0.3;
        if (speed < 0.01) speed = 0;
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean kmh = unit.is("km/h");
        return Collections.singletonList(new Line("SPEED", HudFormat.decimal(kmh ? speed * 3.6 : speed) + (kmh ? " km/h" : " b/s")));
    }
}
