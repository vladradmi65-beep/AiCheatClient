package dev.aicheatclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Performance refactor: one world-entity traversal per client tick populates
 * reusable player, mob and nearby lists for render features.
 */
public final class EntityCache {
    private static final int NEARBY_DISTANCE_SQUARED = 64 * 64;
    private static final ArrayList<PlayerEntity> PLAYER_BUFFER = new ArrayList<>(32);
    private static final ArrayList<LivingEntity> MOB_BUFFER = new ArrayList<>(64);
    private static final ArrayList<LivingEntity> NEARBY_BUFFER = new ArrayList<>(64);

    public static final List<PlayerEntity> PLAYERS = Collections.unmodifiableList(PLAYER_BUFFER);
    public static final List<LivingEntity> MOBS = Collections.unmodifiableList(MOB_BUFFER);
    public static final List<LivingEntity> NEARBY = Collections.unmodifiableList(NEARBY_BUFFER);

    private EntityCache() {}

    public static void tick(MinecraftClient client) {
        PLAYER_BUFFER.clear();
        MOB_BUFFER.clear();
        NEARBY_BUFFER.clear();
        if (client.world == null) return;

        PlayerEntity self = client.player;
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity.isRemoved()) continue;
            if (living instanceof PlayerEntity player) PLAYER_BUFFER.add(player);
            else MOB_BUFFER.add(living);

            if (self != null && entity.squaredDistanceTo(self) <= NEARBY_DISTANCE_SQUARED) {
                NEARBY_BUFFER.add(living);
            }
        }
    }

    public static void clear() {
        PLAYER_BUFFER.clear();
        MOB_BUFFER.clear();
        NEARBY_BUFFER.clear();
    }
}