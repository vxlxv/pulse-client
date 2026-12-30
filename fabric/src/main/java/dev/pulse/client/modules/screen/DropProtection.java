package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Armor;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;

/** Only ever holds back the player's own key press; nothing is sent or changed. */
public final class DropProtection extends Module {
    private static final long WINDOW = 1000;
    private static DropProtection instance;

    private final BooleanSetting swords = add(new BooleanSetting("swords", "Weapons", "Swords, spears, tridents and maces", true));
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
        if (!second) PulseClient.notifications().info("lock", "Not dropped", "Press the key again to drop " + held.getHoverName().getString());
        return !second;
    }

    private boolean isProtected(ItemStack stack) {
        return swords.on() && (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SPEARS) || stack.is(Items.TRIDENT) || stack.is(Items.MACE))
                || tools.on() && (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES))
                || armor.on() && (Armor.slot(stack) != null || stack.is(Items.ELYTRA) || stack.is(Items.SHIELD))
                || bows.on() && (stack.getItem() instanceof ProjectileWeaponItem || stack.is(Items.FISHING_ROD)) || enchanted.on() && stack.isEnchanted();
    }
}
