package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EntityCounter extends TextHudModule {
    private final BooleanSetting breakdown = add(new BooleanSetting("breakdown", "By type", "Count players, mobs and items separately", false));
    private int ticks;
    private int total, players, mobs, items;

    public EntityCounter() {
        super("entity_counter", "Entity Counter", "How many entities the server has loaded around you", Category.PERFORMANCE, "users-round", 2, 0, -4, 44);
    }

    @Override protected void onEnable() { ticks = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null || ticks++ % 10 != 0) return;
        total = players = mobs = items = 0;
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity == mc.thePlayer) continue;
            total++;
            if (entity instanceof EntityPlayer) players++;
            else if (entity instanceof EntityLiving) mobs++;
            else if (entity instanceof EntityItem) items++;
        }
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.theWorld == null && !preview) return Collections.emptyList();
        List<Line> lines = new ArrayList<>(4);
        lines.add(new Line("ENTITIES", String.valueOf(total)));
        if (breakdown.on()) {
            lines.add(new Line("PLAYERS", String.valueOf(players)));
            lines.add(new Line("MOBS", String.valueOf(mobs)));
            lines.add(new Line("ITEMS", String.valueOf(items)));
        }
        return lines;
    }
}
