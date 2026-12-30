package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public final class BlockCounter extends HudModule {
    private final NumberSetting low = add(new NumberSetting("low", "Warn below", "Colours the number", 16, 0, 64, 1, " blocks"));

    public BlockCounter() {
        super("block_counter", "Block Counter", "Next to the crosshair: how many blocks of the kind in your hand you have left", Category.HUD, "blocks", 1, 1, 34, 0);
    }

    private static ItemStack held() {
        ItemStack stack = mc.thePlayer == null ? null : mc.thePlayer.getHeldItem();
        return stack != null && stack.getItem() instanceof ItemBlock ? stack : null;
    }

    private static int count(ItemStack held) {
        int total = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) if (stack != null && stack.isItemEqual(held)) total += stack.stackSize;
        return total;
    }

    private static String label(boolean preview) {
        ItemStack held = held();
        return held == null ? preview ? "64" : "" : String.valueOf(count(held));
    }

    @Override public boolean hasContent() { return held() != null; }
    @Override public float width(boolean preview) { return 24 + textWidth(label(preview)); }
    @Override public float height(boolean preview) { return 18; }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack held = held();
        ItemIcons.draw(held == null ? new ItemStack(Blocks.wool) : held, 1, 1);
        String label = label(preview);
        text(label, 20, 4, held != null && count(held) < low.asInt() ? Theme.DANGER : textColor.argb());
    }
}
