package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.time.LocalTime;
import java.util.Locale;

public final class AlarmClock extends Module {
    private final NumberSetting hour = add(new NumberSetting("hour", "Hour", "", 20, 0, 23, 1));
    private final NumberSetting minute = add(new NumberSetting("minute", "Minute", "", 0, 0, 59, 1));
    private final TextSetting message = add(new TextSetting("message", "Message", "", "Time to stop playing", 60));

    private final Alarm alarm = new Alarm();

    public AlarmClock() {
        super("alarm_clock", "Alarm Clock", "Reminds you every day at a time of your choice while the game runs", Category.UTILITY, "alarm-clock");
    }

    static boolean due(LocalTime now, int hour, int minute) { return now.getHour() == hour && now.getMinute() == minute; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        LocalTime now = LocalTime.now();
        if (!alarm.update(due(now, hour.asInt(), minute.asInt()))) return;
        PulseClient.notifications().info("alarm-clock", String.format(Locale.ROOT, "It is %02d:%02d", hour.asInt(), minute.asInt()), message.get());
        Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("random.levelup"), 1));
    }
}
