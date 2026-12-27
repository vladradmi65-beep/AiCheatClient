package dev.aicheatclient.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import dev.aicheatclient.module.KillAuraController;
import dev.aicheatclient.module.AimAssistController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

/**
 * Shared, depth-safe target snapshot for HUD and world visuals.
 * The target is retained briefly after the crosshair leaves it, then fades out.
 */
public final class TargetTracker {
    private static final long RETAIN_MILLIS = 1500L;
    private static LivingEntity target;
    private static long lastSeenAt;
    private static long worldSession;

    private TargetTracker() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(TargetTracker::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            clear();
            return;
        }

        LivingEntity auraTarget = KillAuraController.getTarget();
        if (auraTarget == null) auraTarget = AimAssistController.getTarget();
        if (auraTarget != null && auraTarget.getWorld() == client.world) {
            target = auraTarget;
            lastSeenAt = System.currentTimeMillis();
            return;
        }

        if (worldSession != client.world.getTime()) {
            // Keep the current entity only while it still belongs to the active world.
            if (target != null && (target.isRemoved() || target.getWorld() != client.world)) clear();
            worldSession = client.world.getTime();
        }

        LivingEntity aimed = null;
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != client.player
                && living.isAlive()
                && !living.isRemoved()
                && !living.isInvisible()
                && client.player.canSee(living)) {
            aimed = living;
        }

        long now = System.currentTimeMillis();
        if (aimed != null) {
            target = aimed;
            lastSeenAt = now;
            return;
        }

        if (target == null) return;
        if (target.isRemoved() || !target.isAlive() || target.isInvisible()
                || target.getWorld() != client.world || !client.player.canSee(target)
                || now - lastSeenAt >= RETAIN_MILLIS) {
            clear();
        }
    }

    public static LivingEntity getTarget() {
        return target;
    }

    public static float getAlpha() {
        if (target == null) return 0.0F;
        long age = Math.max(0L, System.currentTimeMillis() - lastSeenAt);
        return Math.max(0.0F, Math.min(1.0F, 1.0F - age / (float) RETAIN_MILLIS));
    }

    private static void clear() {
        target = null;
        lastSeenAt = 0L;
    }
}
