package dev.aicheatclient.input;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class CombatRuntime {
    private static LivingEntity hudTarget;
    private static long targetSeenAt;
    private static long lastAttackWorldTick = Long.MIN_VALUE;

    private CombatRuntime() { }

    public static void tick(MinecraftClient client) {
        ClickStats.tick(client);
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || client.player.isSpectator()) {
            expireTarget();
            return;
        }

        LivingEntity selected = null;
        if (enabled("killaura")) {
            Module aura = ModuleManager.get("killaura");
            selected = findTarget(client, aura.getNumber("range", 3.2),
                    aura.getBoolean("players", true), aura.getBoolean("mobs", false),
                    aura.getBoolean("visible", true), aura.getMode("priority", "Distance"));
            if (selected != null && aura.getBoolean("rotate", true)) {
                rotateToward(client, selected, (float) aura.getNumber("turnspeed", 28));
            }
            if (selected != null) attack(client, selected);
        }

        if (enabled("aimassist") && client.options.attackKey.isPressed()) {
            Module assist = ModuleManager.get("aimassist");
            LivingEntity aimTarget = findTarget(client, assist.getNumber("range", 4.0),
                    assist.getBoolean("players", true), assist.getBoolean("mobs", false),
                    true, "Distance");
            if (aimTarget != null && isInsideFov(client, aimTarget,
                    (float) assist.getNumber("fov", 42))) {
                if (selected == null) selected = aimTarget;
                rotateToward(client, aimTarget, (float) assist.getNumber("speed", 5));
            }
        }

        if (enabled("triggerbot")) {
            Entity crosshairEntity = client.crosshairTarget instanceof EntityHitResult hit
                    ? hit.getEntity() : null;
            Module trigger = ModuleManager.get("triggerbot");
            if (crosshairEntity instanceof LivingEntity living
                    && living.isAlive()
                    && (!trigger.getBoolean("players", true) || living instanceof PlayerEntity)
                    && client.player.getPos().squaredDistanceTo(living.getPos())
                    <= trigger.getNumber("range", 3.0) * trigger.getNumber("range", 3.0)
                    && client.player.canSee(living)) {
                if (selected == null) selected = living;
                attack(client, living);
            }
        }

        if (selected != null) {
            hudTarget = selected;
            targetSeenAt = System.currentTimeMillis();
        } else {
            expireTarget();
        }
    }

    private static boolean enabled(String id) {
        Module module = ModuleManager.get(id);
        return module != null && module.isImplemented() && module.isEnabled();
    }

    private static LivingEntity findTarget(MinecraftClient client, double range,
                                           boolean players, boolean mobs,
                                           boolean visibleOnly, String priority) {
        if (client.player == null || client.world == null) return null;
        double safeRange = Math.max(1.0, Math.min(6.0, range));
        List<Entity> entities = client.world.getOtherEntities(client.player,
                client.player.getBoundingBox().expand(safeRange),
                entity -> entity instanceof LivingEntity);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        float bestHealth = Float.MAX_VALUE;

        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) continue;
            if (living instanceof PlayerEntity targetPlayer) {
                if (!players || targetPlayer.isSpectator() || targetPlayer.isCreative()) continue;
            } else if (!mobs) {
                continue;
            }
            if (visibleOnly && !client.player.canSee(living)) continue;

            double distance = client.player.getPos().squaredDistanceTo(living.getPos());
            if (distance > safeRange * safeRange) continue;

            if ("Lowest Health".equalsIgnoreCase(priority)) {
                if (living.getHealth() < bestHealth) {
                    best = living;
                    bestHealth = living.getHealth();
                    bestDistance = distance;
                } else if (living.getHealth() == bestHealth && distance < bestDistance) {
                    best = living;
                    bestDistance = distance;
                }
            } else if (distance < bestDistance) {
                best = living;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean isInsideFov(MinecraftClient client, LivingEntity target, float fov) {
        Vec3d difference = target.getPos().add(0.0, target.getHeight() * 0.65, 0.0)
                .subtract(client.player.getEyePos());
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(difference.z, difference.x)) - 90.0);
        return Math.abs(MathHelper.wrapDegrees(desiredYaw - client.player.getYaw())) <= fov;
    }

    private static void rotateToward(MinecraftClient client, LivingEntity target, float maxStep) {
        Vec3d difference = target.getPos().add(0.0, target.getHeight() * 0.65, 0.0)
                .subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(difference.x * difference.x + difference.z * difference.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(difference.z, difference.x)) - 90.0);
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(difference.y, horizontal));
        float yawDelta = MathHelper.wrapDegrees(desiredYaw - client.player.getYaw());
        float pitchDelta = desiredPitch - client.player.getPitch();
        float step = Math.max(0.1F, maxStep);
        client.player.setYaw(client.player.getYaw() + MathHelper.clamp(yawDelta, -step, step));
        client.player.setPitch(client.player.getPitch()
                + MathHelper.clamp(pitchDelta, -step, step));
    }

    private static void attack(MinecraftClient client, LivingEntity target) {
        if (client.world.getTime() == lastAttackWorldTick) return;
        if (client.player.getAttackCooldownProgress(0.5F) < 0.92F) return;
        if (!target.isAlive() || target.isRemoved()) return;

        // Uses the ordinary client interaction manager and vanilla cooldown.
        // No custom packets, reach spoofing, or anti-cheat evasion are performed.
        client.interactionManager.attackEntity(client.player, target);
        lastAttackWorldTick = client.world.getTime();
    }

    private static void expireTarget() {
        if (hudTarget != null && System.currentTimeMillis() - targetSeenAt > 1200L) {
            hudTarget = null;
        }
    }

    public static LivingEntity getHudTarget() {
        if (hudTarget != null && (!hudTarget.isAlive()
                || System.currentTimeMillis() - targetSeenAt > 1200L)) {
            hudTarget = null;
        }
        return hudTarget;
    }
}
