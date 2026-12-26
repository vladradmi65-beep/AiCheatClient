package dev.aicheatclient.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class HitInfoRuntime {
    private static LivingEntity pendingTarget;
    private static float healthBeforeHit;
    private static long pendingAt;
    private static LivingEntity lastHitTarget;
    private static float lastDamage;
    private static long lastHitAt;
    private static float damageSample;

    private HitInfoRuntime() { }

    public static void recordAttack(Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isAlive()) return;
        pendingTarget = living;
        healthBeforeHit = living.getHealth();
        pendingAt = System.currentTimeMillis();
    }

    public static void tick(MinecraftClient client) {
        if (pendingTarget == null) return;
        if (pendingTarget.isRemoved() || System.currentTimeMillis() - pendingAt > 1200L) {
            pendingTarget = null;
            return;
        }
        float current = pendingTarget.getHealth();
        if (current < healthBeforeHit - 0.001F) {
            lastHitTarget = pendingTarget;
            lastDamage = healthBeforeHit - current;
            damageSample = lastDamage;
            lastHitAt = System.currentTimeMillis();
            pendingTarget = null;
        }
    }

    public static LivingEntity getAimedTarget(MinecraftClient client) {
        if (client == null || client.crosshairTarget == null
                || !(client.crosshairTarget instanceof EntityHitResult result)) return null;
        Entity entity = result.getEntity();
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) return null;
        return living;
    }

    public static LivingEntity getLastHitTarget() {
        if (lastHitTarget != null && (!lastHitTarget.isAlive()
                || System.currentTimeMillis() - lastHitAt > 2600L)) {
            lastHitTarget = null;
        }
        return lastHitTarget;
    }

    public static float getLastDamage() { return lastDamage; }

    public static long getLastHitAgeMillis() {
        return lastHitTarget == null ? Long.MAX_VALUE : System.currentTimeMillis() - lastHitAt;
    }

    public static int estimateHitsToDefeat(float health) {
        if (damageSample <= 0.001F || health <= 0.0F) return health <= 0.0F ? 0 : -1;
        return Math.max(1, (int) Math.ceil(health / damageSample));
    }
}
