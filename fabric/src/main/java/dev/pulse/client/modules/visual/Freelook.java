package dev.pulse.client.modules.visual;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Turns only the camera. The player, and everything sent to the server, keeps facing the same way. */
public final class Freelook extends Module {
    private static Freelook instance;

    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Some servers forbid looking around freely. Check the rules first", false));
    private final BooleanSetting invert = add(new BooleanSetting("invert", "Invert up and down", "", false));

    private boolean active;
    private CameraType previousView;
    private float yaw;
    private float pitch;

    public Freelook() {
        super("freelook", "Freelook", "Hold the key to look around yourself without turning", Category.VISUAL, "rotate-3d", Keyboard.KEY_LMENU);
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"perspective", "360"}; }

    @Override public void onBindPressed() {
        Minecraft mc = Minecraft.getInstance();
        if (!isEnabled() || active || mc.player == null || mc.getCameraEntity() != mc.player) return;
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            PulseClient.notifications().info("rotate-3d", "Freelook", "Off in multiplayer. You can allow it in its settings");
            return;
        }
        active = true;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        previousView = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }

    @Override public void onBindReleased() {
        if (!active) return;
        active = false;
        Minecraft.getInstance().options.setCameraType(previousView);
    }

    @Override protected void onDisable() { onBindReleased(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (active && (mc.player == null || mc.screen != null)) onBindReleased();
    }

    /** Takes over a mouse movement. Returns false when the player should turn as usual. */
    public static boolean turn(float dx, float dy) {
        if (instance == null || !instance.active) return false;
        instance.yaw += dx * 0.15f;
        instance.pitch = Mth.clamp(instance.pitch + dy * (instance.invert.on() ? 0.15f : -0.15f), -90, 90);
        return true;
    }

    /** Direction of the camera; the player itself is never turned. */
    public static float yaw(float player) { return instance != null && instance.active ? instance.yaw : player; }

    public static float pitch(float player) { return instance != null && instance.active ? instance.pitch : player; }
}
