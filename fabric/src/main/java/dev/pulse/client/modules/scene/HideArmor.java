package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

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

    /** Takes the hidden pieces out of what is about to be drawn. Elytra stay. */
    public static void apply(Entity wearer, HumanoidRenderState state) {
        if (instance == null || !instance.isEnabled() || !(wearer == Minecraft.getInstance().player ? instance.own : instance.others).on()) return;
        if (instance.helmet.on()) state.headEquipment = ItemStack.EMPTY;
        if (instance.chestplate.on() && !state.chestEquipment.has(DataComponents.GLIDER)) state.chestEquipment = ItemStack.EMPTY;
        if (instance.leggings.on()) state.legsEquipment = ItemStack.EMPTY;
        if (instance.boots.on()) state.feetEquipment = ItemStack.EMPTY;
    }
}
