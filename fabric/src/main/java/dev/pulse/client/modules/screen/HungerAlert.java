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

import java.util.Locale;

public final class HungerAlert extends Module {
    private final NumberSetting threshold = add(new NumberSetting("threshold", "Warn at", "Below 3.5 you cannot sprint", 4, 0.5, 9, 0.5, " drumsticks"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Alarm alarm = new Alarm();

    public HungerAlert() {
        super("hunger_alert", "Hunger Alert", "Reminds you to eat before you get too hungry", Category.PLAYER, "utensils");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        float food = mc.player.getFoodData().getFoodLevel() / 2f;
        boolean hungry = food <= threshold.get() && !mc.player.getAbilities().instabuild && mc.player.isAlive();
        if (!alarm.update(hungry)) return;
        PulseClient.notifications().info("utensils", "Time to eat", String.format(Locale.ROOT, "%.1f of 10 drumsticks left", food));
        if (sound.on()) Sounds.play(SoundEvents.GENERIC_EAT.value(), 0.8f, 1);
    }
}
