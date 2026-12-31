package dev.pulse.client.modules.hud;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Use progress and cooldowns come from the game; the optional timers only run on this client. */
public final class ItemUseIndicator extends HudModule {
    private static final float BAR = 70;

    private final BooleanSetting progress = add(new BooleanSetting("progress", "Use progress", "Bow draw, eating and drinking", true));
    private final BooleanSetting cooldowns = add(new BooleanSetting("cooldowns", "Item cooldowns", "Items in your hotbar that cannot be used yet", true));
    private final BooleanSetting pearl = add(new BooleanSetting("pearl", "Ender pearl timer", "Personal timer after throwing a pearl, for servers with a pearl cooldown", false));
    private final NumberSetting pearlSeconds = add(new NumberSetting("pearlSeconds", "Pearl timer length", "", 16, 1, 60, 1, " s"), pearl::on);
    private final BooleanSetting apple = add(new BooleanSetting("apple", "Golden apple timer", "Personal timer after eating a golden apple", false));
    private final NumberSetting appleSeconds = add(new NumberSetting("appleSeconds", "Apple timer length", "", 30, 1, 300, 1, " s"), apple::on);

    private long pearlAt;
    private long appleAt;
    private int pearlCount = -1;
    private int pearlSlot;

    private static final class Row {
        final ItemStack icon;
        final float fraction;
        final String text;

        Row(ItemStack icon, float fraction, String text) {
            this.icon = icon;
            this.fraction = fraction;
            this.text = text;
        }
    }

    public ItemUseIndicator() {
        super("item_cooldown", "Item Cooldown Indicator", "Bow draw, eating progress and item cooldowns, plus personal pearl and apple timers", Category.HUD, "hourglass", 1, 1, 0, 34);
    }

    @Override protected void onDisable() {
        pearlAt = appleAt = 0;
        pearlCount = -1;
    }

    /** A thrown pearl leaves the held stack at once, which confirms the throw. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (mc.player == null || event.phase != TickEvent.Phase.END) return;
        ItemStack held = Stacks.held(mc.player);
        int count = held != null && held.getItem() == Items.ENDER_PEARL ? held.getCount() : 0;
        if (count < pearlCount && mc.screen == null && Stacks.selected() == pearlSlot && mc.options.keyUse.isDown()) pearlAt = System.currentTimeMillis();
        pearlCount = count;
        pearlSlot = Stacks.selected();
        boolean eating = mc.player.isUsingItem() && mc.player.getUseItem().getItem() == Items.GOLDEN_APPLE;
        if (eating && mc.player.getUseItemRemainingTicks() <= 1) appleAt = System.currentTimeMillis();
    }

    private List<Row> rows(boolean preview) {
        List<Row> rows = new ArrayList<>(3);
        ItemStack used = mc.player == null || !mc.player.isUsingItem() ? null : mc.player.getUseItem();
        if (progress.on() && used != null && used.getUseAnimation() != ItemUseAnimation.BLOCK && used.getUseAnimation() != ItemUseAnimation.NONE) {
            float duration = used.getItem() instanceof BowItem ? 20 : used.getUseDuration(mc.player);
            float fraction = Math.min(1, mc.player.getTicksUsingItem() / Math.max(1, duration));
            rows.add(new Row(used, fraction, Math.round(fraction * 100) + "%"));
        }
        if (cooldowns.on() && mc.player != null) addCooldowns(rows);
        if (pearl.on()) timer(rows, new ItemStack(Items.ENDER_PEARL), pearlAt, pearlSeconds.get());
        if (apple.on()) timer(rows, new ItemStack(Items.GOLDEN_APPLE), appleAt, appleSeconds.get());
        if (rows.isEmpty() && preview) rows.add(new Row(new ItemStack(Items.BOW), 0.65f, "65%"));
        return rows;
    }

    private static void addCooldowns(List<Row> rows) {
        Set<Item> shown = new HashSet<>();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = Stacks.slot(slot);
            float left = stack == null ? 0 : mc.player.getCooldowns().getCooldownPercent(stack, 0);
            if (left > 0 && shown.add(stack.getItem())) rows.add(new Row(stack, left, Math.round(left * 100) + "%"));
        }
    }

    private static void timer(List<Row> rows, ItemStack icon, long since, double seconds) {
        double left = seconds - (System.currentTimeMillis() - since) / 1000.0;
        if (since > 0 && left > 0) rows.add(new Row(icon, (float) (left / seconds), HudFormat.decimal(left) + "s"));
    }

    @Override public boolean hasContent() { return !rows(false).isEmpty(); }
    @Override public float width(boolean preview) { return BAR + 28; }
    @Override public float height(boolean preview) { return Math.max(1, rows(preview).size()) * 19 + 3; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float y = 3;
        for (Row row : rows(preview)) {
            ItemIcons.draw(row.icon, 3, y);
            text(row.text, 23, y, textColor.argb());
            Render2D.rounded(23, y + 12, BAR, 2.5f, 1.25f, 0x60000000);
            Render2D.horizontalGradient(23, y + 12, Math.max(2.5f, BAR * row.fraction), 2.5f, 1.25f, Theme.primary(), Theme.secondary());
            y += 19;
        }
    }
}
