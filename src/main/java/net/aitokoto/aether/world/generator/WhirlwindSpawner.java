package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.entity.AetherEntityTypes;
import net.aitokoto.aether.entity.type.EntityWhirlwind;
import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.entity.type.EntityType;
import org.allaymc.api.player.Player;
import org.allaymc.api.world.Dimension;
import org.allaymc.api.world.chunk.Chunk;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WhirlwindSpawner implements Runnable{

    public static final int SPAWN_PERIOD_TICKS = 40;

    private static final int MAX_ATTEMPTS_PER_CYCLE = 4;
    private static final int MAX_SPAWNS_PER_CYCLE = 1;
    private static final int MIN_PLAYER_DISTANCE = 24;
    private static final int MAX_PLAYER_DISTANCE = 96;
    private static final int NEARBY_WHIRLWIND_RADIUS = 16;
    private static final int CHUNKS_PER_WHIRLWIND = 32;
    private static final int MIN_WHIRLWIND_CAP = 1;
    private static final int MAX_WHIRLWIND_CAP = 6;
    private static final int PASSIVE_WEIGHT = 3;
    private static final int EVIL_WEIGHT = 1;
    private static final int MIN_LIGHT_LEVEL = 12;

    private static final double MIN_PLAYER_DISTANCE_SQUARED = MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE;
    private static final double MAX_PLAYER_DISTANCE_SQUARED = MAX_PLAYER_DISTANCE * MAX_PLAYER_DISTANCE;
    private static final double NEARBY_WHIRLWIND_RADIUS_SQUARED = NEARBY_WHIRLWIND_RADIUS * NEARBY_WHIRLWIND_RADIUS;

    private final Dimension dimension;

    public WhirlwindSpawner(Dimension dimension) {
        this.dimension = dimension;
    }

    @Override
    public void run() {
        var activeChunks = this.dimension.getChunkManager().getLoadedChunks().stream()
                .filter(chunk -> this.dimension.getChunkManager().isChunkActive(chunk.getX(), chunk.getZ()))
                .toList();
        if (activeChunks.isEmpty() || this.dimension.getPlayers().isEmpty()) {
            return;
        }

        int whirlwindCount = countWhirlwinds();
        int whirlwindCap = clamp(activeChunks.size() / CHUNKS_PER_WHIRLWIND, MIN_WHIRLWIND_CAP, MAX_WHIRLWIND_CAP);
        if (whirlwindCount >= whirlwindCap) {
            return;
        }

        int spawned = 0;
        for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_CYCLE && spawned < MAX_SPAWNS_PER_CYCLE; attempt++) {
            if (trySpawn(activeChunks)) {
                spawned++;
            }
        }
    }

    private boolean trySpawn(List<Chunk> activeChunks) {
        var random = ThreadLocalRandom.current();
        var chunk = activeChunks.get(random.nextInt(activeChunks.size()));
        int x = (chunk.getX() << 4) + random.nextInt(16);
        int z = (chunk.getZ() << 4) + random.nextInt(16);
        int y = this.dimension.getHeight(x, z) + 1;

        if (!isValidSpawnLocation(x, y, z)) {
            return false;
        }

        var entityType = pickVariant(random);
        var whirlwind = entityType.createEntity(EntityInitInfo.builder()
                .dimension(this.dimension)
                .pos(x + 0.5, y, z + 0.5)
                .rot(random.nextDouble(360.0), 0.0)
                .build());
        var initialAge = ThreadLocalRandom.current().nextInt(whirlwind.getMaxAge()) + 1;
        whirlwind.setAge(initialAge);
        this.dimension.getEntityManager().addEntity(whirlwind);
        return true;
    }

    private boolean isValidSpawnLocation(int x, int y, int z) {
        if (!this.dimension.getBiome(x, y, z).getBiomeData().tags().contains(AetherBiomeTypes.TAG_AETHER)) {
            return false;
        }
        if (!this.dimension.canPosSeeSky(x, y, z)) {
            return false;
        }

        var lightEngine = this.dimension.getLightEngine();
        int brightness = Math.max(lightEngine.getSkyLight(x, y, z), lightEngine.getBlockLight(x, y, z));
        if (brightness <= MIN_LIGHT_LEVEL) {
            return false;
        }

        var ground = this.dimension.getBlockState(x, y - 1, z);
        if (!ground.getBlockStateData().isSolid()) {
            return false;
        }
        if (this.dimension.getBlockState(x, y, z).getBlockType() != BlockTypes.AIR) {
            return false;
        }
        if (this.dimension.getBlockState(x, y + 1, z).getBlockType() != BlockTypes.AIR) {
            return false;
        }

        double nearestPlayerDistanceSquared = getNearestPlayerDistanceSquared(x + 0.5, y, z + 0.5);
        if (nearestPlayerDistanceSquared < MIN_PLAYER_DISTANCE_SQUARED ||
            nearestPlayerDistanceSquared > MAX_PLAYER_DISTANCE_SQUARED) {
            return false;
        }

        return !hasNearbyWhirlwind(x + 0.5, y, z + 0.5);
    }

    private double getNearestPlayerDistanceSquared(double x, double y, double z) {
        double nearest = Double.MAX_VALUE;
        for (Player player : this.dimension.getPlayers()) {
            EntityPlayer controlled = player.getControlledEntity();
            if (controlled == null || !controlled.isSpawned()) {
                continue;
            }

            var location = controlled.getLocation();
            double dx = location.x() - x;
            double dy = location.y() - y;
            double dz = location.z() - z;
            double distanceSquared = dx * dx + dy * dy + dz * dz;
            if (distanceSquared < nearest) {
                nearest = distanceSquared;
            }
        }
        return nearest;
    }

    private boolean hasNearbyWhirlwind(double x, double y, double z) {
        for (Entity entity : this.dimension.getEntities().values()) {
            if (!(entity instanceof EntityWhirlwind)) {
                continue;
            }

            var location = entity.getLocation();
            double dx = location.x() - x;
            double dy = location.y() - y;
            double dz = location.z() - z;
            if (dx * dx + dy * dy + dz * dz <= NEARBY_WHIRLWIND_RADIUS_SQUARED) {
                return true;
            }
        }
        return false;
    }

    private int countWhirlwinds() {
        int count = 0;
        for (Entity entity : this.dimension.getEntities().values()) {
            if (entity instanceof EntityWhirlwind) {
                count++;
            }
        }
        return count;
    }

    private static EntityType<EntityWhirlwind> pickVariant(ThreadLocalRandom random) {
        return random.nextInt(PASSIVE_WEIGHT + EVIL_WEIGHT) < PASSIVE_WEIGHT
                ? AetherEntityTypes.PASSIVE_WHIRLWIND
                : AetherEntityTypes.EVIL_WHIRLWIND;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
