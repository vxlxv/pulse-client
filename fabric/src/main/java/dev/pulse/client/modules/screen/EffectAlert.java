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
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class EffectAlert extends Module {
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Warn", "Before the effect ends", 10, 3, 30, 1, " s"));
    private final BooleanSetting harmful = add(new BooleanSetting("harmful", "Harmful effects", "Also announce poison, slowness and so on", false));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Map<Holder<MobEffect>, Alarm> alarms = new HashMap<>();

    public EffectAlert() {
        super("effect_alert", "Potion Alert", "Tells you when a potion effect is about to end", Category.PLAYER, "flask-round");
    }

    @Override protected void onDisable() { alarms.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        Set<Holder<MobEffect>> active = new HashSet<>();
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            Holder<MobEffect> potion = effect.getEffect();
            active.add(potion);
            // Beacons renew short effects all the time.
            boolean ending = !effect.isAmbient() && !effect.isInfiniteDuration() && effect.getDuration() < seconds.get() * 20 && (harmful.on() || potion.value().getCategory() != MobEffectCategory.HARMFUL);
            if (!alarms.computeIfAbsent(potion, id -> new Alarm()).update(ending)) continue;
            PulseClient.notifications().info("flask-round", potion.value().getDisplayName().getString(), "Ends in " + (effect.getDuration() / 20 + 1) + " s");
            if (sound.on()) Sounds.play(SoundEvents.NOTE_BLOCK_PLING.value(), 0.6f, 0.8f);
        }
        alarms.keySet().retainAll(active);
    }
}
