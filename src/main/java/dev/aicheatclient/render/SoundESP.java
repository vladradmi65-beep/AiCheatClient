package dev.aicheatclient.render;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Short-lived markers for positional sounds received by the client. */
public final class SoundESP {
    private static final long LIFETIME_NANOS = 3_000_000_000L;
    private static final List<SoundMarker> MARKERS = new ArrayList<>();
    private static boolean registered;

    private SoundESP() { }

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(SoundESP::render);
    }

    /** Called by the network mixin on the client packet thread. */
    public static synchronized void onSoundPacket(PlaySoundS2CPacket packet) {
        if (packet == null) return;
        if (MARKERS.size() >= 64) MARKERS.remove(0);
        String id = packet.getSound().getKey()
                .map(key -> key.getValue().getPath()).orElse("sound");
        MARKERS.add(new SoundMarker(packet.getX(), packet.getY(), packet.getZ(),
                id, System.nanoTime()));
    }

    private static void render(WorldRenderContext context) {
        Module module = ModuleManager.get("soundesp");
        if (module == null || !module.isEnabled() || context.world() == null
                || context.matrixStack() == null || context.camera() == null
                || context.consumers() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        double maxRange = Math.max(4.0D, Math.min(128.0D,
                module.getNumber("range", 48.0D)));
        Vec3d camera = context.camera().getPos();
        int color = Palette.forModule(module);
        long now = System.nanoTime();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        context.matrixStack().push();
        try {
            synchronized (SoundESP.class) {
                Iterator<SoundMarker> iterator = MARKERS.iterator();
                while (iterator.hasNext()) {
                    SoundMarker marker = iterator.next();
                    long age = now - marker.createdAt;
                    if (age >= LIFETIME_NANOS) {
                        iterator.remove();
                        continue;
                    }
                    double dx = marker.x - client.player.getX();
                    double dy = marker.y - client.player.getY();
                    double dz = marker.z - client.player.getZ();
                    double distanceSquared = dx * dx + dy * dy + dz * dz;
                    if (distanceSquared > maxRange * maxRange) continue;

                    double x = marker.x - camera.x;
                    double y = marker.y - camera.y + 0.06D;
                    double z = marker.z - camera.z;
                    double progress = age / (double) LIFETIME_NANOS;
                    double radius = 0.18D + progress * 0.82D;
                    float alpha = (float) (0.92D * (1.0D - progress));
                    Render3D.circle(context.matrixStack(), lines, x, y, z,
                            radius, color, alpha, now * 1.0E-9D, 32);
                    Render3D.circle(context.matrixStack(), lines, x, y + 0.015D, z,
                            radius * 0.62D, color, alpha * 0.55F,
                            -now * 0.8E-9D, 24);
                }
            }
        } finally {
            context.matrixStack().pop();
        }
    }

    private record SoundMarker(double x, double y, double z, String soundId, long createdAt) { }
}
