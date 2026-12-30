package dev.pulse.client.modules.screen;

import dev.pulse.client.event.PlaySoundEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class SoundFilter extends Module {
    /** Regular expressions for the names of sounds. */
    private final Map<BooleanSetting, Pattern> groups = new LinkedHashMap<>();
    static final String MOBS = "entity\\.(?!player|generic|item|arrow|tnt|lightning|minecart|boat|experience|firework|leash|fishing|armor_stand|painting|glow_item|(?:.*_)?item_frame).*(?<!\\.step)";

    public SoundFilter() {
        super("sound_filter", "Sound Filter", "Silences the kinds of sounds you choose", Category.UTILITY, "volume-x");
        group("rain", "Rain", true, "weather\\.rain.*");
        group("thunder", "Thunder", false, "entity\\.lightning_bolt\\..*");
        group("portal", "Portals", true, "block\\.(end_)?portal\\..*");
        group("minecart", "Minecarts", false, "entity\\.minecart\\..*");
        group("mobs", "Mobs", false, MOBS);
        group("steps", "Footsteps", false, ".*\\.step");
        group("explosions", "Explosions", false, "entity\\.(generic\\.explode|tnt\\..*|dragon_fireball\\.explode)");
        group("notes", "Note blocks", false, "block\\.note_block\\..*");
        group("anvil", "Anvils", false, "block\\.anvil\\..*");
        group("experience", "Experience", false, "entity\\.(experience_orb\\..*|player\\.levelup)");
        group("fireworks", "Fireworks", false, "entity\\.firework_rocket\\..*");
        group("doors", "Doors and chests", false, "block\\.(.*door|.*fence_gate|.*chest|barrel|shulker_box)\\.(open|close)");
    }

    private void group(String id, String name, boolean on, String names) { groups.put(add(new BooleanSetting(id, name, "", on)), Pattern.compile(names)); }

    @SubscribeEvent public void onSound(PlaySoundEvent event) {
        for (Map.Entry<BooleanSetting, Pattern> group : groups.entrySet()) {
            if (group.getKey().on() && group.getValue().matcher(event.name).matches()) event.setCanceled(true);
        }
    }
}
