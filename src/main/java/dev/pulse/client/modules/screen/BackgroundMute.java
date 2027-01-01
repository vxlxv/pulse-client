package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

public final class BackgroundMute extends Module {
    private final NumberSetting volume = add(new NumberSetting("volume", "Volume in the background", "Share of your normal volume", 0, 0, 90, 5, "%"));

    private boolean lowered;

    public BackgroundMute() {
        super("background_mute", "Background Mute", "Lowers the sound while you use another window", Category.UTILITY, "volume-x");
    }

    @Override protected void onDisable() {
        if (lowered) apply(1);
        lowered = false;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        boolean background = !Display.isActive();
        // Repeated while in the background, because the game sets the volume itself when it fades music.
        if (background) apply(volume.asFloat() / 100);
        else if (lowered) apply(1);
        lowered = background;
    }

    /** The volume in the options stays as it is. */
    private static void apply(float share) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getSoundHandler().setSoundLevel(SoundCategory.MASTER, mc.gameSettings.getSoundLevel(SoundCategory.MASTER) * share);
    }
}
