package dev.pulse.client.modules.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumParticleTypes;

/** The particles that several modules offer. Only this player sees them. */
public final class Sparks {
    public static final String[] STYLES = {"Flames", "Hearts", "Notes", "Magic", "Snow", "Smoke", "Sparks"};

    private Sparks() { }

    public static void spawn(String style, double x, double y, double z, double dx, double dy, double dz) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        EnumParticleTypes type;
        switch (style) {
            case "Hearts": type = EnumParticleTypes.HEART; break;
            case "Notes": type = EnumParticleTypes.NOTE; break;
            case "Magic": type = EnumParticleTypes.SPELL_WITCH; break;
            case "Snow": type = EnumParticleTypes.SNOWBALL; break;
            case "Smoke": type = EnumParticleTypes.SMOKE_NORMAL; break;
            case "Sparks": type = EnumParticleTypes.FIREWORKS_SPARK; break;
            default: type = EnumParticleTypes.FLAME;
        }
        mc.theWorld.spawnParticle(type, x, y, z, dx, dy, dz);
    }
}
