package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.noise.BlendedNoiseSampler;
import net.aitokoto.aether.world.noise.SimplexNoise;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.generator.context.NoiseContext;
import org.allaymc.api.world.generator.function.Noiser;

import java.util.Random;

/**
 * Noiser that generates Aether floating island terrain.
 * <p>
 * Uses a faithful reimplementation of MCJE's {@code old_blended_noise} pipeline:
 * - {@link BlendedNoiseSampler} with parameters (0.25, 0.25, 80.0, 160.0, 8.0)
 * - 16-octave legacy Perlin limit noises + 8-octave main blend noise
 * - 684.412 coordinate multiplier with clampedLerp blending
 * <p>
 * Post-processing includes the {@code squeeze} step from MCJE's final_density,
 * which sharpens island edges and thins the profile.
 * <p>
 * Grid-based sampling (8x4x8) with trilinear interpolation matches
 * MCJE's skylands noise settings (size_horizontal=2, size_vertical=1).
 */
public class AetherNoiser implements Noiser {

    private static final int MIN_Y = 0;
    private static final int MAX_Y = 128;
    private static final int BASE_SURFACE_DEPTH = 2;

    // MCJE skylands grid: size_horizontal=2 -> 8 blocks, size_vertical=1 -> 4 blocks
    private static final int GRID_XZ = 8;
    private static final int GRID_Y = 4;
    private static final int GRID_W = 16 / GRID_XZ + 1; // 3
    private static final int GRID_H = MAX_Y / GRID_Y + 1; // 33
    private static final int GRID_D = 16 / GRID_XZ + 1; // 3

    // Large cold-aercloud layer, approximating The-Aether's `large_aercloud`
    // structure set at the bottom of the dimension.
    private static final int LARGE_CLOUD_SPACING_CHUNKS = 6;
    private static final int LARGE_CLOUD_SEPARATION_CHUNKS = 3;
    private static final long LARGE_CLOUD_PLACEMENT_SALT = 15_536_586L;
    private static final long LARGE_CLOUD_SHAPE_SALT = 0x41C6_4E6DL;
    private static final int LARGE_CLOUD_RANGE_Y = 32;
    private static final int LARGE_CLOUD_SIZE = 3;
    private static final int LARGE_CLOUD_STEPS = 64;
    private static final int LARGE_CLOUD_REGION_RADIUS = 2;

    // Blended noise for main terrain (replaces SimplexNoise-based terrain)
    private long worldSeed;
    private BlendedNoiseSampler terrainNoise;
    private SimplexNoise surfaceDepthNoise;
    private AetherBiomeSampler biomeSampler;

    @Override
    public void init(String preset) {
        long seed = parseSeed(preset);
        this.worldSeed = seed;
        this.terrainNoise = new BlendedNoiseSampler(seed, 0.25, 0.25, 80.0, 160.0, 8.0);
        this.surfaceDepthNoise = new SimplexNoise(seed + 6666L);
        this.biomeSampler = new AetherBiomeSampler(seed);
    }

    private static long parseSeed(String preset) {
        if (preset != null && !preset.isBlank()) {
            for (var entry : preset.split("[,;]")) {
                var parts = entry.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equalsIgnoreCase("seed")) {
                    try {
                        return Long.parseLong(parts[1].trim());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return 0L;
    }

    @Override
    public boolean apply(NoiseContext noiseContext) {
        UnsafeChunk chunk = noiseContext.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int worldBaseX = chunkX * 16;
        int worldBaseZ = chunkZ * 16;

        BlockState holystone = AetherBlockTypes.HOLYSTONE.getDefaultState();
        BlockState grassBlock = AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();
        BlockState dirt = AetherBlockTypes.AETHER_DIRT.getDefaultState();
        BlockState air = BlockTypes.AIR.getDefaultState();

        // Step 1: Sample noise on grid points
        double[][][] densityGrid = sampleDensityGrid(worldBaseX, worldBaseZ);

        // Step 2: Interpolate and fill terrain
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                var biome = AetherBiomeTypes.fromRegion(this.biomeSampler.sample(worldBaseX + localX, worldBaseZ + localZ));
                for (int y = chunk.getDimensionInfo().minHeight(); y <= chunk.getDimensionInfo().maxHeight(); y++) {
                    chunk.setBiome(localX, y, localZ, biome);
                }

                int gridX = localX / GRID_XZ;
                int gridZ = localZ / GRID_XZ;
                double fracX = (double) (localX % GRID_XZ) / GRID_XZ;
                double fracZ = (double) (localZ % GRID_XZ) / GRID_XZ;

                for (int y = MIN_Y; y < MAX_Y; y++) {
                    int gridY = y / GRID_Y;
                    double fracY = (double) (y % GRID_Y) / GRID_Y;

                    double density = trilinearInterp(densityGrid,
                            gridX, gridY, gridZ, fracX, fracY, fracZ);

                    // squeeze: MCJE final_density post-processing
                    // Sharpens edges and thins island profiles
                    double v = Math.max(-1.0, Math.min(1.0, density));
                    density = v / 2.0 - v * v * v / 24.0;

                    if (density > 0) {
                        chunk.setBlockState(localX, y, localZ, holystone);
                    }
                }
            }
        }

        // Step 3: Apply surface rules
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                applySurfaceRules(chunk, localX, localZ, worldBaseX + localX, worldBaseZ + localZ, holystone, grassBlock, dirt, air);
            }
        }

        // Step 4: Bottom large aercloud layer
        BlockState coldAercloud = AetherBlockTypes.COLD_AERCLOUD.getDefaultState();
        placeBottomAerclouds(chunk, chunkX, chunkZ, worldBaseX, worldBaseZ, coldAercloud);

        return true;
    }

    private double[][][] sampleDensityGrid(int worldBaseX, int worldBaseZ) {
        double[][][] grid = new double[GRID_W][GRID_H][GRID_D];

        for (int gx = 0; gx < GRID_W; gx++) {
            for (int gz = 0; gz < GRID_D; gz++) {
                int worldX = worldBaseX + gx * GRID_XZ;
                int worldZ = worldBaseZ + gz * GRID_XZ;

                for (int gy = 0; gy < GRID_H; gy++) {
                    int worldY = gy * GRID_Y;
                    grid[gx][gy][gz] = sampleDensity(worldX, worldY, worldZ);
                }
            }
        }

        return grid;
    }

    private static double trilinearInterp(double[][][] grid,
                                           int gx, int gy, int gz,
                                           double fx, double fy, double fz) {
        int gx1 = Math.min(gx + 1, GRID_W - 1);
        int gy1 = Math.min(gy + 1, GRID_H - 1);
        int gz1 = Math.min(gz + 1, GRID_D - 1);

        double c000 = grid[gx][gy][gz];
        double c100 = grid[gx1][gy][gz];
        double c010 = grid[gx][gy1][gz];
        double c110 = grid[gx1][gy1][gz];
        double c001 = grid[gx][gy][gz1];
        double c101 = grid[gx1][gy][gz1];
        double c011 = grid[gx][gy1][gz1];
        double c111 = grid[gx1][gy1][gz1];

        double c00 = c000 + (c100 - c000) * fx;
        double c10 = c010 + (c110 - c010) * fx;
        double c01 = c001 + (c101 - c001) * fx;
        double c11 = c011 + (c111 - c011) * fx;

        double c0 = c00 + (c10 - c00) * fy;
        double c1 = c01 + (c11 - c01) * fy;

        return c0 + (c1 - c0) * fz;
    }

    private double sampleDensity(int x, int y, int z) {
        double noiseVal = terrainNoise.sample(x, y, z);

        // MCJE density function (from skylands.json noise_router):
        // -0.15 + gradBottom * (-0.1 + gradTop * (noise + 0.07))
        double gradBottom = Math.max(0.0, Math.min(1.0, (y - 8.0) / (40.0 - 8.0)));
        double gradTop = Math.max(0.0, Math.min(1.0, 1.0 - (y - 56.0) / (128.0 - 56.0)));

        return -0.15 + gradBottom * (-0.1 + gradTop * (noiseVal + 0.07));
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
        Random random = new Random(mix64(this.worldSeed ^ LARGE_CLOUD_PLACEMENT_SALT ^ (xAxis ? 0x51_7E_2AL : 0x61_93_44L)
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
        Random random = new Random(mix64(this.worldSeed ^ LARGE_CLOUD_SHAPE_SALT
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
            int threshold = 4 * LARGE_CLOUD_SIZE + random.nextInt(2);

            placeLargeAercloudBlob(chunk, worldBaseX, worldBaseZ, x, y, z, width, height, length, threshold, aercloud);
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
            int threshold,
            BlockState aercloud
    ) {
        for (int x = originX; x < originX + width; x++) {
            if (x < worldBaseX || x >= worldBaseX + 16) {
                continue;
            }

            for (int y = originY; y < originY + height; y++) {
                if (y < MIN_Y || y >= MAX_Y) {
                    continue;
                }

                for (int z = originZ; z < originZ + length; z++) {
                    if (z < worldBaseZ || z >= worldBaseZ + 16) {
                        continue;
                    }

                    if (Math.abs(x - originX) + Math.abs(y - originY) + Math.abs(z - originZ) >= threshold) {
                        continue;
                    }

                    int localX = x - worldBaseX;
                    int localZ = z - worldBaseZ;
                    if (chunk.getBlockState(localX, y, localZ).getBlockType() == BlockTypes.AIR) {
                        chunk.setBlockState(localX, y, localZ, aercloud);
                    }
                }
            }
        }
    }

    private void applySurfaceRules(
            UnsafeChunk chunk, int localX, int localZ,
            int worldX, int worldZ,
            BlockState holystone, BlockState grassBlock, BlockState dirt, BlockState air
    ) {
        int stoneDepthAbove = Integer.MAX_VALUE;
        int surfaceDepth = sampleSurfaceDepth(worldX, worldZ);

        for (int y = MAX_Y - 1; y >= MIN_Y; y--) {
            BlockState current = chunk.getBlockState(localX, y, localZ);
            if (current.getBlockType() == BlockTypes.AIR || current.getBlockType() == BlockTypes.WATER) {
                stoneDepthAbove = 0;
                continue;
            }

            if (current.getBlockType() != AetherBlockTypes.HOLYSTONE) {
                stoneDepthAbove = Integer.MAX_VALUE;
                continue;
            }

            BlockState above = y + 1 < MAX_Y ? chunk.getBlockState(localX, y + 1, localZ) : air;
            if (stoneDepthAbove == 0) {
                chunk.setBlockState(localX, y, localZ, above.getBlockType() == BlockTypes.WATER ? dirt : grassBlock);
            } else if (stoneDepthAbove <= surfaceDepth) {
                chunk.setBlockState(localX, y, localZ, dirt);
            }

            stoneDepthAbove++;
        }
    }

    private int sampleSurfaceDepth(int worldX, int worldZ) {
        double noise = this.surfaceDepthNoise.noise(worldX * 0.0625, worldZ * 0.0625, 0.0);
        int extraDepth = (int) Math.floor((noise + 1.0) * 1.5);
        return BASE_SURFACE_DEPTH + Math.max(0, Math.min(2, extraDepth));
    }

    private static long mix64(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
