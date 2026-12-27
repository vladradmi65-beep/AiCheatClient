package dev.aicheatclient.module;

import dev.aicheatclient.render.EntityCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Lightweight smooth aim controller with configurable player, mob and animal filters.
 * It reuses EntityCache's tick snapshot,
 * performs no per-tick collection sorting, and yields to KillAura when enabled.
 */
public final class AimAssistController {
    private static LivingEntity target;

    private AimAssistController() { }

    public static void tick(MinecraftClient client) {
        Module module = ModuleManager.get("aimassist");
        if (module == null || !module.isEnabled()
                || client.player == null || client.world == null
                || (ModuleManager.get("killaura") != null && ModuleManager.get("killaura").isEnabled())) {
            target = null;
            return;
        }

        double range = module.getNumber("range", 4.5);
        double halfFov = module.getNumber("fov", 90.0) * 0.5;
        LivingEntity best = null;
        double bestDistanceSquared = range * range;
        float playerYaw = client.player.getYaw();
        boolean targetPlayers = module.getBoolean("players", true);
        boolean targetMobs = module.getBoolean("mobs", false);
        boolean targetAnimals = module.getBoolean("animals", false);
        boolean targetInvisible = module.getBoolean("invisible", false);

        for (LivingEntity candidate : EntityCache.NEARBY) {
            if (candidate == client.player || candidate.isRemoved() || !candidate.isAlive()
                    || (candidate.isInvisible() && !targetInvisible)
                    || candidate.getWorld() != client.world) continue;

            if (candidate instanceof PlayerEntity) {
                if (!targetPlayers) continue;
            } else if (candidate instanceof AnimalEntity) {
                if (!targetAnimals) continue;
            } else if (candidate instanceof HostileEntity) {
                if (!targetMobs) continue;
            } else if (!targetMobs) {
                continue;
            }

            double distanceSquared = candidate.squaredDistanceTo(client.player);
            if (distanceSquared > bestDistanceSquared) continue;

            double dx = candidate.getX() - client.player.getX();
            double dz = candidate.getZ() - client.player.getZ();
            float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            if (Math.abs(MathHelper.wrapDegrees(desiredYaw - playerYaw)) > halfFov) continue;

            bestDistanceSquared = distanceSquared;
            best = candidate;
        }

        target = best;
        if (best == null) return;

        double dx = best.getX() - client.player.getX();
        double dz = best.getZ() - client.player.getZ();
        double eyeY = client.player.getEyeY();
        double targetY = best.getY() + best.getStandingEyeHeight() * 0.85;
        double dy = targetY - eyeY;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(dy, horizontalDistance));
        float speed = (float) module.getNumber("speed", 0.2);

        float yaw = client.player.getYaw()
                + MathHelper.wrapDegrees(desiredYaw - client.player.getYaw()) * speed;
        float pitch = client.player.getPitch()
                + MathHelper.wrapDegrees(desiredPitch - client.player.getPitch()) * speed;
        client.player.setYaw(yaw);
        client.player.setPitch(MathHelper.clamp(pitch, -90.0F, 90.0F));
    }

    public static LivingEntity getTarget() {
        return target != null && target.isAlive() && !target.isRemoved() ? target : null;
    }
}
