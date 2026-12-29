package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;


public final class AutoTool extends Module {
    private static final int NONE = -1;

    private final BooleanSetting switchBack = add(new BooleanSetting("switchBack", "Switch back", "Return to the previous slot after mining", true));
    private final BooleanSetting spareTools = add(new BooleanSetting("spareTools", "Protect worn tools", "Ignore tools that are about to break", true));
    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Some servers forbid automatic switching. Check the rules first", false));

    private int previous = NONE;
    private int chosen = NONE;

    public AutoTool() {
        super("auto_tool", "Auto Tool", "Selects the fastest hotbar tool for the block you are mining", Category.UTILITY, "pickaxe");
    }

    @Override protected void onDisable() { previous = chosen = NONE; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.playerController.isInCreativeMode() || PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            previous = chosen = NONE;
            return;
        }
        // The player picked another slot in the meantime: leave it alone.
        if (chosen != NONE && mc.thePlayer.inventory.currentItem != chosen) previous = chosen = NONE;
        MovingObjectPosition target = mc.objectMouseOver;
        boolean mining = mc.currentScreen == null && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.thePlayer.isUsingItem()
                && target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        if (!mining) {
            if (mc.gameSettings.keyBindAttack.isKeyDown()) return;
            if (previous != NONE && switchBack.on()) mc.thePlayer.inventory.currentItem = previous;
            previous = chosen = NONE;
            return;
        }
        int best = bestSlot(mc, mc.theWorld.getBlockState(target.getBlockPos()));
        if (best == mc.thePlayer.inventory.currentItem) return;
        if (previous == NONE) previous = mc.thePlayer.inventory.currentItem;
        mc.thePlayer.inventory.currentItem = chosen = best;
    }

    private int bestSlot(Minecraft mc, IBlockState state) {
        int best = mc.thePlayer.inventory.currentItem;
        float bestSpeed = speed(mc.thePlayer.inventory.getStackInSlot(best), state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = speed(mc.thePlayer.inventory.getStackInSlot(slot), state);
            if (speed <= bestSpeed) continue;
            best = slot;
            bestSpeed = speed;
        }
        return best;
    }

    /** Relative mining speed, following EntityPlayer.getBreakSpeed and ForgeHooks.blockStrength. */
    private float speed(ItemStack stack, IBlockState state) {
        Block block = state.getBlock();
        boolean worn = stack != null && stack.isItemStackDamageable() && stack.getMaxDamage() - stack.getItemDamage() <= 5;
        if (worn && spareTools.on()) return 0;
        float speed = stack == null ? 1 : stack.getItem().getDigSpeed(stack, state);
        int efficiency = stack == null ? 0 : EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, stack);
        if (speed > 1 && efficiency > 0) speed += efficiency * efficiency + 1;
        boolean harvests = block.getMaterial().isToolNotRequired() || stack != null && stack.canHarvestBlock(block);
        return harvests ? speed / 30 : speed / 100;
    }
}
