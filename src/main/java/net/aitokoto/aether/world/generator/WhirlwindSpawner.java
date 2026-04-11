package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.entity.AetherEntityTypes;
import net.aitokoto.aether.entity.type.EntityWhirlwind;
import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import org.allaymc.api.block.data.BlockFace;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.entity.type.EntityType;
import org.allaymc.api.player.Player;
import org.allaymc.api.world.Dimension;
import org.allaymc.api.world.chunk.Chunk;
import org.allaymc.api.world.data.Difficulty;
import org.allaymc.api.world.gamerule.GameRule;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class WhirlwindSpawner implements Runnable {

    public static final int SPAWN_PERIOD_TICKS = 10;

    private static final int PLAYER_CHUNK_RADIUS = 8;
    private static final int FULL_SPAWN_AREA_CHUNKS = 17 * 17;
    private static final int SURFACE_MONSTER_CAP = 15;
    private static final int MIN_ATTEMPTS_PER_CYCLE = 4;
    private static final int MAX_ATTEMPTS_PER_CYCLE = 32;
    private static final int MAX_SPAWNS_PER_CYCLE = 4;
    private static final int ATTEMPT_CHUNK_DIVISOR = 8;
    private static final int MIN_PLAYER_DISTANCE = 24;
    private static final int MIN_LIGHT_LEVEL = 12;
    private static final int AECHOR_PLANT_WEIGHT = 7;
    private static final int BLUE_SWET_WEIGHT = 6;
    private static final int GOLDEN_SWET_WEIGHT = 6;
    private static final int PASSIVE_WEIGHT = 3;
    private static final int EVIL_WEIGHT = 1;
    private static final int SURFACE_MONSTER_WEIGHT_TOTAL = AECHOR_PLANT_WEIGHT + BLUE_SWET_WEIGHT + GOLDEN_SWET_WEIGHT + PASSIVE_WEIGHT + EVIL_WEIGHT;
    private static final int INVALID_SPAWN_Y = Integer.MIN_VALUE;

    private static final double MIN_PLAYER_DISTANCE_SQUARED = MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE;

    private final Dimension dimension;

    public WhirlwindSpawner(Dimension dimension) {
        this.dimension = dimension;
    }

    @Override
    public void run() {
        if (this.dimension.getPlayers().isEmpty()) {
            return;
        }
        if (!this.dimension.getWorld().getWorldData().<Boolean>getGameRuleValue(GameRule.DO_MOB_SPAWNING)) {
            return;
        }
        if (this.dimension.getWorld().getWorldData().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }

        var eligibleChunkPositions = collectEligibleChunkPositions();
        if (eligibleChunkPositions.isEmpty()) {
            return;
        }

        var loadedEligibleChunks = collectLoadedEligibleChunks(eligibleChunkPositions);
        if (loadedEligibleChunks.isEmpty()) {
            return;
        }

        int whirlwindCount = countWhirlwinds();
        int whirlwindCap = Math.max(1, SURFACE_MONSTER_CAP * eligibleChunkPositions.size() / FULL_SPAWN_AREA_CHUNKS);
        if (whirlwindCount >= whirlwindCap) {
            return;
        }

        int attempts = clamp(loadedEligibleChunks.size() / ATTEMPT_CHUNK_DIVISOR, MIN_ATTEMPTS_PER_CYCLE, MAX_ATTEMPTS_PER_CYCLE);
        int spawnBudget = Math.min(MAX_SPAWNS_PER_CYCLE, whirlwindCap - whirlwindCount);
        int spawned = 0;
        for (int attempt = 0; attempt < attempts && spawned < spawnBudget; attempt++) {
            if (trySpawn(loadedEligibleChunks)) {
                spawned++;
            }
        }
    }

    private boolean trySpawn(List<Chunk> loadedEligibleChunks) {
        var random = ThreadLocalRandom.current();
        var entityType = pickVariant(random);
        if (entityType == null) {
            return false;
        }

        var chunk = loadedEligibleChunks.get(random.nextInt(loadedEligibleChunks.size()));
        int x = (chunk.getX() << 4) + random.nextInt(16);
        int z = (chunk.getZ() << 4) + random.nextInt(16);
        int y = findSpawnY(x, z);

        if (y == INVALID_SPAWN_Y || !isValidSpawnLocation(x, y, z)) {
            return false;
        }

        var whirlwind = entityType.createEntity(EntityInitInfo.builder()
                .dimension(this.dimension)
                .pos(x + 0.5, y, z + 0.5)
                .rot(random.nextDouble(360.0), 0.0)
                .build());
        whirlwind.setAge(ThreadLocalRandom.current().nextInt(whirlwind.getMaxAge() / 2) + 1);
        this.dimension.getEntityManager().addEntity(whirlwind);
        return true;
    }

    private boolean isValidSpawnLocation(int x, int y, int z) {
        if (!this.dimension.getBiome(x, y, z).getBiomeData().tags().contains(AetherBiomeTypes.TAG_AETHER)) {
            return false;
        }

        var lightEngine = this.dimension.getLightEngine();
        int brightness = Math.max(lightEngine.getSkyLight(x, y, z), lightEngine.getBlockLight(x, y, z));
        if (brightness <= MIN_LIGHT_LEVEL) {
            return false;
        }

        if (!canOccupySpawnBlock(x, y, z)) {
            return false;
        }

        double nearestPlayerDistanceSquared = getNearestPlayerDistanceSquared(x + 0.5, y, z + 0.5);
        return nearestPlayerDistanceSquared >= MIN_PLAYER_DISTANCE_SQUARED;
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

    private int findSpawnY(int x, int z) {
        int minY = this.dimension.getDimensionType().getMinHeight();
        for (int groundY = this.dimension.getHeight(x, z); groundY >= minY; groundY--) {
            var ground = this.dimension.getBlockState(x, groundY, z);
            if (!ground.getBlockStateData().collisionShape().isFull(BlockFace.UP)) {
                continue;
            }

            int spawnY = groundY + 1;
            if (canOccupySpawnBlock(x, spawnY, z)) {
                return spawnY;
            }
        }

        return INVALID_SPAWN_Y;
    }

    private boolean canOccupySpawnBlock(int x, int y, int z) {
        var spawnBlock = this.dimension.getBlockState(x, y, z);
        return !spawnBlock.getBlockStateData().hasCollision() &&
               this.dimension.getLiquid(x, y, z).right() == null;
    }

    private List<Vector2ic> collectEligibleChunkPositions() {
        Set<Vector2ic> positions = new HashSet<>();
        for (Player player : this.dimension.getPlayers()) {
            EntityPlayer controlled = player.getControlledEntity();
            if (controlled == null || !controlled.isSpawned()) {
                continue;
            }

            int chunkX = ((int) Math.floor(controlled.getLocation().x())) >> 4;
            int chunkZ = ((int) Math.floor(controlled.getLocation().z())) >> 4;
            for (int offsetX = -PLAYER_CHUNK_RADIUS; offsetX <= PLAYER_CHUNK_RADIUS; offsetX++) {
                for (int offsetZ = -PLAYER_CHUNK_RADIUS; offsetZ <= PLAYER_CHUNK_RADIUS; offsetZ++) {
                    positions.add(new Vector2i(chunkX + offsetX, chunkZ + offsetZ));
                }
            }
        }

        return new ArrayList<>(positions);
    }

    private List<Chunk> collectLoadedEligibleChunks(List<Vector2ic> eligibleChunkPositions) {
        List<Chunk> chunks = new ArrayList<>(eligibleChunkPositions.size());
        var chunkManager = this.dimension.getChunkManager();
        for (var chunkPos : eligibleChunkPositions) {
            if (!chunkManager.isChunkActive(chunkPos.x(), chunkPos.y())) {
                continue;
            }

            var chunk = chunkManager.getChunk(chunkPos.x(), chunkPos.y());
            if (chunk != null) {
                chunks.add(chunk);
            }
        }
        return chunks;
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
        int roll = random.nextInt(SURFACE_MONSTER_WEIGHT_TOTAL);
        if (roll < AECHOR_PLANT_WEIGHT + BLUE_SWET_WEIGHT + GOLDEN_SWET_WEIGHT) {
            return null;
        }

        roll -= AECHOR_PLANT_WEIGHT + BLUE_SWET_WEIGHT + GOLDEN_SWET_WEIGHT;
        return roll < PASSIVE_WEIGHT ? AetherEntityTypes.PASSIVE_WHIRLWIND : AetherEntityTypes.EVIL_WHIRLWIND;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
