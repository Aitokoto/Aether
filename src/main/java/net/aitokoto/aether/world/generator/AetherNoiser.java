package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.noise.SimplexNoise;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.biome.BiomeTypes;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.generator.context.NoiseContext;
import org.allaymc.api.world.generator.function.Noiser;

/**
 * Noiser that generates Aether floating island terrain.
 * <p>
 * Uses a blended noise approach inspired by MCJE's old_blended_noise:
 * - Two low-frequency "limit" noises define different terrain shapes
 * - A medium-frequency "main" noise blends between them, adding surface roughness
 * - The blend amplitude is scaled down to avoid chaotic terrain
 * <p>
 * Grid-based sampling (8x4x8) with trilinear interpolation matches
 * MCJE's skylands noise settings (size_horizontal=2, size_vertical=1).
 * <p>
 * MCJE's BlendedNoise includes a 684.412 internal multiplier and 16-octave Perlin
 * noise, producing features across many scales. Our Simplex implementation compensates
 * by using adjusted frequencies and 8 octaves with higher persistence (0.6) to create
 * similar multi-scale detail: islands ~50-80 blocks across with irregular "layered" surfaces.
 */
public class AetherNoiser implements Noiser {

    // Noise frequencies adjusted to account for MCJE's 684.412 internal multiplier.
    // Limit noises: define island shapes at ~60-80 block scale
    private static final double LIMIT_XZ_FREQ = 0.0125;  // ~1/80, island-scale features
    private static final double LIMIT_Y_FREQ = 0.0075;   // ~1/133, slightly faster Y for layering
    private static final int LIMIT_OCTAVES = 8;
    private static final double LIMIT_PERSISTENCE = 0.6;

    // Main noise: controls blend transitions at ~25-block scale
    private static final double MAIN_XZ_FREQ = 0.04;
    private static final double MAIN_Y_FREQ = 0.08;
    private static final int MAIN_OCTAVES = 3;
    private static final double MAIN_PERSISTENCE = 0.5;

    // Controls how much the blend affects terrain shape.
    // 0 = smooth single-noise, 1 = full chaotic blend.
    private static final double BLEND_STRENGTH = 0.35;

    private static final int MIN_Y = 0;
    private static final int MAX_Y = 128;
    private static final int SURFACE_DEPTH = 3;

    // MCJE skylands grid: size_horizontal=2 -> 8 blocks, size_vertical=1 -> 4 blocks
    private static final int GRID_XZ = 8;
    private static final int GRID_Y = 4;
    private static final int GRID_W = 16 / GRID_XZ + 1; // 3
    private static final int GRID_H = MAX_Y / GRID_Y + 1; // 33
    private static final int GRID_D = 16 / GRID_XZ + 1; // 3

    // Bottom aercloud band parameters.
    // Uses zero-crossing technique: |noise| < BAND_WIDTH creates natural elongated bands.
    private static final double CLOUD_FREQ = 0.006;        // ~167 block period, gentler curves
    private static final double CLOUD_BAND_WIDTH = 0.13;  // wider bands (~22 blocks wide)
    private static final double CLOUD_BREAK_FREQ = 0.05;  // high-freq breakup noise to fragment bands
    private static final double CLOUD_BREAK_THRESHOLD = 0.15; // more aggressive breakup to separate bands
    private static final int CLOUD_BASE_Y = 2;
    private static final int CLOUD_MAX_Y = 24;
    private static final int CLOUD_THICKNESS = 1;

    // Three noise fields for blended noise
    private SimplexNoise minLimitNoise;
    private SimplexNoise maxLimitNoise;
    private SimplexNoise mainNoise;
    // Separate noise for bottom aercloud bands
    private SimplexNoise bottomCloudNoise;
    private SimplexNoise cloudYNoise;
    private SimplexNoise cloudBreakNoise;

    @Override
    public void init(String preset) {
        long seed = parseSeed(preset);
        this.minLimitNoise = new SimplexNoise(seed + 1337L);
        this.maxLimitNoise = new SimplexNoise(seed + 7331L);
        this.mainNoise = new SimplexNoise(seed + 42L);
        this.bottomCloudNoise = new SimplexNoise(seed + 9999L);
        this.cloudYNoise = new SimplexNoise(seed + 8888L);
        this.cloudBreakNoise = new SimplexNoise(seed + 7777L);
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
                for (int y = chunk.getDimensionInfo().minHeight(); y <= chunk.getDimensionInfo().maxHeight(); y++) {
                    chunk.setBiome(localX, y, localZ, BiomeTypes.PLAINS);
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

                    if (density > 0) {
                        chunk.setBlockState(localX, y, localZ, holystone);
                    }
                }
            }
        }

        // Step 3: Apply surface rules
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                applySurfaceRules(chunk, localX, localZ, holystone, grassBlock, dirt, air);
            }
        }

        // Step 4: Bottom aercloud bands (noise-based, seamless across chunks)
        BlockState coldAercloud = AetherBlockTypes.COLD_AERCLOUD.getDefaultState();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int worldX = worldBaseX + localX;
                int worldZ = worldBaseZ + localZ;
                placeBottomAercloud(chunk, localX, localZ, worldX, worldZ, coldAercloud);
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
        // Limit noise coordinates for island shapes (~60-80 block features)
        double lx = x * LIMIT_XZ_FREQ;
        double ly = y * LIMIT_Y_FREQ;
        double lz = z * LIMIT_XZ_FREQ;

        double minLimit = minLimitNoise.octaveNoise(lx, ly, lz, LIMIT_OCTAVES, LIMIT_PERSISTENCE);
        double maxLimit = maxLimitNoise.octaveNoise(lx, ly, lz, LIMIT_OCTAVES, LIMIT_PERSISTENCE);

        // Main noise coordinates for blend control (~25 block features)
        double mx = x * MAIN_XZ_FREQ;
        double my = y * MAIN_Y_FREQ;
        double mz = z * MAIN_XZ_FREQ;

        double main = mainNoise.octaveNoise(mx, my, mz, MAIN_OCTAVES, MAIN_PERSISTENCE);

        // Controlled blend: use average as base, add scaled roughness
        double base = (minLimit + maxLimit) * 0.5;
        double diff = (maxLimit - minLimit) * 0.5;
        double t = Math.max(0.0, Math.min(1.0, (main + 1.0) / 2.0));
        double noiseVal = base + diff * (2.0 * t - 1.0) * BLEND_STRENGTH;

        // MCJE density function (from skylands.json noise_router):
        // -0.15 + gradBottom * (-0.1 + gradTop * (noise + 0.07))
        double gradBottom = Math.max(0.0, Math.min(1.0, (y - 8.0) / (40.0 - 8.0)));
        double gradTop = Math.max(0.0, Math.min(1.0, 1.0 - (y - 56.0) / (128.0 - 56.0)));

        return -0.15 + gradBottom * (-0.1 + gradTop * (noiseVal + 0.07));
    }

    /**
     * Places bottom aercloud blocks using zero-crossing band technique with breakup noise.
     * |noise| < BAND_WIDTH produces thin elongated bands; a high-frequency breakup noise
     * fragments them into scattered strips with height variation between bands.
     */
    private void placeBottomAercloud(UnsafeChunk chunk, int localX, int localZ,
                                     int worldX, int worldZ, BlockState aercloud) {
        double bandNoise = bottomCloudNoise.noise(worldX * CLOUD_FREQ, worldZ * CLOUD_FREQ, 0);
        if (Math.abs(bandNoise) >= CLOUD_BAND_WIDTH) return;

        // High-frequency breakup: remove ~30% of band area for fragmented look
        double breakNoise = cloudBreakNoise.noise(worldX * CLOUD_BREAK_FREQ, worldZ * CLOUD_BREAK_FREQ, 0);
        if (breakNoise > CLOUD_BREAK_THRESHOLD) return;

        // Vary Y position per-column using low frequency noise.
        // 0.008 freq: within one band (~22 blocks) height varies ~1-2 blocks (flat),
        // but between bands (~83 blocks apart) height differs ~5-8 blocks.
        double yNoise = cloudYNoise.noise(worldX * 0.008, worldZ * 0.008, 0);
        int baseY = CLOUD_BASE_Y + (int) ((yNoise + 1.0) * 0.5 * (CLOUD_MAX_Y - CLOUD_BASE_Y));

        for (int dy = 0; dy < CLOUD_THICKNESS; dy++) {
            int y = baseY + dy;
            if (y < 0 || y >= MAX_Y) continue;
            if (chunk.getBlockState(localX, y, localZ).getBlockType() == BlockTypes.AIR) {
                chunk.setBlockState(localX, y, localZ, aercloud);
            }
        }
    }

    private void applySurfaceRules(
            UnsafeChunk chunk, int localX, int localZ,
            BlockState holystone, BlockState grassBlock, BlockState dirt, BlockState air
    ) {
        for (int y = MAX_Y - 1; y >= MIN_Y; y--) {
            BlockState current = chunk.getBlockState(localX, y, localZ);
            if (current.getBlockType() != AetherBlockTypes.HOLYSTONE) {
                continue;
            }

            BlockState above = (y + 1 < MAX_Y)
                    ? chunk.getBlockState(localX, y + 1, localZ)
                    : air;

            if (above.getBlockType() == BlockTypes.AIR) {
                chunk.setBlockState(localX, y, localZ, grassBlock);

                for (int d = 1; d <= SURFACE_DEPTH; d++) {
                    int dy = y - d;
                    if (dy < MIN_Y) break;
                    BlockState below = chunk.getBlockState(localX, dy, localZ);
                    if (below.getBlockType() == AetherBlockTypes.HOLYSTONE) {
                        chunk.setBlockState(localX, dy, localZ, dirt);
                    }
                }
            }
        }
    }
}
