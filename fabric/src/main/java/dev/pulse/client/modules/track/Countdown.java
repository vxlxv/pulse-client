package dev.pulse.client.modules.track;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.sounds.SoundEvents;

public final class Countdown extends HudModule {
    private final NumberSetting minutes = add(new NumberSetting("minutes", "Minutes", "Countdown minutes", 5, 0, 180, 1));
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Seconds", "Countdown seconds", 0, 0, 59, 1));
    private final CountdownTimer timer = new CountdownTimer();
    private long configured = -1;
    private boolean notified;

    public Countdown() {
        super("countdown", "Countdown", "Counts down to a notification. The key of this module starts, pauses and resets it", Category.HUD, "hourglass");
    }

    @Override public void onBindPressed() {
        setEnabled(true);
        configure();
        timer.press(System.currentTimeMillis());
        notified = false;
    }

    @Override protected void onEnable() {
        configure();
        notified = false;
    }

    @Override protected void onDisable() { timer.reset(); notified = false; }

    private void configure() {
        long signature = minutes.asInt() * 60L + seconds.asInt();
        if (signature != configured) {
            configured = signature;
            timer.configure(minutes.asInt(), seconds.asInt());
            notified = false;
        }
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        configure();
        long now = System.currentTimeMillis();
        timer.update(now);
        if (timer.isFinished() && timer.duration() > 0 && !notified) {
            notified = true;
            PulseClient.notifications().success("Countdown", "Time is up");
            Sounds.play(SoundEvents.NOTE_BLOCK_PLING.value(), 0.6f, 0.8f);
        }
    }

    @Override public float width(boolean preview) { return 86; }
    @Override public float height(boolean preview) { return 24; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long remaining = preview ? 2 * 60 * 1000 + 30 * 1000 : timer.remaining(System.currentTimeMillis());
        String text = TrackFormat.time(remaining + 999);
        text(text, 6, 4, timer.isRunning() ? Theme.SUCCESS : textColor.argb());
        float progress = preview ? 0.65f : timer.duration() <= 0 ? 0 : (float) remaining / timer.duration();
        Render2D.rect(6, 18, 74, 3, 0x40000000);
        Render2D.rect(6, 18, 74 * Math.max(0, Math.min(1, progress)), 3, Theme.secondary());
    }
}
