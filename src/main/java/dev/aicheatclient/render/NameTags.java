package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Billboard nameplates for visible living entities. */
public final class NameTags {
    private static boolean registered;

    private NameTags() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(NameTags::render);
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("nametags");
        if (module == null || !module.isEnabled() || context.world() == null
                || context.matrixStack() == null || context.camera() == null
                || context.consumers() == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        double range = Math.max(4.0D, Math.min(96.0D, module.getNumber("range", 32.0D)));
        boolean showHealth = module.getBoolean("health", true);
        boolean showDistance = module.getBoolean("distance", false);
        Vec3d camera = context.camera().getPos();
        TextRenderer renderer = client.textRenderer;

        context.matrixStack().push();
        try {
            for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class,
                    client.player.getBoundingBox().expand(range),
                    candidate -> candidate != client.player && candidate.isAlive()
                            && !candidate.isRemoved() && !candidate.isInvisible()
                            && client.player.canSee(candidate))) {
                if (client.player.squaredDistanceTo(entity) > range * range) continue;
                if (!(entity instanceof PlayerEntity) && entity.getType().getSpawnGroup()
                        != net.minecraft.entity.SpawnGroup.MONSTER
                        && entity.getType().getSpawnGroup() != net.minecraft.entity.SpawnGroup.CREATURE
                        && entity.getType().getSpawnGroup() != net.minecraft.entity.SpawnGroup.WATER_CREATURE
                        && entity.getType().getSpawnGroup() != net.minecraft.entity.SpawnGroup.AMBIENT) continue;

                String name = entity.getDisplayName().getString();
                StringBuilder label = new StringBuilder(name);
                if (showHealth) {
                    label.append("  ").append(Math.round(entity.getHealth())).append("/")
                            .append(Math.round(entity.getMaxHealth())).append(" HP");
                }
                if (showDistance) {
                    label.append("  ").append(String.format(java.util.Locale.ROOT, "%.1fm",
                            Math.sqrt(client.player.squaredDistanceTo(entity))));
                }
                String text = label.toString();
                float width = renderer.getWidth(text);
                Vec3d pos = entity.getPos().add(0.0D, entity.getHeight() + 0.48D, 0.0D)
                        .subtract(camera);

                context.matrixStack().push();
                try {
                    context.matrixStack().translate(pos.x, pos.y, pos.z);
                    context.matrixStack().multiply(context.camera().getRotation());
                    context.matrixStack().scale(-0.025F, -0.025F, 0.025F);
                    renderer.draw(text, -width / 2.0F, 0.0F, 0xFFFFFFFF, true,
                            context.matrixStack().peek().getPositionMatrix(),
                            context.consumers(), TextRenderer.TextLayerType.NORMAL,
                            0x880B1220, LightmapTextureManager.MAX_LIGHT_COORDINATE);
                } finally {
                    context.matrixStack().pop();
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }
}
