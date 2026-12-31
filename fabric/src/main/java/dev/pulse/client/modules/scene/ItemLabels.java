package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.RarityColors;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ItemLabels extends Module {
    private static final int LIMIT = 40;

    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 12, 4, 32, 2, " blocks"));
    private final NumberSetting size = add(new NumberSetting("size", "Text size", "", 1, 0.5, 2, 0.1, "x"));
    private final BooleanSetting rarity = add(new BooleanSetting("rarity", "Colour by rarity", "", true));

    public ItemLabels() {
        super("item_labels", "Item Labels", "Name and amount above dropped items near you, never through walls", Category.VISUAL, "tag");
    }

    static String text(String name, int count) { return count > 1 ? name + " x" + count : name; }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int shown = 0;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof ItemEntity item) || entity.distanceTo(mc.player) > distance.get()) continue;
            ItemStack stack = item.getItem();
            if (stack.isEmpty()) continue;
            String text = text(stack.getHoverName().getString(), stack.getCount());
            Vec3 at = WorldShapes.position(entity, event.partialTicks);
            WorldShapes.text(text, at.x, at.y + 0.75, at.z, rarity.on() ? RarityColors.color(stack) : 0xFFFFFFFF, 0.55f * size.asFloat());
            if (++shown == LIMIT) return;
        }
    }
}
