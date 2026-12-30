package dev.pulse.client.modules.combat;

import dev.pulse.client.event.AttackEntityEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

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
    private LivingEntity target;
    private int targetHurtTime;
    private int waiting;
    private int ownHurtTime;

    void add(Listener listener) { listeners.add(listener); }

    private void notifyEnabled(Consumer<Listener> action) {
        for (Listener listener : listeners) if (((Module) listener).isEnabled()) action.accept(listener);
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        HitResult look = mc.hitResult;
        if (look instanceof EntityHitResult entityLook && entityLook.getEntity() == event.target) {
            double distance = look.getLocation().distanceTo(mc.player.getEyePosition());
            notifyEnabled(listener -> listener.onAttack(distance));
        }
        if (!(event.target instanceof LivingEntity)) return;
        if (event.target != target) {
            target = (LivingEntity) event.target;
            targetHurtTime = target.hurtTime;
        }
        waiting = CONFIRM_TICKS;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        if (waiting > 0) {
            LivingEntity hit = target;
            waiting--;
            if (hit.hurtTime > targetHurtTime) {
                waiting = 0;
                notifyEnabled(listener -> listener.onHit(hit));
            }
            targetHurtTime = hit.hurtTime;
        } else {
            target = null;
        }
        int hurt = mc.player.hurtTime;
        if (hurt > ownHurtTime) notifyEnabled(Listener::onHurt);
        ownHurtTime = hurt;
    }
}
