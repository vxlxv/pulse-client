package dev.pulse.client.modules.combat;

import dev.pulse.client.module.ModuleManager;
import net.minecraftforge.common.MinecraftForge;

public final class CombatModules {
    private CombatModules() { }

    public static void register(ModuleManager modules) {
        HitTracker hits = new HitTracker();
        MinecraftForge.EVENT_BUS.register(hits);
        ReachDisplay reach = new ReachDisplay();
        ComboCounter combo = new ComboCounter();
        HitSound sound = new HitSound();
        HitMarker marker = new HitMarker();
        modules.register(reach);
        modules.register(combo);
        modules.register(sound);
        modules.register(marker);
        hits.add(reach);
        hits.add(combo);
        hits.add(sound);
        hits.add(marker);
        modules.register(new HitColor());
        modules.register(new BowCharge());
        modules.register(new RodIndicator());
        modules.register(new ProjectileTrails());
    }
}
