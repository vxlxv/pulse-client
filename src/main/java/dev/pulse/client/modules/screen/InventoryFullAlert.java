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

public final class InventoryFullAlert extends Module {
    private final NumberSetting free = add(new NumberSetting("free", "Warn at", "Free slots that are left", 0, 0, 9, 1, " free"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Alarm alarm = new Alarm();

    public InventoryFullAlert() {
        super("inventory_full_alert", "Inventory Full Alert", "Tells you when your inventory has no room left", Category.PLAYER, "package-x");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        int empty = 0;
        for (ItemStack stack : mc.thePlayer.inventory.mainInventory) if (stack == null) empty++;
        if (!alarm.update(empty <= free.asInt())) return;
        PulseClient.notifications().info("package-x", empty == 0 ? "Inventory full" : "Inventory almost full", empty == 0 ? "New items stay on the ground" : empty == 1 ? "1 slot is free" : empty + " slots are free");
        if (sound.on()) mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("note.bass"), 1));
    }
}
