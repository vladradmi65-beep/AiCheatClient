package dev.aicheatclient.module;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.util.Comparator;

/**
 * Visible-target AttackAura. It does not rotate the camera or attempt to bypass
 * server protections: it attacks only entities the player can currently see.
 */
public final class AttackAuraModule extends Module {
    public AttackAuraModule() {
        super("attackaura", "AttackAura",
                "Атакует видимые игровые цели в заданной дистанции и угле обзора.",
                Category.COMBAT, true, false);
        addSetting(ModuleSetting.mode("palette", "Цветовая схема",
                "Общая цветовая палитра модуля.", "Ice",
                "Ice", "Ocean", "Violet", "Emerald", "Crimson", "Gold", "Rainbow"));
        addSetting(ModuleSetting.slider("range", "Дистанция",
                "Максимальная дистанция выбора цели.", 3.0, 1.0, 6.0, 0.1));
        addSetting(ModuleSetting.slider("fov", "Угол обзора",
                "Угол поиска цели относительно направления взгляда.", 90.0, 30.0, 180.0, 5.0));
        addSetting(ModuleSetting.mode("priority", "Приоритет",
                "Правило выбора цели.", "Distance", "Distance", "Health", "Crosshair"));
        addSetting(ModuleSetting.toggle("players", "Игроки", "Разрешить выбор игроков.", true));
        addSetting(ModuleSetting.toggle("mobs", "Мобы", "Разрешить выбор враждебных мобов.", false));
        addSetting(ModuleSetting.toggle("animals", "Животные", "Разрешить выбор животных.", false));
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null
                || mc.currentScreen != null || mc.player.isSpectator()) return;

        double range = getNumber("range", 3.0);
        double rangeSquared = range * range;
        double halfFov = getNumber("fov", 90.0) * 0.5;
        LivingEntity target = mc.world.getEntitiesByClass(LivingEntity.class,
                        mc.player.getBoundingBox().expand(range),
                        this::isValidTarget)
                .stream()
                .filter(entity -> mc.player.squaredDistanceTo(entity) <= rangeSquared)
                .filter(entity -> mc.player.canSee(entity))
                .filter(entity -> withinFov(entity, halfFov))
                .min(targetComparator())
                .orElse(null);

        if (target == null || mc.player.getAttackCooldownProgress(0.5F) < 0.9F) return;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity == mc.player || !entity.isAlive() || entity.isRemoved()) return false;
        if (entity instanceof PlayerEntity) {
            return getBoolean("players", true) && !((PlayerEntity) entity).isSpectator();
        }
        if (entity instanceof HostileEntity) return getBoolean("mobs", false);
        if (entity instanceof AnimalEntity) return getBoolean("animals", false);
        return false;
    }

    private boolean withinFov(LivingEntity entity, double halfFov) {
        double dx = entity.getX() - mc.player.getX();
        double dz = entity.getZ() - mc.player.getZ();
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        return Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw())) <= halfFov;
    }

    private Comparator<LivingEntity> targetComparator() {
        String priority = getMode("priority", "Distance");
        if ("Health".equalsIgnoreCase(priority)) {
            return Comparator.comparingDouble(LivingEntity::getHealth)
                    .thenComparingDouble(mc.player::squaredDistanceTo);
        }
        if ("Crosshair".equalsIgnoreCase(priority)) {
            return Comparator.comparingDouble(this::yawDifference)
                    .thenComparingDouble(mc.player::squaredDistanceTo);
        }
        return Comparator.comparingDouble(mc.player::squaredDistanceTo);
    }

    private double yawDifference(LivingEntity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dz = entity.getZ() - mc.player.getZ();
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        return Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()));
    }
}
