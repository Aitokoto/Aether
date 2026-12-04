package net.aitokoto.aether.world.generator.noiser;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.generator.AetherGeneratorUtil;
import net.aitokoto.aether.world.noise.BlendedNoiseSampler;
import net.aitokoto.aether.world.noise.NormalNoiseSampler;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.generator.context.NoiseContext;
import org.allaymc.api.world.generator.function.Noiser;

/**
 * Noiser that generates Aether floating island terrain and applies surface rules.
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
public class AetherTerrainNoiser implements Noiser {

    private static final int MIN_Y = 0;
    private static final int MAX_Y = 128;

    // MCJE skylands grid: size_horizontal=2 -> 8 blocks, size_vertical=1 -> 4 blocks
    private static final int GRID_XZ = 8;
    private static final int GRID_Y = 4;
    private static final int GRID_W = 16 / GRID_XZ + 1; // 3
    private static final int GRID_H = MAX_Y / GRID_Y + 1; // 33
    private static final int GRID_D = 16 / GRID_XZ + 1; // 3

    private BlendedNoiseSampler terrainNoise;
    private NormalNoiseSampler surfaceDepthNoise;
    private AetherBiomeSampler biomeSampler;

    @Override
    public void init(String preset) {
        long seed = AetherGeneratorUtil.parseSeed(preset);
        this.terrainNoise = new BlendedNoiseSampler(seed, 0.25, 0.25, 80.0, 160.0, 8.0);
        // Matches MCJE minecraft:surface noise parameters (firstOctave=-6, amplitudes=[1, 1, 1])
        this.surfaceDepthNoise = new NormalNoiseSampler(seed + 6666L, -6, 1.0, 1.0, 1.0);
        this.biomeSampler = new AetherBiomeSampler(seed);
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

        // Step 1: Sample noise on grid points and biomes on MCJE's 4x4 quart grid
        double[][][] densityGrid = sampleDensityGrid(worldBaseX, worldBaseZ);
        BiomeType[][] quartBiomes = sampleQuartBiomes(worldBaseX, worldBaseZ);
        int dimMinHeight = chunk.getDimensionType().getMinHeight();
        int dimMaxHeight = chunk.getDimensionType().getMaxHeight();

        // Step 2: Interpolate and fill terrain
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                var biome = quartBiomes[localX >> 2][localZ >> 2];
                for (int y = dimMinHeight; y <= dimMaxHeight; y++) {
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

    private BiomeType[][] sampleQuartBiomes(int worldBaseX, int worldBaseZ) {
        BiomeType[][] biomes = new BiomeType[4][4];
        for (int qx = 0; qx < 4; qx++) {
            int blockX = worldBaseX + (qx << 2);
            for (int qz = 0; qz < 4; qz++) {
                int blockZ = worldBaseZ + (qz << 2);
                biomes[qx][qz] = this.biomeSampler.sample(blockX, blockZ);
            }
        }
        return biomes;
    }

    private int sampleSurfaceDepth(int worldX, int worldZ) {
        // Matches MCJE SurfaceSystem.getSurfaceDepth: (int)(noise * 2.75 + 3.0 + rand * 0.25)
        double noise = this.surfaceDepthNoise.sample(worldX, 0.0, worldZ);
        return Math.max(1, (int) Math.floor(noise * 2.75 + 3.0));
    }
}
