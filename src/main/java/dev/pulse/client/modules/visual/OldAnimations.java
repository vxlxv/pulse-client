package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Brings back how Minecraft 1.7 looked. Attacks, blocking and timing stay those of 1.8. */
public final class OldAnimations extends Module {
    private static final float SNEAK_SPEED = 12;
    private static OldAnimations instance;

    private final BooleanSetting blockHit = add(new BooleanSetting("blockHit", "Block hitting", "Shows the swing while blocking, eating or drawing a bow", true));
    private final BooleanSetting redArmor = add(new BooleanSetting("redArmor", "Red armour", "Armour takes on the hurt colour too", true));
    private final BooleanSetting smoothSneak = add(new BooleanSetting("smoothSneak", "Smooth sneaking", "The camera glides down instead of jumping", true));

    private float eyeHeight;
    private long lastFrame;

    public OldAnimations() {
        super("old_animations", "1.7 Animations", "Brings back the look of 1.7: block hitting, red armour and smooth sneaking", Category.VISUAL, "sword");
        instance = this;
    }

    @Override protected void onEnable() { eyeHeight = 0; }

    private static OldAnimations active() { return instance != null && instance.isEnabled() ? instance : null; }

    public static boolean redArmor() { return active() != null && instance.redArmor.on(); }

    /** @param vanilla progress the game wants to show, 0 while an item is in use */
    public static float swing(float vanilla, float partialTicks) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        return active() != null && instance.blockHit.on() && player.isUsingItem() ? player.getSwingProgress(partialTicks) : vanilla;
    }

    public static float eyeHeight(Entity entity, float vanilla) {
        if (active() == null || !instance.smoothSneak.on() || entity != Minecraft.getMinecraft().thePlayer) return vanilla;
        long now = System.nanoTime();
        float seconds = Math.min(0.1f, (now - instance.lastFrame) / 1.0e9f);
        instance.lastFrame = now;
        float current = instance.eyeHeight;
        instance.eyeHeight = current == 0 ? vanilla : current + (vanilla - current) * Math.min(1, seconds * SNEAK_SPEED);
        return instance.eyeHeight;
    }

    /** 1.8 no longer swings at blocks while using an item. This moves the arm on screen only and sends nothing. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        if (event.phase != TickEvent.Phase.START || player == null || mc.currentScreen != null || !blockHit.on() || !player.isUsingItem()) return;
        MovingObjectPosition look = mc.objectMouseOver;
        boolean atBlock = look != null && look.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        if (!atBlock || !mc.gameSettings.keyBindAttack.isKeyDown()) return;
        if (!player.isSwingInProgress || player.swingProgressInt >= 3 || player.swingProgressInt < 0) {
            player.swingProgressInt = -1;
            player.isSwingInProgress = true;
        }
    }
}
