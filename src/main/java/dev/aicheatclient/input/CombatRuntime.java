package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import dev.aicheatclient.input.HitInfoRuntime;

import java.util.List;

/**
 * Fair-play practice targeting: this class only observes nearby hostile mobs
 * and exposes one for the TargetHUD. It never rotates the camera or attacks.
 */
public final class CombatRuntime {
    private static LivingEntity practiceTarget;
    private static long targetSeenAt;

    private CombatRuntime() { }

    public static void tick(MinecraftClient client) {
        ClickStats.tick(client);
        HitInfoRuntime.tick(client);
        if (!enabled("practicetarget") || client.player == null
                || client.world == null || client.currentScreen != null
                || client.player.isSpectator()) {
            expireTarget();
            return;
        }

        Module practice = ModuleManager.get("practicetarget");
        double range = Math.max(3.0, Math.min(12.0, practice.getNumber("range", 6)));
        List<Entity> entities = client.world.getOtherEntities(client.player,
                client.player.getBoundingBox().expand(range),
                entity -> entity instanceof HostileEntity);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        float bestHealth = Float.MAX_VALUE;

        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living)
                    || !(living instanceof HostileEntity)
                    || !living.isAlive() || living.isRemoved()
                    || !client.player.canSee(living)) continue;

            double distance = client.player.getPos().squaredDistanceTo(living.getPos());
            if (distance > range * range) continue;

            if ("Lowest Health".equalsIgnoreCase(practice.getMode("priority", "Distance"))) {
                if (living.getHealth() < bestHealth
                        || (living.getHealth() == bestHealth && distance < bestDistance)) {
                    best = living;
                    bestHealth = living.getHealth();
                    bestDistance = distance;
                }
            } else if (distance < bestDistance) {
                best = living;
                bestDistance = distance;
            }
        }

        if (best != null) {
            practiceTarget = best;
            targetSeenAt = System.currentTimeMillis();
        } else {
            expireTarget();
        }
    }

    private static boolean enabled(String id) {
        Module module = ModuleManager.get(id);
        return module != null && module.isImplemented() && module.isEnabled();
    }

    private static void expireTarget() {
        if (practiceTarget != null
                && System.currentTimeMillis() - targetSeenAt > 1200L) {
            practiceTarget = null;
        }
    }

    public static LivingEntity getHudTarget() {
        if (practiceTarget != null && (!practiceTarget.isAlive()
                || System.currentTimeMillis() - targetSeenAt > 1200L)) {
            practiceTarget = null;
        }
        return practiceTarget;
    }
}
