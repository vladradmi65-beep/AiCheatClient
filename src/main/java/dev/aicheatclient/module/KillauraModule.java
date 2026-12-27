package dev.aicheatclient.module;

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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAuraModule extends Module {

    /** Сюда смотрит TargetHUD / TargetESP — цель текущей килки. */
    public static LivingEntity target;

    private float curYaw, curPitch;
    private boolean rotInit;

    public KillAuraModule() {
        super("killaura", "KillAura",
                "Автоматически атакует сущности вокруг игрока.",
                Category.PLAYER, true, false);

        addSetting(ModuleSetting.slider("attackrange", "Радиус атаки", "Дистанция нанесения удара.", 3.1, 3.0, 6.0, 0.1));
        addSetting(ModuleSetting.slider("aimrange", "Радиус наведения", "Дистанция поиска и поворота камеры.", 4.5, 3.0, 7.0, 0.1));
        addSetting(ModuleSetting.slider("rotspeed", "Скорость поворота", "Скорость доводки прицела.", 0.5, 0.1, 1.0, 0.1));
        addSetting(ModuleSetting.slider("fov", "Угол обзора", "Атаковать только в этом угле.", 180, 30, 180, 5));
        addSetting(ModuleSetting.mode("priority", "Приоритет", "Кого бить первым.", "Distance", "Distance", "Health"));
        addSetting(ModuleSetting.toggle("players", "Игроки", "Атаковать игроков.", true));
        addSetting(ModuleSetting.toggle("mobs", "Мобы", "Атаковать враждебных мобов.", false));
        addSetting(ModuleSetting.toggle("animals", "Животные", "Атаковать животных.", false));
        addSetting(ModuleSetting.toggle("invis", "Невидимки", "Атаковать невидимых.", false));
        addSetting(ModuleSetting.toggle("walls", "Сквозь стены", "Атаковать через блоки.", false));
        addSetting(ModuleSetting.toggle("cooldown", "Кулдаун 1.9", "Бить только с полной перезарядкой.", true));
    }

    @Override
    public void onEnable() {
        rotInit = false;
        target = null;
    }

    @Override
    public void onDisable() {
        target = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            target = null;
            return;
        }

        double attackRange = getNumber("attackrange", 3.1);
        double aimRange    = getNumber("aimrange", 4.5);
        double rotSpeed    = getNumber("rotspeed", 0.5);
        double fov         = getNumber("fov", 180);
        String priority    = getMode("priority", "Distance");
        boolean walls      = getBoolean("walls", false);
        boolean cooldown   = getBoolean("cooldown", true);

        target = findTarget(aimRange, fov, priority, walls);

        if (target == null) {
            rotInit = false;
            return;
        }

        if (!rotInit) {
            curYaw = mc.player.getYaw();
            curPitch = mc.player.getPitch();
            rotInit = true;
        }

        // Плавные видимые ротации
        float[] rot = getRotationsTo(target);
        float speed = (float) rotSpeed * (0.85f + (float) Math.random() * 0.3f);

        curYaw   += MathHelper.wrapDegrees(rot[0] - curYaw) * speed;
        curPitch += MathHelper.wrapDegrees(rot[1] - curPitch) * speed;
        curPitch  = MathHelper.clamp(curPitch, -90.0f, 90.0f);

        mc.player.setYaw(curYaw);
        mc.player.setPitch(curPitch);

        double dist = mc.player.distanceTo(target);
        float angleDiff = Math.abs(MathHelper.wrapDegrees(rot[0] - curYaw));

        if (dist <= attackRange && angleDiff < 12.0f) {
            if (!cooldown || mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private LivingEntity findTarget(double aimRange, double fov, String priority, boolean walls) {
        // Держим старую цель, пока жива (анти-мигание)
        if (isValid(target) && mc.player.distanceTo(target) <= aimRange * 1.15) {
            return target;
        }

        List<LivingEntity> list = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!isValid(living)) continue;
            if (mc.player.distanceTo(living) > aimRange) continue;

            float yawDiff = Math.abs(MathHelper.wrapDegrees(getRotationsTo(living)[0] - mc.player.getYaw()));
            if (yawDiff > fov / 2.0f) continue;

            if (!walls && !canSee(living)) continue;

            list.add(living);
        }

        if (list.isEmpty()) return null;

        if ("Health".equalsIgnoreCase(priority)) {
            list.sort(Comparator.comparingDouble(LivingEntity::getHealth));
        } else {
            list.sort(Comparator.comparingDouble(a -> mc.player.distanceTo(a)));
        }
        return list.get(0);
    }

    private boolean isValid(LivingEntity en) {
        if (en == null || en == mc.player || !en.isAlive()) return false;
        if (en instanceof PlayerEntity && !getBoolean("players", true)) return false;
        if (en instanceof HostileEntity && !getBoolean("mobs", false)) return false;
        if (en instanceof AnimalEntity && !getBoolean("animals", false)) return false;
        if (en.isInvisible() && !getBoolean("invis", false)) return false;
        return true;
    }

    private boolean canSee(Entity entity) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d center = entity.getBoundingBox().getCenter();
        BlockHitResult result = mc.world.raycast(new RaycastContext(
                eyePos, center,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        ));
        return result.getType() == HitResult.Type.MISS;
    }

    private float[] getRotationsTo(Entity entity) {
        Vec3d eyes = mc.player.getEyePos();
        double targetY = entity.getY() + entity.getStandingEyeHeight() * 0.85;
        double dx = entity.getX() - eyes.x;
        double dy = targetY - eyes.y;
        double dz = entity.getZ() - eyes.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw   = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
        return new float[]{yaw, pitch};
    }
}
