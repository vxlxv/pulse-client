package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Recognises the player's own hits. An attack counts once the target turns red, which the server decides.
 * Only observes; one instance is shared by the combat displays.
 */
public final class HitTracker {
    interface Listener {
        /** @param distance from the eyes to the point that was hit, in blocks */
        default void onAttack(double distance) { }

        default void onHit(Entity target) { }

        default void onHurt() { }
    }

    private static final int CONFIRM_TICKS = 20;

    private final List<Listener> listeners = new ArrayList<>();
    private EntityLivingBase target;
    private int targetHurtTime;
    private int waiting;
    private int ownHurtTime;

    void add(Listener listener) { listeners.add(listener); }

    private void notifyEnabled(Consumer<Listener> action) {
        for (Listener listener : listeners) if (((Module) listener).isEnabled()) action.accept(listener);
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        // In singleplayer the integrated server fires this event too, for its own copy of the player.
        if (event.entityPlayer != mc.thePlayer) return;
        MovingObjectPosition look = mc.objectMouseOver;
        if (look != null && look.hitVec != null && look.entityHit == event.target) {
            double distance = look.hitVec.distanceTo(mc.thePlayer.getPositionEyes(1));
            notifyEnabled(listener -> listener.onAttack(distance));
        }
        if (!(event.target instanceof EntityLivingBase)) return;
        if (event.target != target) {
            target = (EntityLivingBase) event.target;
            targetHurtTime = target.hurtTime;
        }
        waiting = CONFIRM_TICKS;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        if (waiting > 0) {
            EntityLivingBase hit = target;
            waiting--;
            if (hit.hurtTime > targetHurtTime) {
                waiting = 0;
                notifyEnabled(listener -> listener.onHit(hit));
            }
            targetHurtTime = hit.hurtTime;
        } else {
            target = null;
        }
        int hurt = mc.thePlayer.hurtTime;
        if (hurt > ownHurtTime) notifyEnabled(Listener::onHurt);
        ownHurtTime = hurt;
    }
}
