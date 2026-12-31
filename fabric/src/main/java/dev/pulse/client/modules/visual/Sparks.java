package dev.pulse.client.modules.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** The particles that several modules offer. Only this player sees them. */
public final class Sparks {
    public static final String[] STYLES = {"Flames", "Hearts", "Notes", "Magic", "Snow", "Smoke", "Sparks"};

    private Sparks() { }

    public static void spawn(String style, double x, double y, double z, double dx, double dy, double dz) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        SimpleParticleType type;
        switch (style) {
            case "Hearts": type = ParticleTypes.HEART; break;
            case "Notes": type = ParticleTypes.NOTE; break;
            case "Magic": type = ParticleTypes.WITCH; break;
            case "Snow": type = ParticleTypes.SNOWFLAKE; break;
            case "Smoke": type = ParticleTypes.SMOKE; break;
            case "Sparks": type = ParticleTypes.FIREWORK; break;
            default: type = ParticleTypes.FLAME;
        }
        mc.level.addParticle(type, x, y, z, dx, dy, dz);
    }
}
