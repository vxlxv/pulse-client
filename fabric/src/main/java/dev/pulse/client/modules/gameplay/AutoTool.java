package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Enchants;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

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
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode.getPlayerMode().isCreative() || PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            previous = chosen = NONE;
            return;
        }
        // The player picked another slot in the meantime: leave it alone.
        if (chosen != NONE && Stacks.selected() != chosen) previous = chosen = NONE;
        HitResult target = mc.hitResult;
        boolean mining = mc.screen == null && mc.options.keyAttack.isDown() && !mc.player.isUsingItem()
                && target != null && target.getType() == HitResult.Type.BLOCK;
        if (!mining) {
            if (mc.options.keyAttack.isDown()) return;
            if (previous != NONE && switchBack.on()) mc.player.getInventory().setSelectedSlot(previous);
            previous = chosen = NONE;
            return;
        }
        int best = bestSlot(mc.level.getBlockState(((BlockHitResult) target).getBlockPos()));
        if (best == Stacks.selected()) return;
        if (previous == NONE) previous = Stacks.selected();
        chosen = best;
        mc.player.getInventory().setSelectedSlot(best);
    }

    private int bestSlot(BlockState state) {
        int best = Stacks.selected();
        float bestSpeed = speed(Stacks.slot(best), state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = speed(Stacks.slot(slot), state);
            if (speed <= bestSpeed) continue;
            best = slot;
            bestSpeed = speed;
        }
        return best;
    }

    /** Relative mining speed, following Player.getDestroySpeed and BlockBehaviour.getDestroyProgress. */
    private float speed(ItemStack stack, BlockState state) {
        boolean worn = stack != null && stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() <= 5;
        if (worn && spareTools.on()) return 0;
        float speed = stack == null ? 1 : stack.getDestroySpeed(state);
        int efficiency = stack == null ? 0 : Enchants.level(stack, Enchantments.EFFICIENCY);
        if (speed > 1 && efficiency > 0) speed += efficiency * efficiency + 1;
        boolean harvests = !state.requiresCorrectToolForDrops() || stack != null && stack.isCorrectToolForDrops(state);
        return harvests ? speed / 30 : speed / 100;
    }
}
