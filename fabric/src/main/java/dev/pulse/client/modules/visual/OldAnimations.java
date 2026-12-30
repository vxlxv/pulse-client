package dev.pulse.client.modules.visual;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;

/** Brings back how Minecraft looked before 1.9. Attacks, blocking and timing stay those of the server. */
public final class OldAnimations extends Module {
    private static OldAnimations instance;
    private final BooleanSetting blockHit = add(new BooleanSetting("blockHit", "Swing while using", "Shows the swing while blocking, eating or drawing a bow", true));
    private final BooleanSetting steadyHand = add(new BooleanSetting("steadyHand", "Steady hand", "The item no longer sinks after each attack. The cooldown itself stays", true));
    private final BooleanSetting redArmor = add(new BooleanSetting("redArmor", "Red armour", "Armour takes on the hurt colour too", true));

    public OldAnimations() {
        super("old_animations", "1.7 Animations", "Brings back the old look: swinging while using items, a steady hand and red armour", Category.VISUAL, "sword");
        instance = this;
    }

    private static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static boolean redArmor() { return isActive() && instance.redArmor.on(); }

    public static boolean swingsWhileUsing() { return isActive() && instance.blockHit.on(); }

    public static float swapScale(float vanilla) { return isActive() && instance.steadyHand.on() ? 1 : vanilla; }

    /** The game does not swing at blocks while using an item. This moves the arm on screen only and sends nothing. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.START || player == null || mc.screen != null || !blockHit.on() || !player.isUsingItem()) return;
        HitResult look = mc.hitResult;
        boolean atBlock = look != null && look.getType() == HitResult.Type.BLOCK;
        if (!atBlock || !mc.options.keyAttack.isDown()) return;
        if (!player.swinging || player.swingTime >= 3 || player.swingTime < 0) {
            player.swingTime = -1;
            player.swinging = true;
            player.swingingArm = player.getUsedItemHand();
        }
    }
}
