package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public final class InventoryFullAlert extends Module {
    private final NumberSetting free = add(new NumberSetting("free", "Warn at", "Free slots that are left", 0, 0, 9, 1, " free"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Alarm alarm = new Alarm();

    public InventoryFullAlert() {
        super("inventory_full_alert", "Inventory Full Alert", "Tells you when your inventory has no room left", Category.PLAYER, "package-x");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        int empty = 0;
        for (ItemStack stack : Stacks.inventory()) if (stack == null) empty++;
        if (!alarm.update(empty <= free.asInt())) return;
        PulseClient.notifications().info("package-x", empty == 0 ? "Inventory full" : "Inventory almost full", empty == 0 ? "New items stay on the ground" : empty == 1 ? "1 slot is free" : empty + " slots are free");
        if (sound.on()) Sounds.play(SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 1);
    }
}
