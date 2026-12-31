package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ItemCounter extends HudModule {
    private final ModeSetting layout = add(new ModeSetting("layout", "Layout", "", "Vertical", "Horizontal"));
    private final BooleanSetting hideEmpty = add(new BooleanSetting("hideEmpty", "Hide items you have none of", "", true));

    private final class Counted {
        final BooleanSetting shown;
        final Item icon;
        final Predicate<ItemStack> matches;

        Counted(String id, String name, boolean on, ItemLike icon, Predicate<ItemStack> matches) {
            this.shown = add(new BooleanSetting(id, name, "Count " + name.toLowerCase(java.util.Locale.ROOT) + " in your inventory", on));
            this.icon = icon.asItem();
            this.matches = matches;
        }
    }

    private static final class Entry {
        final ItemStack icon;
        final int count;

        Entry(ItemStack icon, int count) {
            this.icon = icon;
            this.count = count;
        }
    }

    private final BooleanSetting held = add(new BooleanSetting("held", "Held item", "Total of whatever is in your hand", true));
    private final List<Counted> presets = new ArrayList<>();

    public ItemCounter() {
        super("item_counter", "Item Counter", "Totals of the held item and of items you choose", Category.HUD, "package", 1, 2, 114, -4);
        presets.add(new Counted("arrows", "Arrows", true, Items.ARROW, s -> s.getItem() == Items.ARROW));
        presets.add(new Counted("apples", "Golden apples", true, Items.GOLDEN_APPLE, s -> s.getItem() == Items.GOLDEN_APPLE));
        presets.add(new Counted("pearls", "Ender pearls", true, Items.ENDER_PEARL, s -> s.getItem() == Items.ENDER_PEARL));
        presets.add(new Counted("potions", "Potions", false, Items.SPLASH_POTION, s -> s.getItem() instanceof PotionItem));
        presets.add(new Counted("blocks", "Blocks", false, Blocks.STONE, s -> s.getItem() instanceof BlockItem));
    }

    private static int count(Predicate<ItemStack> matches) {
        int total = 0;
        if (mc.player != null) for (ItemStack stack : Stacks.inventory()) if (stack != null && matches.test(stack)) total += stack.getCount();
        return total;
    }

    private List<Entry> entries(boolean preview) {
        List<Entry> entries = new ArrayList<>();
        ItemStack hand = mc.player == null ? null : Stacks.held(mc.player);
        if (held.on() && hand != null && hand.isStackable()) {
            entries.add(new Entry(hand, count(s -> ItemStack.isSameItem(s, hand) && ItemStack.isSameItemSameComponents(s, hand))));
        }
        for (Counted preset : presets) {
            if (!preset.shown.on() || hand != null && held.on() && hand.isStackable() && preset.icon == hand.getItem()) continue;
            int total = count(preset.matches);
            if (total > 0 || !hideEmpty.on()) entries.add(new Entry(new ItemStack(preset.icon), total));
        }
        if (entries.isEmpty() && preview) {
            entries.add(new Entry(new ItemStack(Items.ARROW), 64));
            entries.add(new Entry(new ItemStack(Items.GOLDEN_APPLE), 8));
        }
        return entries;
    }

    @Override public boolean hasContent() { return !entries(false).isEmpty(); }

    private float cell(List<Entry> entries) {
        float width = 0;
        for (Entry entry : entries) width = Math.max(width, textWidth(String.valueOf(entry.count)));
        return width + 23;
    }

    @Override public float width(boolean preview) {
        List<Entry> entries = entries(preview);
        return layout.is("Horizontal") ? entries.size() * cell(entries) + 3 : cell(entries) + 3;
    }

    @Override public float height(boolean preview) { return layout.is("Horizontal") ? 22 : entries(preview).size() * 18 + 4; }

    @Override protected void draw(float partialTicks, boolean preview) {
        List<Entry> entries = entries(preview);
        boolean horizontal = layout.is("Horizontal");
        float cell = cell(entries);
        for (int i = 0; i < entries.size(); i++) {
            float x = 3 + (horizontal ? i * cell : 0);
            float y = 3 + (horizontal ? 0 : i * 18);
            ItemIcons.draw(entries.get(i).icon, x, y);
            text(String.valueOf(entries.get(i).count), x + 19, y + 2.5f, textColor.argb());
        }
    }
}
