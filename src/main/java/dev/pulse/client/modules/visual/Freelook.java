package dev.pulse.client.modules.visual;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/** Turns only the camera. The player, and everything sent to the server, keeps facing the same way. */
public final class Freelook extends Module {
    private static Freelook instance;

    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Some servers forbid looking around freely. Check the rules first", false));
    private final BooleanSetting invert = add(new BooleanSetting("invert", "Invert up and down", "", false));

    private boolean active;
    private boolean swapped;
    private int previousView;
    private float yaw;
    private float pitch;
    private float realYaw;
    private float realPitch;
    private float realPrevYaw;
    private float realPrevPitch;

    public Freelook() {
        super("freelook", "Freelook", "Hold the key to look around yourself without turning", Category.VISUAL, "rotate-3d", Keyboard.KEY_LMENU);
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"perspective", "360"}; }

    @Override public void onBindPressed() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!isEnabled() || active || mc.thePlayer == null || mc.getRenderViewEntity() != mc.thePlayer) return;
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            PulseClient.notifications().info("rotate-3d", "Freelook", "Off in multiplayer. You can allow it in its settings");
            return;
        }
        active = true;
        yaw = mc.thePlayer.rotationYaw;
        pitch = mc.thePlayer.rotationPitch;
        previousView = mc.gameSettings.thirdPersonView;
        mc.gameSettings.thirdPersonView = 1;
    }

    @Override public void onBindReleased() {
        if (!active) return;
        active = false;
        Minecraft.getMinecraft().gameSettings.thirdPersonView = previousView;
    }

    @Override protected void onDisable() { onBindReleased(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (active && (mc.thePlayer == null || mc.currentScreen != null)) onBindReleased();
    }

    /** Takes over a mouse movement. Returns false when the player should turn as usual. */
    public static boolean turn(float dx, float dy) {
        if (instance == null || !instance.active) return false;
        instance.yaw += dx * 0.15f;
        instance.pitch = MathHelper.clamp_float(instance.pitch + dy * (instance.invert.on() ? 0.15f : -0.15f), -90, 90);
        return true;
    }

    /** Gives the player the camera's angles while the world is drawn. */
    public static void beginWorld() { if (instance != null && instance.active) instance.swap(); }

    public static void endWorld() { if (instance != null && instance.swapped) instance.restore(); }

    private void swap() {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        realYaw = player.rotationYaw;
        realPitch = player.rotationPitch;
        realPrevYaw = player.prevRotationYaw;
        realPrevPitch = player.prevRotationPitch;
        player.rotationYaw = player.prevRotationYaw = yaw;
        player.rotationPitch = player.prevRotationPitch = pitch;
        swapped = true;
    }

    private void restore() {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        player.rotationYaw = realYaw;
        player.rotationPitch = realPitch;
        player.prevRotationYaw = realPrevYaw;
        player.prevRotationPitch = realPrevPitch;
        swapped = false;
    }

    /** The own model still has to show where the player really looks. */
    @SubscribeEvent(priority = EventPriority.HIGHEST) public void onPlayer(RenderPlayerEvent.Pre event) {
        if (swapped && event.entityPlayer == Minecraft.getMinecraft().thePlayer) restore();
    }

    @SubscribeEvent public void onPlayerDone(RenderPlayerEvent.Post event) {
        if (active && !swapped && event.entityPlayer == Minecraft.getMinecraft().thePlayer) swap();
    }
}
