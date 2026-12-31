package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

public final class BreakReminder extends Module {
    private final NumberSetting minutes = add(new NumberSetting("minutes", "Every", "", 60, 10, 180, 5, " min"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final PlayClock clock = new PlayClock();

    public BreakReminder() {
        super("break_reminder", "Break Reminder", "Suggests a short break after you have played for a while", Category.UTILITY, "coffee");
    }

    @Override protected void onEnable() { clock.reset(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || !clock.update(mc.player != null, System.currentTimeMillis(), minutes.asInt())) return;
        PulseClient.notifications().info("coffee", "Time for a break", "You have been playing for " + minutes.asInt() + " minutes");
        if (sound.on()) Sounds.play(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8f, 1);
    }
}
