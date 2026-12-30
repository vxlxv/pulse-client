package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

public final class HitSound extends Module implements HitTracker.Listener {
    private final ModeSetting sound = add(new ModeSetting("sound", "Sound", "", "Orb", "Click", "Pling", "Pop", "Anvil", "Arrow hit"));
    private final NumberSetting volume = add(new NumberSetting("volume", "Volume", "", 60, 5, 100, 5, "%"));
    private final NumberSetting pitch = add(new NumberSetting("pitch", "Pitch", "", 1, 0.5, 2, 0.05));

    public HitSound() {
        super("hit_sound", "Hit Sound", "Plays a sound only you can hear when your attack does damage", Category.COMBAT, "volume-2");
    }

    @Override public void onHit(Entity target) { Sounds.play(event(sound.get()), volume.asFloat() / 100, pitch.asFloat()); }

    private static SoundEvent event(String name) {
        return switch (name) {
            case "Click" -> SoundEvents.UI_BUTTON_CLICK.value();
            case "Pling" -> SoundEvents.NOTE_BLOCK_PLING.value();
            case "Pop" -> SoundEvents.ITEM_PICKUP;
            case "Anvil" -> SoundEvents.ANVIL_LAND;
            case "Arrow hit" -> SoundEvents.ARROW_HIT_PLAYER;
            default -> SoundEvents.EXPERIENCE_ORB_PICKUP;
        };
    }
}
