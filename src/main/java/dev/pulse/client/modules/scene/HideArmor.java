package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public final class HideArmor extends Module {
    private static HideArmor instance;

    private final BooleanSetting own = add(new BooleanSetting("own", "Your armour", "", true));
    private final BooleanSetting others = add(new BooleanSetting("others", "Armour of others", "Players and mobs", false));
    private final BooleanSetting helmet = add(new BooleanSetting("helmet", "Helmet", "", true));
    private final BooleanSetting chestplate = add(new BooleanSetting("chestplate", "Chestplate", "", true));
    private final BooleanSetting leggings = add(new BooleanSetting("leggings", "Leggings", "", true));
    private final BooleanSetting boots = add(new BooleanSetting("boots", "Boots", "", true));

    public HideArmor() {
        super("hide_armor", "Hide Armor", "Shows skins without the armour worn over them", Category.VISUAL, "shield-off");
        instance = this;
    }

    /** @param slot 1 boots to 4 helmet */
    public static boolean hides(Entity wearer, int slot) {
        if (instance == null || !instance.isEnabled()) return false;
        if (!(wearer == Minecraft.getMinecraft().thePlayer ? instance.own : instance.others).on()) return false;
        BooleanSetting[] pieces = {instance.boots, instance.leggings, instance.chestplate, instance.helmet};
        return pieces[slot - 1].on();
    }
}
