package com.aicheat.modules.player; // ← ЗАМЕНИ на свой package (где лежат модули)

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {

    // ====== НАСТРОЙКИ ======
    private final SliderSetting attackRange = new SliderSetting("Attack Range", 3.1, 3.0, 6.0, 0.05);
    private final SliderSetting aimRange    = new SliderSetting("Aim Range", 4.5, 3.0, 7.0, 0.1);
    private final SliderSetting rotSpeed    = new SliderSetting("Rotation Speed", 0.45, 0.05, 1.0, 0.05);
    private final SliderSetting fov         = new SliderSetting("FOV", 180, 10, 180, 5);
    private final ModeSetting   priority    = new ModeSetting("Priority", "Distance", "Distance", "Health");
    private final BooleanSetting players    = new BooleanSetting("Players", true);
    private final BooleanSetting mobs       = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals    = new BooleanSetting("Animals", false);
    private final BooleanSetting invis      = new BooleanSetting("Invisibles", false);
    private final BooleanSetting walls      = new BooleanSetting("Through Walls", false);
    private final BooleanSetting coolDown   = new BooleanSetting("1.9 Cooldown", true);

    // static — TargetHUD берёт цель отсюда
    public static LivingEntity target;

    private final MinecraftClient mc = MinecraftClient.getInstance();
    private float curYaw, curPitch;
    private boolean rotInit;

    public KillAura() {
        super("KillAura", "Автоматически атакует цели", Category.PLAYER); // ← подгони конструктор под свой Module
        addSettings(attackRange, aimRange, rotSpeed, fov, priority,
                players, mobs, animals, invis, walls, coolDown); // ← подгони под свой метод

        // ====== ГЛАВНОЕ: подписка на тик БЕЗ системы событий ======
        // Работает в любом Fabric-клиенте, своих евентов не надо
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // isEnabled() — подгони под свой Module: может быть isToggled() / getState() / enabled
            if (this.isEnabled() && mc.player != null && mc.world != null) {
                tick();
            }
        });
    }

    private void tick() {
        target = findTarget();

        if (target == null) {
            rotInit = false;
            return;
        }

        if (!rotInit) {
            curYaw = mc.player.getYaw();
            curPitch = mc.player.getPitch();
            rotInit = true;
        }

        float[] rotations = getRotationsTo(target);

        // Рандомизация скорости ±15% — ротации как у руки
        float speed = (float) rotSpeed.getValue() * (0.85f + (float) Math.random() * 0.3f);

        curYaw += MathHelper.wrapDegrees(rotations[0] - curYaw) * speed;
        curPitch += MathHelper.wrapDegrees(rotations[1] - curPitch) * speed;
        curPitch = MathHelper.clamp(curPitch, -90.0f, 90.0f);

        mc.player.setYaw(curYaw);
        mc.player.setPitch(curPitch);

        double distance = mc.player.distanceTo(target);
        float angleDiff = Math.abs(MathHelper.wrapDegrees(rotations[0] - curYaw));

        if (distance <= attackRange.getValue() && angleDiff < 12.0f) {
            // В 1.19.2 ванильный кулдаун удара — бьём когда шкала заряжена
            if (!coolDown.getValue() || mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private LivingEntity findTarget() {
        // Держим старую цель, пока жива (радиус ×1.15 — анти-мигание)
        if (isValid(target) && mc.player.distanceTo(target) <= aimRange.getValue() * 1.15) {
            return target;
        }

        List<LivingEntity> list = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (!isValid(living)) continue;
            if (mc.player.distanceTo(living) > aimRange.getValue()) continue;

            float yawDiff = Math.abs(MathHelper.wrapDegrees(getRotationsTo(living)[0] - mc.player.getYaw()));
            if (yawDiff > fov.getValue() / 2.0f) continue;

            if (!walls.getValue() && !canSee(living)) continue;
            list.add(living);
        }
        if (list.isEmpty()) return null;

        if ("Health".equals(priority.getMode())) {
            list.sort(Comparator.comparingDouble(LivingEntity::getHealth));
        } else {
            list.sort(Comparator.comparingDouble(a -> mc.player.distanceTo(a)));
        }
        return list.get(0);
    }

    private boolean isValid(LivingEntity entity) {
        if (entity == null || entity == mc.player || !entity.isAlive()) return false;
        if (entity instanceof PlayerEntity && !players.getValue()) return false;
        if (entity instanceof HostileEntity && !mobs.getValue()) return false;
        if (entity instanceof AnimalEntity && !animals.getValue()) return false;
        if (entity.isInvisible() && !invis.getValue()) return false;
        // сюда проверку друзей, если есть FriendManager
        return true;
    }

    private boolean canSee(Entity entity) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetCenter = entity.getBoundingBox().getCenter();
        BlockHitResult result = mc.world.raycast(new RaycastContext(
                eyePos, targetCenter,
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
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
        return new float[]{yaw, pitch};
    }

    public void onEnable() {  // если Module ругается на @Override — убери его
        rotInit = false;
        target = null;
    }

    public void onDisable() {
        target = null;
    }
}
