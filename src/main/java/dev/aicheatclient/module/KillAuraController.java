package dev.aicheatclient.module;

import dev.aicheatclient.render.EntityCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * Runtime implementation for the KillAura entry exposed by ClickGUI.
 * Runs only on the client tick and reads its live values from ModuleManager.
 */
public final class KillAuraController {
    private static LivingEntity target;
    private static float currentYaw;
    private static float currentPitch;
    private static boolean rotationInitialized;

    private KillAuraController() { }

    public static void tick(MinecraftClient client) {
        Module module = ModuleManager.get("killaura");
        if (module == null || !module.isEnabled()
                || client.player == null || client.world == null
                || client.interactionManager == null) {
            clear();
            return;
        }

        double attackRange = module.getNumber("attackrange", 3.1);
        double aimRange = module.getNumber("aimrange", 4.5);
        double rotationSpeed = module.getNumber("rotspeed", 0.5);
        double fov = module.getNumber("fov", 180.0);
        String priority = module.getMode("priority", "Distance");
        boolean throughWalls = module.getBoolean("walls", false);
        boolean cooldown = module.getBoolean("cooldown", true);

        target = findTarget(client, aimRange, fov, priority, throughWalls, module);
        if (target == null) {
            rotationInitialized = false;
            return;
        }

        if (!rotationInitialized) {
            currentYaw = client.player.getYaw();
            currentPitch = client.player.getPitch();
            rotationInitialized = true;
        }

        Vec3d eyes = client.player.getEyePos();
        Vec3d center = target.getBoundingBox().getCenter();
        double dx = center.x - eyes.x;
        double dy = center.y - eyes.y;
        double dz = center.z - eyes.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));

        float speed = (float) rotationSpeed;
        currentYaw += MathHelper.wrapDegrees(desiredYaw - currentYaw) * speed;
        currentPitch += (desiredPitch - currentPitch) * speed;
        currentPitch = MathHelper.clamp(currentPitch, -90.0F, 90.0F);

        client.player.setYaw(currentYaw);
        client.player.setPitch(currentPitch);

        double distance = client.player.distanceTo(target);
        float yawError = Math.abs(MathHelper.wrapDegrees(desiredYaw - currentYaw));
        if (distance <= attackRange && yawError < 12.0F
                && (!cooldown || client.player.getAttackCooldownProgress(0.5F) >= 1.0F)) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private static LivingEntity findTarget(MinecraftClient client, double range, double fov,
                                           String priority, boolean throughWalls, Module module) {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity entity : EntityCache.NEARBY) {
            if (!isValid(client, entity, module)) continue;
            double distance = client.player.distanceTo(entity);
            if (distance > range) continue;

            float yaw = yawTo(client.player, entity);
            float yawDifference = Math.abs(MathHelper.wrapDegrees(yaw - client.player.getYaw()));
            if (yawDifference > fov * 0.5) continue;
            if (!throughWalls && !canSee(client, entity)) continue;

            double score = "Health".equalsIgnoreCase(priority)
                    ? entity.getHealth() + distance * 0.0001
                    : distance;
            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private static boolean isValid(MinecraftClient client, LivingEntity entity, Module module) {
        if (entity == null || entity == client.player || entity.isRemoved() || !entity.isAlive()) return false;
        if (entity instanceof PlayerEntity && !module.getBoolean("players", true)) return false;
        if (entity instanceof HostileEntity && !module.getBoolean("mobs", false)) return false;
        if (entity instanceof AnimalEntity && !module.getBoolean("animals", false)) return false;
        if (!(entity instanceof PlayerEntity) && !(entity instanceof HostileEntity)
                && !(entity instanceof AnimalEntity)) return false;
        return !entity.isInvisible() || module.getBoolean("invis", false);
    }

    private static boolean canSee(MinecraftClient client, Entity entity) {
        Vec3d from = client.player.getEyePos();
        Vec3d to = entity.getBoundingBox().getCenter();
        BlockHitResult hit = client.world.raycast(new RaycastContext(
                from, to, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, client.player));
        return hit.getType() == HitResult.Type.MISS;
    }

    private static float yawTo(Entity from, Entity to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        return (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
    }

    public static LivingEntity getTarget() {
        return target != null && target.isAlive() && !target.isRemoved() ? target : null;
    }

    private static void clear() {
        target = null;
        rotationInitialized = false;
    }
}
