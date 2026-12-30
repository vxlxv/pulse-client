package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public final class HitSound extends Module implements HitTracker.Listener {
    private final ModeSetting sound = add(new ModeSetting("sound", "Sound", "", "Orb", "Click", "Pling", "Pop", "Anvil", "Arrow hit"));
    private final NumberSetting volume = add(new NumberSetting("volume", "Volume", "", 60, 5, 100, 5, "%"));
    private final NumberSetting pitch = add(new NumberSetting("pitch", "Pitch", "", 1, 0.5, 2, 0.05));

    public HitSound() {
        super("hit_sound", "Hit Sound", "Plays a sound only you can hear when your attack does damage", Category.COMBAT, "volume-2");
    }

    @Override public void onHit(Entity target) { Minecraft.getMinecraft().thePlayer.playSound(resource(sound.get()), volume.asFloat() / 100, pitch.asFloat()); }

    private static String resource(String name) {
        switch (name) {
            case "Click": return "gui.button.press";
            case "Pling": return "note.pling";
            case "Pop": return "random.pop";
            case "Anvil": return "random.anvil_land";
            case "Arrow hit": return "random.successful_hit";
            default: return "random.orb";
        }
    }
}
