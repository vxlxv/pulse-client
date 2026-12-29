package dev.pulse.client.modules.gameplay;


import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


/**
 * Works out left clicks that sort slots. Clicks come in groups; the cursor is empty before and after each group, so
 * sorting can stop between groups without leaving an item behind.
 */
final class SortPlan {
    static final class Item {
        final String key;
        final String name;
        final int type;
        final int max;
        final int count;

        /** @param key equal for items that stack with each other */
        Item(String key, String name, int type, int max, int count) {
            this.key = key;
            this.name = name;
            this.type = type;
            this.max = max;
            this.count = count;
        }

        Item with(int newCount) { return newCount == 0 ? null : new Item(key, name, type, max, newCount); }

        @Override public boolean equals(Object other) {
            return other instanceof Item && ((Item) other).key.equals(key) && ((Item) other).count == count;
        }

        @Override public int hashCode() { return Objects.hash(key, count); }
    }

    static final class Step {
        final List<Item> before;
        final int[] clicks;

        Step(List<Item> before, int... clicks) {
            this.before = before;
            this.clicks = clicks;
        }
    }

    private SortPlan() { }

    static Comparator<Item> order(String mode) {
        Comparator<Item> byName = Comparator.comparing((Item item) -> item.name, String.CASE_INSENSITIVE_ORDER).thenComparing(item -> item.key);
        // Full stacks first; the planner relies on it.
        Comparator<Item> byCount = Comparator.comparingInt((Item item) -> -item.count);
        if (mode.equals("Type")) return Comparator.comparingInt((Item item) -> item.type).thenComparing(byName).thenComparing(byCount);
        if (mode.equals("Count")) return byCount.thenComparing(byName);
        return byName.thenComparing(byCount);
    }

    /** @param slots contents by position; null for empty */
    static List<Step> create(List<Item> slots, Comparator<Item> order) {
        List<Item> state = new ArrayList<>(slots);
        List<Step> steps = new ArrayList<>();
        merge(state, steps);
        List<Item> target = new ArrayList<>(state);
        target.removeIf(Objects::isNull);
        Collections.sort(target, order);
        for (int i = 0; i < target.size(); i++) {
            Item wanted = target.get(i);
            if (wanted.equals(state.get(i))) continue;
            int from = i + 1;
            while (!wanted.equals(state.get(from))) from++;
            Item displaced = state.get(i);
            steps.add(displaced == null ? new Step(new ArrayList<>(state), from, i) : new Step(new ArrayList<>(state), from, i, from));
            state.set(i, wanted);
            state.set(from, displaced);
        }
        return steps;
    }

    private static void merge(List<Item> state, List<Step> steps) {
        for (int to = 0; to < state.size(); to++) {
            for (int from = state.size() - 1; from > to; from--) {
                Item target = state.get(to);
                Item source = state.get(from);
                if (target == null || source == null || !target.key.equals(source.key)) continue;
                if (target.count >= target.max || source.count >= source.max) continue;
                int moved = Math.min(source.count, target.max - target.count);
                List<Item> before = new ArrayList<>(state);
                steps.add(moved == source.count ? new Step(before, from, to) : new Step(before, from, to, from));
                state.set(to, target.with(target.count + moved));
                state.set(from, source.with(source.count - moved));
            }
        }
    }
}
