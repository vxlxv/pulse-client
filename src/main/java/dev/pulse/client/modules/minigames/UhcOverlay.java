package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

final class UhcOverlay extends TextHudModule {
    private final GameTracker tracker;

    UhcOverlay(GameTracker tracker) {
        super("uhc_overlay", "UHC Overlay", "Shows UHC players, own kills, border distance, height and healing items", Category.MINIGAMES, "heart-pulse", 1, 0, 152.5, 105);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        if (preview) {
            lines.add(new Line("Players", "24"));
            lines.add(new Line("Kills", "3"));
            lines.add(new Line("Border", "284 m"));
            lines.add(new Line("Height", "64"));
            lines.add(new Line("Golden apples", "8"));
            lines.add(new Line("Heads", "2"));
            return lines;
        }
        if (!"UHC".equals(tracker.mode()) || mc.thePlayer == null || mc.theWorld == null) return lines;
        int players = tracker.playersLeft();
        double distance = mc.theWorld.getWorldBorder().getClosestDistance(mc.thePlayer);
        int apples = 0;
        int heads = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) {
            if (stack == null) continue;
            String name = Item.itemRegistry.getNameForObject(stack.getItem()).toString();
            if (name.endsWith("golden_apple")) apples += stack.stackSize;
            if (name.endsWith("skull")) heads += stack.stackSize;
        }
        lines.add(new Line("Players", String.valueOf(players)));
        lines.add(new Line("Kills", String.valueOf(tracker.ownKills())));
        lines.add(new Line("Border", mc.theWorld.getWorldBorder().getDiameter() > UhcBorder.NONE ? "none" : Math.round(distance) + " m"));
        lines.add(new Line("Height", String.valueOf((int) mc.thePlayer.posY)));
        lines.add(new Line("Golden apples", String.valueOf(apples)));
        lines.add(new Line("Heads", String.valueOf(heads)));
        return lines;
    }

    @Override public float width(boolean preview) { return 145; }
}
