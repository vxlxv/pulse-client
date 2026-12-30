package dev.pulse.client.modules.screen;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

public final class HealthAlert extends Module {
    private final NumberSetting threshold = add(new NumberSetting("threshold", "Below", "", 3, 1, 9, 0.5, " hearts"));
    private final NumberSetting volume = add(new NumberSetting("volume", "Volume", "", 80, 10, 100, 10, "%"));

    private int ticks;

    public HealthAlert() {
        super("health_alert", "Heartbeat", "Plays a heartbeat while you are low on health, faster the fewer hearts are left", Category.PLAYER, "heart-pulse");
    }

    /** Ticks between two beats. */
    static int interval(float hearts, float threshold) { return Math.round(10 + 14 * Math.max(0, Math.min(1, hearts / threshold))); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused() || mc.gameMode.getPlayerMode().isCreative()) return;
        float hearts = mc.player.getHealth() / 2;
        if (hearts <= 0 || hearts >= threshold.get()) {
            ticks = 0;
            return;
        }
        int interval = interval(hearts, threshold.asFloat());
        // Two thumps, the second one softer.
        if (ticks == 0) beat(1);
        else if (ticks == 4) beat(0.6f);
        ticks = (ticks + 1) % interval;
    }

    private void beat(float strength) { Sounds.play(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), strength * volume.asFloat() / 100, 0.6f); }
}
