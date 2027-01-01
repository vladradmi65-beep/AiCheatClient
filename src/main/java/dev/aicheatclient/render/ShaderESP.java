package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

/** Multi-layer shader-style outline for visible living entities. */
public final class ShaderESP {
    private static boolean registered;

    private ShaderESP() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(ShaderESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("shaderesp");
        if (module == null || !module.isEnabled() || context.world() == null
                || context.matrixStack() == null || context.camera() == null
                || context.consumers() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        double range = Math.max(4.0D, Math.min(96.0D,
                module.getNumber("range", 32.0D)));
        double camX = context.camera().getPos().x;
        double camY = context.camera().getPos().y;
        double camZ = context.camera().getPos().z;
        int color = Palette.forModule(module);
        double phase = System.nanoTime() * 1.0E-9D;
        float pulse = 0.72F + 0.20F * (float) Math.sin(phase * 2.4D);
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                    client.player.getBoundingBox().expand(range),
                    candidate -> candidate != client.player && candidate.isAlive()
                            && !candidate.isRemoved() && !candidate.isInvisible()
                            && client.player.canSee(candidate))) {
                if (client.player.squaredDistanceTo(entity) > range * range) continue;
                if (!module.getBoolean("players", true) && entity instanceof PlayerEntity) continue;
                Box box = entity.getBoundingBox().offset(-camX, -camY, -camZ);
                Render3D.box(context.matrixStack(), lines, box.expand(0.10D),
                        color, 0.13F * pulse);
                Render3D.box(context.matrixStack(), lines, box.expand(0.055D),
                        color, 0.32F * pulse);
                Render3D.box(context.matrixStack(), lines, box,
                        color, 0.90F * pulse);
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
