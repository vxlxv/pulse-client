package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.RarityColors;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ItemLabels extends Module {
    private static final int LIMIT = 40;

    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 12, 4, 32, 2, " blocks"));
    private final NumberSetting size = add(new NumberSetting("size", "Text size", "", 1, 0.5, 2, 0.1, "x"));
    private final BooleanSetting rarity = add(new BooleanSetting("rarity", "Colour by rarity", "", true));

    public ItemLabels() {
        super("item_labels", "Item Labels", "Name and amount above dropped items near you, never through walls", Category.VISUAL, "tag");
    }

    static String text(String name, int count) { return count > 1 ? name + " x" + count : name; }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        int shown = 0;
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityItem) || entity.getDistanceToEntity(mc.thePlayer) > distance.get()) continue;
            ItemStack stack = ((EntityItem) entity).getEntityItem();
            if (stack == null) continue;
            String text = text(stack.getDisplayName(), stack.stackSize);
            double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.partialTicks;
            double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.partialTicks;
            double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.partialTicks;
            WorldShapes.text(text, x, y + 0.75, z, rarity.on() ? RarityColors.color(stack) : 0xFFFFFFFF, 0.55f * size.asFloat());
            if (++shown == LIMIT) return;
        }
    }
}
