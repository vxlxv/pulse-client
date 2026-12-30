package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/** Only ever holds back the player's own key press; nothing is sent or changed. */
public final class DropProtection extends Module {
    private static final long WINDOW = 1000;
    private static DropProtection instance;

    private final BooleanSetting swords = add(new BooleanSetting("swords", "Swords", "", true));
    private final BooleanSetting tools = add(new BooleanSetting("tools", "Tools", "", true));
    private final BooleanSetting bows = add(new BooleanSetting("bows", "Bows and rods", "", true));
    private final BooleanSetting armor = add(new BooleanSetting("armor", "Armour", "", true));
    private final BooleanSetting enchanted = add(new BooleanSetting("enchanted", "Everything enchanted", "", true));

    private ItemStack pressedFor;
    private long pressedAt;

    public DropProtection() {
        super("drop_protection", "Drop Protection", "Valuable items in your hand are dropped only if you press the key twice", Category.PLAYER, "lock");
        instance = this;
    }

    /** @return true if this key press must not drop the item */
    public static boolean holdsBack(ItemStack held) { return instance != null && instance.isEnabled() && held != null && instance.guard(held, System.currentTimeMillis()); }

    private boolean guard(ItemStack held, long now) {
        if (!isProtected(held)) return false;
        boolean second = pressedFor == held && now - pressedAt < WINDOW;
        pressedFor = second ? null : held;
        pressedAt = now;
        if (!second) PulseClient.notifications().info("lock", "Not dropped", "Press the key again to drop " + held.getDisplayName());
        return !second;
    }

    private boolean isProtected(ItemStack stack) {
        Item item = stack.getItem();
        return swords.on() && item instanceof ItemSword || tools.on() && item instanceof ItemTool || armor.on() && item instanceof ItemArmor
                || bows.on() && (item instanceof ItemBow || item instanceof ItemFishingRod) || enchanted.on() && stack.isItemEnchanted();
    }
}
