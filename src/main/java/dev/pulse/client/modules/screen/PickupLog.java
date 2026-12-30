package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Colors;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class PickupLog extends HudModule {
    private static final int ROW = 18;
    private static final long FADE = 400;
    private static PickupLog instance;

    private final NumberSetting rows = add(new NumberSetting("rows", "Lines", "", 5, 1, 10, 1));
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Duration", "", 4, 1, 15, 1, " s"));

    private static final class Entry {
        final ItemStack stack;
        int count;
        long at;

        Entry(ItemStack stack, int count, long at) {
            this.stack = stack;
            this.count = count;
            this.at = at;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public PickupLog() {
        super("pickup_log", "Pickup Log", "Lists the items you just picked up", Category.HUD, "clipboard-list");
        instance = this;
    }

    @Override protected void onDisable() { entries.clear(); }

    /** Called when the server says that somebody collected an entity. */
    public static void collected(Entity item, Entity collector) {
        if (instance == null || !instance.isEnabled() || !(item instanceof EntityItem) || collector != mc.thePlayer) return;
        instance.add(((EntityItem) item).getEntityItem());
    }

    private void add(ItemStack stack) {
        long now = System.currentTimeMillis();
        for (Entry entry : entries) {
            if (!entry.stack.isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(entry.stack, stack)) continue;
            entry.count += stack.stackSize;
            entry.at = now;
            return;
        }
        entries.add(new Entry(stack.copy(), stack.stackSize, now));
    }

    private List<Entry> visible(boolean preview) {
        long now = System.currentTimeMillis();
        entries.removeIf(entry -> now - entry.at > seconds.get() * 1000);
        if (!entries.isEmpty() || !preview) return entries.subList(Math.max(0, entries.size() - rows.asInt()), entries.size());
        return Arrays.asList(new Entry(new ItemStack(Items.iron_ingot), 12, now), new Entry(new ItemStack(Items.diamond), 2, now));
    }

    private static String label(Entry entry) { return "+" + entry.count + "  " + entry.stack.getDisplayName(); }

    @Override public boolean hasContent() { return !visible(false).isEmpty(); }

    @Override public float width(boolean preview) {
        float width = 0;
        for (Entry entry : visible(preview)) width = Math.max(width, textWidth(label(entry)));
        return width + 28;
    }

    @Override public float height(boolean preview) { return visible(preview).size() * ROW + 2; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float y = 2;
        long now = System.currentTimeMillis();
        for (Entry entry : visible(preview)) {
            double left = seconds.get() * 1000 - (now - entry.at);
            ItemIcons.draw(entry.stack, 3, y);
            text(label(entry), 23, y + 3, Colors.alpha(textColor.argb(), Math.max(0.05, Math.min(1, left / FADE))));
            y += ROW;
        }
    }
}
