package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class ArmorAlert extends Module {
    private final NumberSetting threshold = add(new NumberSetting("threshold", "Warn below", "Durability that is left", 15, 1, 50, 1, "%"));
    private final BooleanSetting held = add(new BooleanSetting("held", "Held item", "Also watch the tool or weapon in your hand", true));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Alarm[] alarms = {new Alarm(), new Alarm(), new Alarm(), new Alarm(), new Alarm()};

    public ArmorAlert() {
        super("armor_alert", "Armor Alert", "Warns you before armour or the item in your hand breaks", Category.PLAYER, "shield-alert");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        for (int i = 0; i < alarms.length; i++) {
            ItemStack stack = i < 4 ? mc.thePlayer.inventory.armorInventory[i] : held.on() ? mc.thePlayer.getHeldItem() : null;
            boolean low = stack != null && stack.isItemStackDamageable() && ItemIcons.condition(stack) * 100 < threshold.get();
            if (!alarms[i].update(low)) continue;
            PulseClient.notifications().error(stack.getDisplayName(), stack.getMaxDamage() - stack.getItemDamage() + " uses left");
            if (sound.on()) mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("random.anvil_land"), 1.6f));
        }
    }
}
