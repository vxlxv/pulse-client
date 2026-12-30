package dev.pulse.client.modules.screen;

import org.junit.jupiter.api.Test;

import dev.pulse.client.setting.BooleanSetting;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.world.food.FoodProperties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreenLogicTest {
    @Test void estimatesTheTickRate() {
        TickRate rate = new TickRate();
        assertEquals(0, rate.get(0));
        for (int i = 0; i < 10; i++) rate.update(100 + i * 20, i * 2_000_000_000L);
        assertEquals(10, rate.get(18_000_000_000L), 1e-6);
        assertEquals(4, rate.get(23_000_000_000L), 1e-6);
        rate.update(5, 19_000_000_000L);
        assertEquals(0, rate.get(19_000_000_000L));
    }

    @Test void neverShowsMoreThanFullSpeed() {
        TickRate rate = new TickRate();
        rate.update(20, 0);
        rate.update(40, 900_000_000L);
        assertEquals(20, rate.get(900_000_000L), 1e-6);
    }

    @Test void alarmsOnce() {
        Alarm alarm = new Alarm();
        assertTrue(alarm.update(true));
        assertFalse(alarm.update(true));
        assertFalse(alarm.update(false));
        assertTrue(alarm.update(true));
    }

    @Test void heartbeatGetsFaster() { assertTrue(HealthAlert.interval(0.5f, 3) < HealthAlert.interval(2.5f, 3)); }

    @Test void groupsSounds() {
        assertTrue(Pattern.compile(SoundFilter.MOBS).matcher("entity.pig.ambient").matches());
        assertTrue(Pattern.compile(SoundFilter.MOBS).matcher("entity.zombie.ambient").matches());
        assertTrue(Pattern.compile(SoundFilter.MOBS).matcher("entity.skeleton.ambient").matches());
        assertFalse(Pattern.compile(SoundFilter.MOBS).matcher("entity.zombie.step").matches());
        assertFalse(Pattern.compile(SoundFilter.MOBS).matcher("entity.player.hurt").matches());
        assertFalse(Pattern.compile(SoundFilter.MOBS).matcher("random.pop").matches());
    }

    @Test void soundFilterPatternsMatchRealNames() throws Exception {
        Field field = SoundFilter.class.getDeclaredField("groups");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<BooleanSetting, Pattern> groups = (Map<BooleanSetting, Pattern>) field.get(new SoundFilter());
        String[][] names = {
            {"rain", "weather.rain", "weather.rain.above", "weather.rain"},
            {"thunder", "entity.lightning_bolt.thunder", "entity.lightning_bolt.impact", "entity.lightning_bolt.thunder"},
            {"portal", "block.portal.ambient", "block.portal.travel", "block.portal.trigger"},
            {"minecart", "entity.minecart.riding", "entity.minecart.inside", "entity.minecart.inside.underwater"},
            {"mobs", "entity.pig.ambient", "entity.zombie.ambient", "entity.skeleton.ambient"},
            {"steps", "block.grass.step", "block.stone.step", "entity.zombie.step"},
            {"explosions", "entity.generic.explode", "entity.tnt.primed", "entity.dragon_fireball.explode"},
            {"notes", "block.note_block.bell", "block.note_block.bass", "block.note_block.harp"},
            {"anvil", "block.anvil.land", "block.anvil.use", "block.anvil.break"},
            {"experience", "entity.experience_orb.pickup", "entity.player.levelup", "entity.experience_orb.pickup"},
            {"fireworks", "entity.firework_rocket.blast", "entity.firework_rocket.large_blast", "entity.firework_rocket.twinkle"},
            {"doors", "block.wooden_door.open", "block.iron_door.close", "block.chest.open"}
        };
        for (Map.Entry<BooleanSetting, Pattern> group : groups.entrySet()) {
            for (String[] row : names) {
                if (!row[0].equals(group.getKey().id())) continue;
                for (int i = 1; i < row.length; i++) {
                    assertTrue(group.getValue().matcher(row[i]).matches(), row[0] + " " + row[i]);
                }
            }
        }
        assertFalse(Pattern.compile(SoundFilter.MOBS).matcher("entity.player.hurt").matches());
        assertFalse(Pattern.compile(SoundFilter.MOBS).matcher("entity.zombie.step").matches());
    }

    @Test void searchIgnoresColours() {
        assertTrue(InventorySearch.matches("sharp", Arrays.asList("Sword", "\u00a77Sharpness V")));
        assertFalse(InventorySearch.matches("bow", Arrays.asList("Sword")));
    }

    @Test void foodValues() {
        // 1.21.11 FoodProperties stores absolute saturation; 0.8 is not multiplied by nutrition.
        FoodProperties food = new FoodProperties(8, 0.8f, false);
        assertEquals(0.8f, food.saturation(), 1e-4);
    }
}
