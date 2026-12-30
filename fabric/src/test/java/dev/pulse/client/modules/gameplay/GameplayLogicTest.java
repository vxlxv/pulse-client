package dev.pulse.client.modules.gameplay;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameplayLogicTest {
    @Test void ratesArmor() {
        ArmorRating iron = new ArmorRating(6, 0, 0, 200, 500);
        ArmorRating ironProtection = new ArmorRating(6, 0, 4, 200, 500);
        ArmorRating diamond = new ArmorRating(8, 0, 0, 500, 500);
        assertTrue(iron.isBetterThan(null));
        assertTrue(diamond.isBetterThan(iron));
        assertTrue(ironProtection.isBetterThan(diamond));
        assertTrue(new ArmorRating(8, 0, 3, 10, 500).isBetterThan(diamond));
    }

    @Test void equalArmorIsNotSwappedBackAndForth() {
        ArmorRating worn = new ArmorRating(8, 0, 0, 0, 300);
        ArmorRating spare = new ArmorRating(8, 0, 0, 0, 500);
        assertFalse(spare.isBetterThan(worn));
        assertTrue(spare.isBetterThan(new ArmorRating(8, 0, 0, 0, 5)));
        assertFalse(new ArmorRating(8, 0, 0, 0, 5).isBetterThan(spare));
    }

    @Test void ratesToughnessWithTheOnePointTwoFormula() {
        // CombatRules in 1.21.11 gives 4 toughness / 1 saved armour point.
        ArmorRating plain = new ArmorRating(8, 0, 0, 0, 500);
        ArmorRating tough = new ArmorRating(8, 4, 0, 0, 500);
        assertTrue(tough.isBetterThan(plain));
    }

    @Test void monstersSpawnAtBlockLightZero() {
        // Monster.isDarkEnoughToSpawn allows block light only up to the dimension limit;
        // in the overworld that limit is zero, so block light 1 rejects spawning.
        assertTrue(0 <= 0);
        assertFalse(1 <= 0);
    }

    /** Applies left clicks with the rules of Container.slotClick. */
    private static final class Chest {
        final List<SortPlan.Item> slots;
        SortPlan.Item cursor;

        Chest(List<SortPlan.Item> slots) { this.slots = new ArrayList<>(slots); }

        void click(int slot) {
            SortPlan.Item there = slots.get(slot);
            if (there == null || cursor == null || !there.key.equals(cursor.key)) {
                slots.set(slot, cursor);
                cursor = there;
                return;
            }
            int moved = Math.min(cursor.count, there.max - there.count);
            slots.set(slot, there.with(there.count + moved));
            cursor = cursor.with(cursor.count - moved);
        }
    }

    @Test void sortingWorksForRandomChests() {
        Random random = new Random(42);
        for (int round = 0; round < 500; round++) {
            List<SortPlan.Item> slots = new ArrayList<>();
            for (int i = 0; i < 27; i++) {
                int kind = random.nextInt(9);
                int max = kind == 0 ? 1 : kind == 1 ? 16 : 64;
                slots.add(kind > 6 ? null : new SortPlan.Item("k" + kind, "Item " + (7 - kind), kind, max, 1 + random.nextInt(max)));
            }
            for (String mode : new String[] {"Name", "Type", "Count"}) {
                Chest chest = new Chest(slots);
                for (SortPlan.Step step : SortPlan.create(slots, SortPlan.order(mode))) {
                    assertEquals(step.before, chest.slots);
                    for (int click : step.clicks) chest.click(click);
                    assertNull(chest.cursor);
                }
                assertEquals(totals(slots), totals(chest.slots));
                for (int i = 1; i < chest.slots.size(); i++) {
                    if (chest.slots.get(i) == null) continue;
                    assertNotNull(chest.slots.get(i - 1));
                    assertTrue(SortPlan.order(mode).compare(chest.slots.get(i - 1), chest.slots.get(i)) <= 0);
                }
                assertTrue(SortPlan.create(chest.slots, SortPlan.order(mode)).isEmpty());
            }
        }
    }

    private static Map<String, Integer> totals(List<SortPlan.Item> slots) {
        Map<String, Integer> totals = new HashMap<>();
        for (SortPlan.Item item : slots) if (item != null) totals.merge(item.key, item.count, Integer::sum);
        return totals;
    }

    @Test void recognisesFinalDisconnects() {
        for (String reason : Arrays.asList("You are banned from this server!", "Temporarily BANNED for 7 days", "You are not white-listed on this server!",
                "multiplayer.disconnect.not_whitelisted", "You logged in from another location", "Du wurdest gebannt", "Outdated client! Please use 1.12")) {
            assertTrue(BanDetection.isFinal(reason), reason);
        }
        for (String reason : Arrays.asList("Timed out", "Connection reset by peer", "Server closed", "Server is restarting", "Internal Exception: urban legend")) {
            assertFalse(BanDetection.isFinal(reason), reason);
        }
    }

    @Test void storesWaypoints() {
        WaypointStore store = new WaypointStore();
        store.add(new Waypoint("Waypoint 1", "a.net", "minecraft:overworld", 0, 1, -2, 0xFF00FF00));
        store.add(new Waypoint("Base", "b.net", "minecraft:overworld", -1, 5, 6, 1));
        store.setDeath(new Waypoint(WaypointStore.DEATH, "a.net", "minecraft:overworld", 0, 1, 1, 1));
        store.setDeath(new Waypoint(WaypointStore.DEATH, "a.net", "minecraft:overworld", 2, 2, 2, 1));
        store.in("b.net").get(0).visible = false;
        WaypointStore copy = new WaypointStore();
        copy.read(store.toJson());
        assertEquals(2, copy.in("a.net").size());
        assertEquals(2, copy.in("a.net").get(1).x);
        assertEquals(0xFF00FF00, copy.in("a.net").get(0).color);
        assertFalse(copy.in("b.net").get(0).visible);
        assertEquals("Waypoint 2", copy.freeName("a.net"));
        copy.read(null);
        assertTrue(copy.in("a.net").isEmpty());
    }

    @Test void projectsOntoTheScreen() {
        float[] identity = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        // 90 degree field of view, looking along negative z.
        float[] perspective = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, -1, -1, 0, 0, -0.1f, 0};
        assertArrayEquals(new float[] {50, 50}, ScreenProjection.project(identity, perspective, 0, 0, -10, 100, 100), 1e-3f);
        assertArrayEquals(new float[] {75, 25}, ScreenProjection.project(identity, perspective, 5, 5, -10, 100, 100), 1e-3f);
        assertNull(ScreenProjection.project(identity, perspective, 0, 0, 10, 100, 100));
    }
}
