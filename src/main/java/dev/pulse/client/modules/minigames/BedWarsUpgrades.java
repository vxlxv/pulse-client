package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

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
            drawRow("Team", "Sharpness", new ItemStack(Items.iron_sword), 5, 18);
            drawRow("Trap", "Alarm Trap", new ItemStack(Blocks.tripwire_hook), 39, 18);
            drawRow("Team", "Forge", new ItemStack(Blocks.furnace), 5, 38);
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
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 1, y - 1, 0);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(icon, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableDepth();
        GlStateManager.popMatrix();
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(upgrade, 5.8f, 25), x + 15, y + 1, 5.8f, Theme.TEXT_MUTED);
    }

    private static ItemStack icon(String upgrade) {
        String lower = upgrade.toLowerCase(Locale.ROOT);
        if (lower.contains("sword") || lower.contains("sharp")) return new ItemStack(Items.iron_sword);
        if (lower.contains("trap")) return new ItemStack(Blocks.tripwire_hook);
        if (lower.contains("forge")) return new ItemStack(Blocks.furnace);
        if (lower.contains("armor") || lower.contains("armour")) return new ItemStack(Items.iron_chestplate);
        return new ItemStack(Items.diamond);
    }

}
