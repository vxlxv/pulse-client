package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class LowStackAlert extends Module {
    private final NumberSetting limit = add(new NumberSetting("limit", "Warn at", "Counts the whole inventory", 8, 1, 64, 1, " items"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private ItemStack watched;
    private int before;

    public LowStackAlert() {
        super("low_stack_alert", "Low Stack Alert", "Warns when the blocks or items in your hand run out", Category.PLAYER, "layers");
    }

    /** Only using something up counts, not picking up the first few. */
    static boolean runsOut(int before, int now, int limit) { return before > limit && now <= limit && now > 0; }

    @Override protected void onDisable() { watched = null; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || held.getMaxStackSize() == 1) {
            watched = null;
            return;
        }
        int now = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) if (stack != null && stack.isItemEqual(held)) now += stack.stackSize;
        boolean same = watched != null && watched.isItemEqual(held);
        boolean warn = same && runsOut(before, now, limit.asInt());
        watched = held.copy();
        before = now;
        if (!warn) return;
        PulseClient.notifications().info("layers", now + " left", held.getDisplayName());
        if (sound.on()) mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("note.bass"), 1.3f));
    }
}
