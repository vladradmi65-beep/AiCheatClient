package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;

/** Draws lightweight boxes around visible dropped item entities. */
public final class ItemESP {
    private static boolean registered;

    private ItemESP() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(ItemESP::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("itemesp");
        if (module == null || !module.isEnabled() || context.world() == null
                || context.matrixStack() == null || context.camera() == null
                || context.consumers() == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        double range = Math.max(4.0D, Math.min(128.0D, module.getNumber("range", 32.0D)));
        boolean tracers = module.getBoolean("tracers", false);
        double camX = context.camera().getPos().x;
        double camY = context.camera().getPos().y;
        double camZ = context.camera().getPos().z;
        int color = Palette.forModule(module);
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            for (ItemEntity item : client.world.getEntitiesByClass(ItemEntity.class,
                    client.player.getBoundingBox().expand(range),
                    candidate -> !candidate.isRemoved() && candidate.isAlive()
                            && !candidate.getStack().isEmpty()
                            && !candidate.isInvisible() && client.player.canSee(candidate))) {
                if (client.player.squaredDistanceTo(item) > range * range) continue;
                Box box = item.getBoundingBox().expand(0.035D)
                        .offset(-camX, -camY, -camZ);
                Render3D.box(context.matrixStack(), lines, box, color, 0.88F);
                if (tracers) {
                    Render3D.line(context.matrixStack(), lines, 0.0D, 0.0D, 0.0D,
                            item.getX() - camX, item.getY() + 0.12D - camY,
                            item.getZ() - camZ, color, 0.65F);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
