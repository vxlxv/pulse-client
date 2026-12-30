package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HeldItemDurability extends HudModule {
    private final ModeSetting display = add(new ModeSetting("display", "Display", "", "Remaining / total", "Remaining", "Percent"));
    private final BooleanSetting bar = add(new BooleanSetting("bar", "Bar", "Show a durability bar", true));

    private static final ItemStack SAMPLE = Stacks.worn(Items.DIAMOND_SWORD, 0.2f);

    public HeldItemDurability() {
        super("held_durability", "Held Item Durability", "How much is left of the tool or weapon in your hand", Category.HUD, "hammer", 1, 2, 0, -64);
    }

    private static ItemStack stack(boolean preview) {
        ItemStack held = mc.player == null ? null : Stacks.held(mc.player);
        return held != null && held.isDamageableItem() ? held : preview ? SAMPLE : null;
    }

    @Override public boolean hasContent() { return stack(false) != null; }

    private String label(ItemStack stack) {
        int left = stack.getMaxDamage() - stack.getDamageValue();
        return display.is("Percent") ? Math.round(ItemIcons.condition(stack) * 100) + "%" : display.is("Remaining") ? String.valueOf(left) : left + " / " + stack.getMaxDamage();
    }

    @Override public float width(boolean preview) { return 28 + textWidth(label(stack(preview))); }
    @Override public float height(boolean preview) { return 22; }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack stack = stack(preview);
        String label = label(stack);
        ItemIcons.draw(stack, 3, 3);
        text(label, 23, bar.on() ? 3.5f : 5.5f, textColor.argb());
        if (bar.on()) ItemIcons.bar(23, 16, textWidth(label), ItemIcons.condition(stack));
    }
}
