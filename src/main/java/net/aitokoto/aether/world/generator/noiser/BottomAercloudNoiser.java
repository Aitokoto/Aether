package net.aitokoto.aether.world.generator.noiser;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.generator.AetherGeneratorUtil;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.generator.context.NoiseContext;
import org.allaymc.api.world.generator.function.Noiser;

import java.util.Random;

/**
 * Noiser that places the large cold aercloud layer at the bottom of the Aether dimension.
 * Approximates The-Aether's {@code large_aercloud} structure set.
 */
public class BottomAercloudNoiser implements Noiser {

    private static final int MIN_Y = 0;
    private static final int MAX_Y = 128;

    private static final int LARGE_CLOUD_SPACING_CHUNKS = 6;
    private static final int LARGE_CLOUD_SEPARATION_CHUNKS = 3;
    private static final long LARGE_CLOUD_PLACEMENT_SALT = 15_536_586L;
    private static final long LARGE_CLOUD_SHAPE_SALT = 0x41C6_4E6DL;
    private static final int LARGE_CLOUD_RANGE_Y = 32;
    private static final int LARGE_CLOUD_SIZE = 3;
    private static final int LARGE_CLOUD_STEPS = 64;
    private static final int LARGE_CLOUD_REGION_RADIUS = 2;

    private long worldSeed;

    @Override
    public void init(String preset) {
        this.worldSeed = AetherGeneratorUtil.parseSeed(preset);
    }

    @Override
    public boolean apply(NoiseContext noiseContext) {
        UnsafeChunk chunk = noiseContext.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int worldBaseX = chunkX * 16;
        int worldBaseZ = chunkZ * 16;

        BlockState coldAercloud = AetherBlockTypes.COLD_AERCLOUD.getDefaultState();
        placeBottomAerclouds(chunk, chunkX, chunkZ, worldBaseX, worldBaseZ, coldAercloud);

        return true;
    }

    private void placeBottomAerclouds(
            UnsafeChunk chunk,
            int chunkX,
            int chunkZ,
            int worldBaseX,
            int worldBaseZ,
            BlockState aercloud
    ) {
        int regionX = Math.floorDiv(chunkX, LARGE_CLOUD_SPACING_CHUNKS);
        int regionZ = Math.floorDiv(chunkZ, LARGE_CLOUD_SPACING_CHUNKS);

        for (int dx = -LARGE_CLOUD_REGION_RADIUS; dx <= LARGE_CLOUD_REGION_RADIUS; dx++) {
            for (int dz = -LARGE_CLOUD_REGION_RADIUS; dz <= LARGE_CLOUD_REGION_RADIUS; dz++) {
                int candidateRegionX = regionX + dx;
                int candidateRegionZ = regionZ + dz;
                int startChunkX = sampleLargeCloudStartChunk(candidateRegionX, candidateRegionZ, true);
                int startChunkZ = sampleLargeCloudStartChunk(candidateRegionX, candidateRegionZ, false);

                if (Math.abs(startChunkX - chunkX) > LARGE_CLOUD_SPACING_CHUNKS * LARGE_CLOUD_REGION_RADIUS + 4 ||
                    Math.abs(startChunkZ - chunkZ) > LARGE_CLOUD_SPACING_CHUNKS * LARGE_CLOUD_REGION_RADIUS + 4) {
                    continue;
                }

                placeLargeAercloudCandidate(chunk, worldBaseX, worldBaseZ, startChunkX, startChunkZ, aercloud);
            }
        }
    }

    private int sampleLargeCloudStartChunk(int regionX, int regionZ, boolean xAxis) {
        Random random = new Random(AetherGeneratorUtil.mix64(
                this.worldSeed ^ LARGE_CLOUD_PLACEMENT_SALT ^ (xAxis ? 0x51_7E_2AL : 0x61_93_44L)
                ^ ((long) regionX << 32) ^ (regionZ & 0xFFFF_FFFFL)));
        int offset = random.nextInt(LARGE_CLOUD_SPACING_CHUNKS - LARGE_CLOUD_SEPARATION_CHUNKS);
        return (xAxis ? regionX : regionZ) * LARGE_CLOUD_SPACING_CHUNKS + offset;
    }

    private void placeLargeAercloudCandidate(
            UnsafeChunk chunk,
            int worldBaseX,
            int worldBaseZ,
            int startChunkX,
            int startChunkZ,
            BlockState aercloud
    ) {
        Random random = new Random(AetherGeneratorUtil.mix64(
                this.worldSeed ^ LARGE_CLOUD_SHAPE_SALT
                ^ ((long) startChunkX << 32) ^ (startChunkZ & 0xFFFF_FFFFL)));
        boolean direction = random.nextBoolean();
        int initialY = MIN_Y + random.nextInt(LARGE_CLOUD_RANGE_Y);
        int x = startChunkX << 4;
        int y = initialY;
        int z = startChunkZ << 4;
        int xTendency = random.nextInt(3) - 1;
        int zTendency = random.nextInt(3) - 1;

        for (int amount = 0; amount < LARGE_CLOUD_STEPS; amount++) {
            x += random.nextInt(3) - 1 + xTendency;
            y += random.nextInt(10) == 0 ? random.nextInt(3) - 1 : 0;
            z += direction
                    ? random.nextInt(3) - 1 + zTendency
                    : -(random.nextInt(3) - 1 + zTendency);

            int width = random.nextInt(4) + 3 * LARGE_CLOUD_SIZE;
            int height = 2;
            int length = random.nextInt(4) + 3 * LARGE_CLOUD_SIZE;

            placeLargeAercloudBlob(chunk, worldBaseX, worldBaseZ, x, y, z, width, height, length, random, aercloud);
        }
    }

    private void placeLargeAercloudBlob(
            UnsafeChunk chunk,
            int worldBaseX,
            int worldBaseZ,
            int originX,
            int originY,
            int originZ,
            int width,
            int height,
            int length,
            Random random,
            BlockState aercloud
    ) {
        for (int x = originX; x < originX + width; x++) {
            for (int y = originY; y < originY + height; y++) {
                for (int z = originZ; z < originZ + length; z++) {
                    // Roll per-block jitter identically to JE LargeAercloudStructure so RNG stays
                    // chunk-independent across chunk boundaries.
                    int threshold = 4 * LARGE_CLOUD_SIZE + random.nextInt(2);
                    if (Math.abs(x - originX) + Math.abs(y - originY) + Math.abs(z - originZ) >= threshold) continue;
                    if (x < worldBaseX || x >= worldBaseX + 16) continue;
                    if (y < MIN_Y || y >= MAX_Y) continue;
                    if (z < worldBaseZ || z >= worldBaseZ + 16) continue;

                    int localX = x - worldBaseX;
                    int localZ = z - worldBaseZ;
                    if (chunk.getBlockState(localX, y, localZ).getBlockType() == BlockTypes.AIR) {
                        chunk.setBlockState(localX, y, localZ, aercloud);
                    }
                }
            }
        }
    }
}
