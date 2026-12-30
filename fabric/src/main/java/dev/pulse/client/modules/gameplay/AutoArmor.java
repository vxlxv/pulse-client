package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Armor;
import dev.pulse.client.service.Enchants;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayDeque;
import java.util.Deque;

/** Puts on better armour with the same clicks a player would make, one at a time. */
public final class AutoArmor extends Module {
    private static final int FIRST_ARMOR_SLOT = 5;
    private static final int FIRST_ITEM_SLOT = 9;
    private static final int FIRST_HOTBAR_SLOT = 36;
    private static final int END = 45;
    private static final int CLICK = 0;
    private static final EquipmentSlot[] PLACES = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final int SHIFT_CLICK = ClickType.QUICK_MOVE.ordinal();
    private static final int HOTBAR_KEY = ClickType.SWAP.ordinal();

    private final NumberSetting delay = add(new NumberSetting("delay", "Delay", "Time between two clicks", 250, 100, 2000, 50, " ms"));
    private final BooleanSetting onlyOpen = add(new BooleanSetting("onlyOpen", "Only while inventory is open", "", true));
    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Many servers forbid automatic inventory actions. Check the rules first", false));

    /** Remaining clicks of a swap that has started: slot, button, kind of click. */
    private final Deque<int[]> pending = new ArrayDeque<>();
    private long nextClick;

    public AutoArmor() {
        super("auto_armor", "Auto Armor", "Puts on better armour from your inventory", Category.UTILITY, "shield-plus");
    }

    @Override protected void onDisable() { pending.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!mayAct(mc)) {
            pending.clear();
            return;
        }
        if (System.currentTimeMillis() < nextClick) return;
        if (pending.isEmpty()) plan(mc);
        int[] click = pending.poll();
        if (click == null) return;
        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, click[0], click[1], ClickType.values()[click[2]], mc.player);
        nextClick = System.currentTimeMillis() + delay.asInt();
    }

    private boolean mayAct(Minecraft mc) {
        if (mc.player == null || !mc.player.isAlive() || mc.gameMode.getPlayerMode().isCreative() || mc.player.isSpectator()) return false;
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) return false;
        if (mc.player.containerMenu != mc.player.inventoryMenu || !mc.player.inventoryMenu.getCarried().isEmpty()) return false;
        return mc.screen instanceof InventoryScreen || mc.screen == null && !onlyOpen.on();
    }

    private void plan(Minecraft mc) {
        AbstractContainerMenu container = mc.player.inventoryMenu;
        for (int type = 0; type < 4; type++) {
            int armorSlot = FIRST_ARMOR_SLOT + type;
            EquipmentSlot place = PLACES[type];
            ItemStack worn = Stacks.orNull(container.getSlot(armorSlot).getItem());
            // A pumpkin, head or elytra is worn on purpose.
            if (worn != null && Armor.slot(worn) == null) continue;
            int best = -1;
            ArmorRating bestRating = worn == null ? null : rate(worn, place);
            for (int slot = FIRST_ITEM_SLOT; slot < END; slot++) {
                ItemStack stack = Stacks.orNull(container.getSlot(slot).getItem());
                if (stack == null || Armor.slot(stack) != place) continue;
                ArmorRating rating = rate(stack, place);
                if (!rating.isBetterThan(bestRating)) continue;
                best = slot;
                bestRating = rating;
            }
            if (best < 0) continue;
            if (worn == null) {
                pending.add(new int[] {best, CLICK, SHIFT_CLICK});
            } else if (best >= FIRST_HOTBAR_SLOT) {
                pending.add(new int[] {armorSlot, best - FIRST_HOTBAR_SLOT, HOTBAR_KEY});
            } else {
                // Number keys swap directly, so nothing is ever held by the cursor. The third click restores the hotbar.
                int key = Stacks.selected() == 8 ? 7 : 8;
                pending.add(new int[] {best, key, HOTBAR_KEY});
                pending.add(new int[] {armorSlot, key, HOTBAR_KEY});
                pending.add(new int[] {best, key, HOTBAR_KEY});
            }
            return;
        }
    }

    private static ArmorRating rate(ItemStack stack, EquipmentSlot place) {
        int protection = Enchants.level(stack, Enchantments.PROTECTION);
        return new ArmorRating(Armor.points(stack, place), Armor.toughness(stack, place), protection, Enchants.total(stack) - protection,
                stack.isDamageableItem() ? stack.getMaxDamage() - stack.getDamageValue() : Integer.MAX_VALUE);
    }
}
