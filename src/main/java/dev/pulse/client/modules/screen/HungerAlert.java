package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Locale;

public final class HungerAlert extends Module {
    private final NumberSetting threshold = add(new NumberSetting("threshold", "Warn at", "Below 3.5 you cannot sprint", 4, 0.5, 9, 0.5, " drumsticks"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Alarm alarm = new Alarm();

    public HungerAlert() {
        super("hunger_alert", "Hunger Alert", "Reminds you to eat before you get too hungry", Category.PLAYER, "utensils");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        float food = mc.thePlayer.getFoodStats().getFoodLevel() / 2f;
        boolean hungry = food <= threshold.get() && !mc.thePlayer.capabilities.isCreativeMode && mc.thePlayer.isEntityAlive();
        if (!alarm.update(hungry)) return;
        PulseClient.notifications().info("utensils", "Time to eat", String.format(Locale.ROOT, "%.1f of 10 drumsticks left", food));
        if (sound.on()) mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("random.eat"), 1));
    }
}
