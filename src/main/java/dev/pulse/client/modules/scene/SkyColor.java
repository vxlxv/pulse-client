package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Tints the sky. Night, rain and caves stay as dark as they are. */
public final class SkyColor extends Module {
    private static SkyColor instance;

    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the strength", 0xC08B5CFF));
    private final BooleanSetting horizon = add(new BooleanSetting("horizon", "Horizon", "Also tint the haze in the distance", true));

    public SkyColor() {
        super("sky_color", "Sky Color", "Gives the sky a colour of your choice", Category.VISUAL, "palette");
        instance = this;
    }

    /** One channel of the tinted colour, as bright as the original. */
    static double tint(double original, double brightness, int channel, double strength) {
        return original + (brightness * channel / 255 - original) * strength;
    }

    public static Vec3 sky(Vec3 original) {
        if (instance == null || !instance.isEnabled()) return original;
        return instance.apply(original.xCoord, original.yCoord, original.zCoord);
    }

    private Vec3 apply(double red, double green, double blue) {
        int argb = color.argb();
        double strength = (argb >>> 24) / 255.0;
        double brightness = Math.max(red, Math.max(green, blue));
        return new Vec3(tint(red, brightness, argb >> 16 & 255, strength), tint(green, brightness, argb >> 8 & 255, strength), tint(blue, brightness, argb & 255, strength));
    }

    @SubscribeEvent public void onFog(EntityViewRenderEvent.FogColors event) {
        if (!horizon.on() || event.entity.worldObj.provider.getDimensionId() != 0 || event.block.getMaterial().isLiquid()) return;
        Vec3 tinted = apply(event.red, event.green, event.blue);
        event.red = (float) tinted.xCoord;
        event.green = (float) tinted.yCoord;
        event.blue = (float) tinted.zCoord;
    }
}
