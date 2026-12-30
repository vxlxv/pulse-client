package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class EffectAlert extends Module {
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Warn", "Before the effect ends", 10, 3, 30, 1, " s"));
    private final BooleanSetting harmful = add(new BooleanSetting("harmful", "Harmful effects", "Also announce poison, slowness and so on", false));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Map<Integer, Alarm> alarms = new HashMap<>();

    public EffectAlert() {
        super("effect_alert", "Potion Alert", "Tells you when a potion effect is about to end", Category.PLAYER, "flask-round");
    }

    @Override protected void onDisable() { alarms.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        Set<Integer> active = new HashSet<>();
        for (PotionEffect effect : mc.thePlayer.getActivePotionEffects()) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            active.add(potion.id);
            // Beacons renew short effects all the time.
            boolean ending = !effect.getIsAmbient() && effect.getDuration() < seconds.get() * 20 && (harmful.on() || !potion.isBadEffect());
            if (!alarms.computeIfAbsent(potion.id, id -> new Alarm()).update(ending)) continue;
            PulseClient.notifications().info("flask-round", I18n.format(potion.getName()), "Ends in " + (effect.getDuration() / 20 + 1) + " s");
            if (sound.on()) mc.thePlayer.playSound("note.pling", 0.6f, 0.8f);
        }
        alarms.keySet().retainAll(active);
    }
}
