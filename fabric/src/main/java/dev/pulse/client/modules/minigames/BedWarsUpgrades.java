package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** BedWars team purchases with real item icons. */
final class BedWarsUpgrades extends HudModule {
    private final GameTracker tracker;

    BedWarsUpgrades(GameTracker tracker) {
        super("bedwars_upgrades", "Upgrade Tracker", "Tracks BedWars team upgrades and purchased traps with item icons", Category.MINIGAMES, "package-plus", 1, 0, 189, 147);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public boolean hasContent() { return "BEDWARS".equals(tracker.mode()) && !tracker.upgrades().isEmpty(); }
    @Override public float width(boolean preview) { return 70; }
    @Override public float height(boolean preview) { return 17 + (rowCount(preview) + 1) / 2 * 20; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Fonts.BOLD.draw("UPGRADES", 6, 5, 7.5f, Theme.TEXT);
        Map<String, List<GameTracker.Upgrade>> upgrades = tracker.upgrades();
        if (preview) {
            drawRow("Team", "Sharpness", new ItemStack(Items.IRON_SWORD), 5, 18);
            drawRow("Trap", "Alarm Trap", new ItemStack(Blocks.TRIPWIRE_HOOK), 39, 18);
            drawRow("Team", "Forge", new ItemStack(Blocks.FURNACE), 5, 38);
            return;
        }
        List<GameTracker.Upgrade> rows = new ArrayList<>();
        for (List<GameTracker.Upgrade> teamUpgrades : upgrades.values()) rows.addAll(teamUpgrades);
        for (int i = 0; i < rows.size(); i++) {
            GameTracker.Upgrade upgrade = rows.get(i);
            drawRow(upgrade.trap ? "Trap" : "Team", upgrade.name, icon(upgrade.name),
                    i % 2 == 0 ? 5 : 39, 18 + i / 2 * 20);
        }
    }

    private int rowCount(boolean preview) {
        int count = 0;
        for (List<GameTracker.Upgrade> upgrades : tracker.upgrades().values()) count += upgrades.size();
        return preview ? 3 : count;
    }

    private void drawRow(String team, String upgrade, ItemStack icon, float x, float y) {
        Render2D.rounded(x, y, 14, 14, 4, MinigameTeams.color(team));
        Gfx.item(icon, x - 1, y - 1, false);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(upgrade, 5.8f, 25), x + 15, y + 1, 5.8f, Theme.TEXT_MUTED);
    }

    private static ItemStack icon(String upgrade) {
        String lower = upgrade.toLowerCase(Locale.ROOT);
        if (lower.contains("sword") || lower.contains("sharp")) return new ItemStack(Items.IRON_SWORD);
        if (lower.contains("trap")) return new ItemStack(Blocks.TRIPWIRE_HOOK);
        if (lower.contains("forge")) return new ItemStack(Blocks.FURNACE);
        if (lower.contains("armor") || lower.contains("armour")) return new ItemStack(Items.IRON_CHESTPLATE);
        return new ItemStack(Items.DIAMOND);
    }

}
