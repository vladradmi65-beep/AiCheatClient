package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

/** Lightweight, line-of-sight entity boxes and tracers. */
public final class EntityESP {
    private static boolean registered;

    private EntityESP() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(EntityESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("entityesp");
        if (module == null || !module.isEnabled() || context.world() == null
                || context.matrixStack() == null || context.camera() == null
                || context.consumers() == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        double range = Math.max(4.0D, Math.min(128.0D, module.getNumber("range", 48.0D)));
        boolean players = module.getBoolean("players", true);
        boolean hostiles = module.getBoolean("hostiles", true);
        boolean animals = module.getBoolean("animals", false);
        boolean tracers = module.getBoolean("tracers", false);
        boolean healthColor = module.getBoolean("healthcolor", true);
        double camX = context.camera().getPos().x;
        double camY = context.camera().getPos().y;
        double camZ = context.camera().getPos().z;
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                    client.player.getBoundingBox().expand(range),
                    candidate -> candidate != client.player && candidate.isAlive()
                            && !candidate.isRemoved() && !candidate.isInvisible()
                            && client.player.canSee(candidate))) {
                boolean isPlayer = entity instanceof PlayerEntity;
                boolean isHostile = entity instanceof HostileEntity;
                boolean isAnimal = entity instanceof AnimalEntity;
                if ((isPlayer && !players) || (isHostile && !hostiles)
                        || (isAnimal && !animals)
                        || (!isPlayer && !isHostile && !isAnimal)) continue;

                double distance = client.player.squaredDistanceTo(entity);
                if (distance > range * range) continue;

                int color = Palette.forModule(module);
                if (healthColor) {
                    float health = Math.max(0.0F, Math.min(1.0F,
                            entity.getHealth() / Math.max(1.0F, entity.getMaxHealth())));
                    int red = Math.round(255.0F * (1.0F - health));
                    int green = Math.round(220.0F * health);
                    color = 0xFF000000 | (red << 16) | (green << 8) | 0x35;
                }

                Box box = entity.getBoundingBox().expand(0.025D)
                        .offset(-camX, -camY, -camZ);
                Render3D.box(context.matrixStack(), lines, box, color, 0.92F);
                if (tracers) {
                    double targetX = (box.minX + box.maxX) * 0.5D;
                    double targetY = box.minY + (box.maxY - box.minY) * 0.62D;
                    double targetZ = (box.minZ + box.maxZ) * 0.5D;
                    Render3D.line(context.matrixStack(), lines, 0.0D, 0.0D, 0.0D,
                            targetX, targetY, targetZ, color, 0.72F);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
