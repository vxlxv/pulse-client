package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SoundFilter extends Module {
    private final Map<BooleanSetting, String[]> groups = new LinkedHashMap<>();

    public SoundFilter() {
        super("sound_filter", "Sound Filter", "Silences the kinds of sounds you choose", Category.UTILITY, "volume-x");
        group("rain", "Rain", true, "ambient.weather.rain");
        group("thunder", "Thunder", false, "ambient.weather.thunder");
        group("portal", "Portals", true, "portal.");
        group("minecart", "Minecarts", false, "minecart.");
        group("mobs", "Mobs", false, "mob.");
        group("steps", "Footsteps", false, "step.");
        group("explosions", "Explosions", false, "random.explode", "game.tnt.");
        group("notes", "Note blocks", false, "note.");
        group("anvil", "Anvils", false, "random.anvil_");
        group("experience", "Experience", false, "random.orb", "random.levelup");
        group("fireworks", "Fireworks", false, "fireworks.");
        group("doors", "Doors and chests", false, "random.door_", "random.chest");
    }

    private void group(String id, String name, boolean on, String... prefixes) { groups.put(add(new BooleanSetting(id, name, "", on)), prefixes); }

    static boolean matches(String sound, String... prefixes) {
        for (String prefix : prefixes) if (sound.startsWith(prefix)) return true;
        return false;
    }

    @SubscribeEvent public void onSound(PlaySoundEvent event) {
        for (Map.Entry<BooleanSetting, String[]> group : groups.entrySet()) {
            if (group.getKey().on() && matches(event.name, group.getValue())) event.result = null;
        }
    }
}
