package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;


/** Puts on better armour with the same clicks a player would make, one at a time. */
public final class AutoArmor extends Module {
    private static final int FIRST_ARMOR_SLOT = 5;
    private static final int FIRST_ITEM_SLOT = 9;
    private static final int FIRST_HOTBAR_SLOT = 36;
    private static final int END = 45;
    private static final int CLICK = 0;
    private static final int SHIFT_CLICK = 1;
    private static final int HOTBAR_KEY = 2;

    private final NumberSetting delay = add(new NumberSetting("delay", "Delay", "Time between two clicks", 250, 100, 2000, 50, " ms"));
    private final BooleanSetting onlyOpen = add(new BooleanSetting("onlyOpen", "Only while inventory is open", "", true));
    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Many servers forbid automatic inventory actions. Check the rules first", false));

    /** Remaining clicks of a swap that has started: slot, button, mode. */
    private final Deque<int[]> pending = new ArrayDeque<>();
    private long nextClick;

    public AutoArmor() {
        super("auto_armor", "Auto Armor", "Puts on better armour from your inventory", Category.UTILITY, "shield-plus");
    }

    @Override protected void onDisable() { pending.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!mayAct(mc)) {
            pending.clear();
            return;
        }
        if (System.currentTimeMillis() < nextClick) return;
        if (pending.isEmpty()) plan(mc);
        int[] click = pending.poll();
        if (click == null) return;
        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, click[0], click[1], click[2], mc.thePlayer);
        nextClick = System.currentTimeMillis() + delay.asInt();
    }

    private boolean mayAct(Minecraft mc) {
        if (mc.thePlayer == null || !mc.thePlayer.isEntityAlive() || mc.playerController.isInCreativeMode() || mc.playerController.isSpectator()) return false;
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) return false;
        if (mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer || mc.thePlayer.inventory.getItemStack() != null) return false;
        return mc.currentScreen instanceof GuiInventory || mc.currentScreen == null && !onlyOpen.on();
    }

    private void plan(Minecraft mc) {
        Container container = mc.thePlayer.inventoryContainer;
        for (int type = 0; type < 4; type++) {
            int armorSlot = FIRST_ARMOR_SLOT + type;
            ItemStack worn = container.getSlot(armorSlot).getStack();
            // A pumpkin or head is worn on purpose.
            if (worn != null && !(worn.getItem() instanceof ItemArmor)) continue;
            int best = -1;
            ArmorRating bestRating = worn == null ? null : rate(worn);
            for (int slot = FIRST_ITEM_SLOT; slot < END; slot++) {
                ItemStack stack = container.getSlot(slot).getStack();
                if (stack == null || !(stack.getItem() instanceof ItemArmor) || ((ItemArmor) stack.getItem()).armorType != type) continue;
                ArmorRating rating = rate(stack);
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
                int key = mc.thePlayer.inventory.currentItem == 8 ? 7 : 8;
                pending.add(new int[] {best, key, HOTBAR_KEY});
                pending.add(new int[] {armorSlot, key, HOTBAR_KEY});
                pending.add(new int[] {best, key, HOTBAR_KEY});
            }
            return;
        }
    }

    private static ArmorRating rate(ItemStack stack) {
        int protection = 0;
        int others = 0;
        Map<Integer, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
        for (Map.Entry<Integer, Integer> entry : enchantments.entrySet()) {
            if (entry.getKey() == Enchantment.protection.effectId) protection = entry.getValue();
            else others += entry.getValue();
        }
        return new ArmorRating(((ItemArmor) stack.getItem()).damageReduceAmount, protection, others, stack.getMaxDamage() - stack.getItemDamage());
    }
}
