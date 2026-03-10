package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.feature.tree.CrystalTreeFeature;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import net.aitokoto.aether.world.feature.tree.SkyrootTreeFeature;
import net.aitokoto.aether.world.noise.SimplexNoise;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;
import org.allaymc.api.world.generator.function.Populator;

import java.util.Random;

/**
 * Populator for the Aether dimension.
 * Places quicksoil shelves, ores, trees, aerclouds, crystal islands,
 * water springs, lakes, and large bottom aerclouds.
 */
public class AetherPopulator implements Populator {

    private static final int MIN_Y = 0;
    private static final int MAX_Y = 127;
    private static final int TREE_VERTICAL_BOUNDS = 4;
    private static final int TREE_SAMPLE_SPACING = 4;
    private static final int TREE_LAYER_ATTEMPT_FACTOR = 4;

    private static final long QUICKSOIL_SALT = 0x11A3_4F2DL;
    private static final long LAKE_SALT = 0x24C8_75B1L;
    private static final long SPRING_SALT = 0x39D1_62E4L;
    private static final long ORE_SALT = 0x4AB7_90F3L;
    private static final long TREE_SALT = 0x58E2_14C7L;
    private static final long SURFACE_VEGETATION_SALT = 0x63A5_27DEL;
    private static final long AERCLOUD_SALT = 0x6CF9_5AA2L;
    private static final long CRYSTAL_ISLAND_SALT = 0x7D04_C31BL;

    private static final double GRASS_NOISE_THRESHOLD = -0.8;
    private static final int PATCH_VERTICAL_BOUNDS = 4;
    private static final int GRASS_PATCH_TRIES = 32;
    private static final int FLOWER_PATCH_TRIES = 64;
    private static final int TALL_GRASS_PATCH_TRIES = 96;
    private static final int PATCH_XZ_SPREAD = 7;
    private static final int PATCH_Y_SPREAD = 3;
    private static final SimplexNoise VEGETATION_DENSITY_NOISE = new SimplexNoise(2345L);

    private final long worldSeed;
    private final AetherBiomeSampler biomeSampler;

    private SkyrootTreeFeature skyrootTree;
    private GoldenOakTreeFeature goldenOakTree;
    private CrystalTreeFeature crystalTree;

    public AetherPopulator(long seed) {
        this.worldSeed = seed;
        this.biomeSampler = new AetherBiomeSampler(seed);
    }

    public void setTreeFeatures(SkyrootTreeFeature skyroot, GoldenOakTreeFeature goldenOak, CrystalTreeFeature crystal) {
        this.skyrootTree = skyroot;
        this.goldenOakTree = goldenOak;
        this.crystalTree = crystal;
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        WorldFeatureContext featureContext = new WorldFeatureContext(context.getChunkSource());

        // 1. Quicksoil Shelves
        generateQuicksoilShelves(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, QUICKSOIL_SALT));

        // 2. Lakes (before ores, matching MCJE generation order)
        generateLakes(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, LAKE_SALT));

        // 3. Water Springs
        generateSprings(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, SPRING_SALT));

        // 4. Ores
        generateOres(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, ORE_SALT));

        // 5. Trees (internal biome-driven density; actual chunk biome stays PLAINS for now)
        generateTrees(featureContext, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, TREE_SALT));

        // 6. Surface vegetation patches (grass, flowers, berry bushes)
        generateSurfaceVegetation(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, SURFACE_VEGETATION_SALT));

        // 7. Aerclouds (small floating clouds)
        generateAerclouds(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, AERCLOUD_SALT));

        // 8. Crystal Islands
        generateCrystalIslands(context, featureContext, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, CRYSTAL_ISLAND_SALT));

        return true;
    }

    // ---- Quicksoil Shelves ----
    // MCJE ShelfFeature: scans for overhangs (air with grass above) and places quicksoil disks

    private static final double SHELF_RADIUS_SQ = 12.0; // radius ~3.464 = sqrt(12)
    private static final int SHELF_RADIUS = 4; // ceil(sqrt(12))

    private void generateQuicksoilShelves(PopulateContext context, int baseX, int baseZ, Random random) {
        if (random.nextInt(5) != 0) return;

        BlockState quicksoil = AetherBlockTypes.QUICKSOIL.getDefaultState();

        for (int x = baseX; x < baseX + 16; x++) {
            for (int z = baseZ; z < baseZ + 16; z++) {
                for (int y = 0; y < 48; y++) {
                    // Check for overhang: current=air, above=grass, 2 above=air
                    if (context.getBlockState(x, y, z).getBlockType() != BlockTypes.AIR) continue;
                    if (context.getBlockState(x, y + 1, z).getBlockType() != AetherBlockTypes.AETHER_GRASS_BLOCK) continue;
                    if (context.getBlockState(x, y + 2, z).getBlockType() != BlockTypes.AIR) continue;

                    // Place quicksoil disk at this position
                    placeDisk(context, quicksoil, x, y, z);
                    break; // Only one shelf per column
                }
            }
        }
    }

    private void placeDisk(PopulateContext context, BlockState block, int cx, int cy, int cz) {
        for (int dx = -SHELF_RADIUS; dx <= SHELF_RADIUS; dx++) {
            for (int dz = -SHELF_RADIUS; dz <= SHELF_RADIUS; dz++) {
                if (dx * dx + dz * dz > SHELF_RADIUS_SQ) continue;
                int x = cx + dx;
                int z = cz + dz;
                if (context.getBlockState(x, cy, z).getBlockType() == BlockTypes.AIR) {
                    context.setBlockState(x, cy, z, block);
                }
            }
        }
    }

    // ---- Ores ----

    private void generateOres(PopulateContext context, int baseX, int baseZ, Random random) {
        // Aether Dirt ore: size=33, count=20, Y=0-128
        for (int i = 0; i < 20; i++) {
            generateOreVein(context, baseX + random.nextInt(16), random.nextInt(128),
                    baseZ + random.nextInt(16), AetherBlockTypes.AETHER_DIRT.getDefaultState(), 33, random);
        }

        // Icestone ore: size=32, count=10, Y=0-128
        for (int i = 0; i < 10; i++) {
            generateOreVein(context, baseX + random.nextInt(16), random.nextInt(128),
                    baseZ + random.nextInt(16), AetherBlockTypes.ICESTONE.getDefaultState(), 32, random);
        }
    }

    private void generateOreVein(PopulateContext context, int x, int y, int z,
                                 BlockState ore, int size, Random random) {
        float angle = random.nextFloat() * (float) Math.PI;
        double x1 = x + Math.sin(angle) * size / 8.0;
        double x2 = x - Math.sin(angle) * size / 8.0;
        double z1 = z + Math.cos(angle) * size / 8.0;
        double z2 = z - Math.cos(angle) * size / 8.0;
        double y1 = y + random.nextInt(3) - 2;
        double y2 = y + random.nextInt(3) - 2;

        for (int i = 0; i < size; i++) {
            double t = (double) i / (double) size;
            double cx = x1 + (x2 - x1) * t;
            double cy = y1 + (y2 - y1) * t;
            double cz = z1 + (z2 - z1) * t;
            double radius = (Math.sin(t * Math.PI) + 1.0) * random.nextDouble() * size / 32.0 + 0.5;

            int minX = (int) Math.floor(cx - radius);
            int maxX = (int) Math.floor(cx + radius);
            int minY = (int) Math.floor(cy - radius);
            int maxY = (int) Math.floor(cy + radius);
            int minZ = (int) Math.floor(cz - radius);
            int maxZ = (int) Math.floor(cz + radius);

            for (int bx = minX; bx <= maxX; bx++) {
                double dx = (bx + 0.5 - cx) / radius;
                if (dx * dx >= 1.0) continue;
                for (int by = minY; by <= maxY; by++) {
                    if (by < MIN_Y || by > MAX_Y) continue;
                    double dy = (by + 0.5 - cy) / radius;
                    if (dx * dx + dy * dy >= 1.0) continue;
                    for (int bz = minZ; bz <= maxZ; bz++) {
                        double dz = (bz + 0.5 - cz) / radius;
                        if (dx * dx + dy * dy + dz * dz >= 1.0) continue;
                        BlockState existing = context.getBlockState(bx, by, bz);
                        if (existing.getBlockType() == AetherBlockTypes.HOLYSTONE) {
                            context.setBlockState(bx, by, bz, ore);
                        }
                    }
                }
            }
        }
    }

    // ---- Trees ----
    // Approximate The-Aether biome partitions internally until real custom biome support exists.
    // Tree density is sampled from a small intra-chunk biome grid, then placed with
    // surface-water-depth + improved-layer style constraints.
    private void generateTrees(WorldFeatureContext featureContext, int baseX, int baseZ, Random random) {
        if (skyrootTree == null) return;

        int treeBudget = sampleTreeBudget(baseX, baseZ, random);
        if (treeBudget <= 0) {
            return;
        }

        int placed = 0;
        for (int layer = 0; placed < treeBudget; layer++) {
            boolean placedInLayer = false;
            int attempts = Math.max(8, treeBudget * TREE_LAYER_ATTEMPT_FACTOR);

            for (int i = 0; i < attempts && placed < treeBudget; i++) {
                int x = baseX + random.nextInt(16);
                int z = baseZ + random.nextInt(16);
                if (getSurfaceWaterDepth(featureContext, x, z) > 0) {
                    continue;
                }

                int y = findOnGroundPosition(featureContext, x, z, layer, TREE_VERTICAL_BOUNDS);
                if (y < 0) {
                    continue;
                }

                boolean success;
                if (goldenOakTree != null && random.nextFloat() < 0.01F) {
                    success = goldenOakTree.place(featureContext, x, y, z, random);
                } else {
                    success = skyrootTree.place(featureContext, x, y, z, random);
                }

                if (success) {
                    placed++;
                    placedInLayer = true;
                }
            }

            if (!placedInLayer) {
                break;
            }
        }
    }

    private int sampleTreeBudget(int baseX, int baseZ, Random random) {
        double total = 0.0;
        int samples = 0;

        for (int x = TREE_SAMPLE_SPACING / 2; x < 16; x += TREE_SAMPLE_SPACING) {
            for (int z = TREE_SAMPLE_SPACING / 2; z < 16; z += TREE_SAMPLE_SPACING) {
                total += this.biomeSampler.sample(baseX + x, baseZ + z).expectedTreeCount();
                samples++;
            }
        }

        double expected = total / samples;
        int floor = (int) Math.floor(expected);
        return floor + (random.nextDouble() < expected - floor ? 1 : 0);
    }

    private int findOnGroundPosition(WorldFeatureContext context, int x, int z, int layer, int verticalBounds) {
        int startY = findOceanFloorHeight(context, x, z);
        int found = 0;

        for (int y = startY; y >= MIN_Y + 1; y--) {
            BlockState state = context.getBlockState(x, y, z);
            BlockState below = context.getBlockState(x, y - 1, z);
            if (state.getBlockType() == BlockTypes.AIR && isPlacementSolid(below) && hasVerticalClearance(context, x, y, z, verticalBounds)) {
                if (found == layer) {
                    return y;
                }
                found++;
            }
        }

        return -1;
    }

    // ---- Surface Vegetation ----
    // Mirrors The-Aether's vegetal decoration features:
    // grass_patch, tall_grass_patch, white_flower_patch,
    // purple_flower_patch, and berry_bush_patch.

    private void generateSurfaceVegetation(PopulateContext context, int baseX, int baseZ, Random random) {
        BlockState shortGrass = BlockTypes.SHORT_GRASS.getDefaultState();
        BlockState tallGrassLower = BlockTypes.TALL_GRASS.getDefaultState()
                .setPropertyValue(BlockPropertyTypes.UPPER_BLOCK_BIT, false);
        BlockState tallGrassUpper = BlockTypes.TALL_GRASS.getDefaultState()
                .setPropertyValue(BlockPropertyTypes.UPPER_BLOCK_BIT, true);

        generateLayeredPatches(
                context,
                baseX,
                baseZ,
                random,
                sampleNoiseThresholdCount(baseX, baseZ, GRASS_NOISE_THRESHOLD, 5, 10),
                1,
                GRASS_PATCH_TRIES,
                PATCH_XZ_SPREAD,
                PATCH_Y_SPREAD,
                shortGrass,
                null
        );

        generateLayeredPatches(
                context,
                baseX,
                baseZ,
                random,
                sampleNoiseThresholdCount(baseX, baseZ, GRASS_NOISE_THRESHOLD, 0, 7),
                32,
                TALL_GRASS_PATCH_TRIES,
                PATCH_XZ_SPREAD,
                PATCH_Y_SPREAD,
                tallGrassLower,
                tallGrassUpper
        );

        generateLayeredPatches(
                context,
                baseX,
                baseZ,
                random,
                1,
                8,
                FLOWER_PATCH_TRIES,
                PATCH_XZ_SPREAD,
                PATCH_Y_SPREAD,
                AetherBlockTypes.WHITE_FLOWER.getDefaultState(),
                null
        );

        generateLayeredPatches(
                context,
                baseX,
                baseZ,
                random,
                1,
                16,
                FLOWER_PATCH_TRIES,
                PATCH_XZ_SPREAD,
                PATCH_Y_SPREAD,
                AetherBlockTypes.PURPLE_FLOWER.getDefaultState(),
                null
        );

        generateLayeredPatches(
                context,
                baseX,
                baseZ,
                random,
                1,
                8,
                GRASS_PATCH_TRIES,
                PATCH_XZ_SPREAD,
                PATCH_Y_SPREAD,
                AetherBlockTypes.BERRY_BUSH.getDefaultState(),
                null
        );
    }

    private void generateLayeredPatches(
            PopulateContext context,
            int baseX, int baseZ, Random random,
            int originRepeats, int rarity, int patchTries, int xzSpread, int ySpread,
            BlockState lowerState, BlockState upperState
    ) {
        for (int repeat = 0; repeat < originRepeats; repeat++) {
            if (rarity > 1 && random.nextInt(rarity) != 0) {
                continue;
            }
            placeLayeredPatch(context, baseX, baseZ, random, patchTries, xzSpread, ySpread, lowerState, upperState);
        }
    }

    private void placeLayeredPatch(
            PopulateContext context,
            int baseX, int baseZ, Random random,
            int patchTries, int xzSpread, int ySpread,
            BlockState lowerState, BlockState upperState
    ) {
        int layer = 0;
        boolean foundPlacementLayer;

        do {
            foundPlacementLayer = false;
            int layerAttempts = random.nextInt(2);

            for (int attempt = 0; attempt < layerAttempts; attempt++) {
                int x = baseX + random.nextInt(16);
                int z = baseZ + random.nextInt(16);
                int y = findOnGroundPosition(context, x, z, layer, PATCH_VERTICAL_BOUNDS);
                if (y < 0) {
                    continue;
                }

                foundPlacementLayer = true;
                placeSurfacePatch(context, x, y, z, random, patchTries, xzSpread, ySpread, lowerState, upperState);
            }

            layer++;
        } while (foundPlacementLayer);
    }

    private void placeSurfacePatch(
            PopulateContext context,
            int originX, int originY, int originZ, Random random,
            int tries, int xzSpread, int ySpread,
            BlockState lowerState, BlockState upperState
    ) {
        int horizontalRange = xzSpread + 1;
        int verticalRange = ySpread + 1;

        for (int attempt = 0; attempt < tries; attempt++) {
            int x = originX + random.nextInt(horizontalRange) - random.nextInt(horizontalRange);
            int y = originY + random.nextInt(verticalRange) - random.nextInt(verticalRange);
            int z = originZ + random.nextInt(horizontalRange) - random.nextInt(horizontalRange);

            if (!canPlaceSurfacePlant(context, x, y, z, upperState != null)) {
                continue;
            }

            context.setBlockState(x, y, z, lowerState);
            if (upperState != null) {
                context.setBlockState(x, y + 1, z, upperState);
            }
        }
    }

    private boolean canPlaceSurfacePlant(PopulateContext context, int x, int y, int z, boolean doubleHeight) {
        if (y <= MIN_Y || y > MAX_Y) {
            return false;
        }
        if (context.getBlockState(x, y, z).getBlockType() != BlockTypes.AIR) {
            return false;
        }

        BlockState below = context.getBlockState(x, y - 1, z);
        if (!canSupportSurfacePlant(below)) {
            return false;
        }

        if (!doubleHeight) {
            return true;
        }

        return y < MAX_Y && context.getBlockState(x, y + 1, z).getBlockType() == BlockTypes.AIR;
    }

    private boolean canSupportSurfacePlant(BlockState state) {
        var type = state.getBlockType();
        return type == AetherBlockTypes.AETHER_GRASS_BLOCK ||
               type == AetherBlockTypes.AETHER_DIRT;
    }

    private int sampleNoiseThresholdCount(int baseX, int baseZ, double threshold, int belowNoise, int aboveNoise) {
        double noise = VEGETATION_DENSITY_NOISE.noise(baseX / 200.0, baseZ / 200.0, 0.0);
        return noise < threshold ? belowNoise : aboveNoise;
    }

    // ---- Aerclouds ----
    // MCJE AercloudFeature: segment-based cloud generation with bounds parameter

    private void generateAerclouds(PopulateContext context, int baseX, int baseZ, Random random) {
        // Cold Aercloud: Y=32-96, 1/7 chance, 16 segments
        if (random.nextInt(7) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 32, 96),
                    baseZ + random.nextInt(16), AetherBlockTypes.COLD_AERCLOUD.getDefaultState(), 16, random);
        }

        // Blue Aercloud: Y=32-96, 1/24 chance, 8 segments
        if (random.nextInt(24) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 32, 96),
                    baseZ + random.nextInt(16), AetherBlockTypes.BLUE_AERCLOUD.getDefaultState(), 8, random);
        }

        // Golden Aercloud: Y=96-128, 1/75 chance, 4 segments
        if (random.nextInt(75) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 96, MAX_Y),
                    baseZ + random.nextInt(16), AetherBlockTypes.GOLDEN_AERCLOUD.getDefaultState(), 4, random);
        }
    }

    private void generateAercloud(PopulateContext context, int originX, int originY, int originZ,
                                  BlockState aercloud, int bounds, Random random) {
        boolean direction = random.nextBoolean();
        int posX = originX - random.nextInt(8);
        int posY = originY;
        int posZ = originZ + (direction ? 8 : 0) - random.nextInt(8);

        for (int amount = 0; amount < bounds; amount++) {
            int xOffset = random.nextInt(2);
            int yOffset = random.nextBoolean() ? random.nextInt(3) - 1 : 0;
            int zOffset = random.nextInt(2);

            if (direction) {
                posX += xOffset;
                posY += yOffset;
                posZ -= zOffset;
            } else {
                posX += xOffset;
                posY += yOffset;
                posZ += zOffset;
            }

            // Place blocks in a 3D volume with Manhattan distance check
            int xLen = random.nextInt(2) + 3;
            int yLen = random.nextInt(1) + 2;
            int zLen = random.nextInt(2) + 3;

            for (int x = posX; x < posX + xLen; x++) {
                for (int y = posY; y < posY + yLen; y++) {
                    for (int z = posZ; z < posZ + zLen; z++) {
                        if (y < MIN_Y || y > MAX_Y) continue;
                        if (Math.abs(x - posX) + Math.abs(y - posY) + Math.abs(z - posZ) < 4 + random.nextInt(2)) {
                            if (context.getBlockState(x, y, z).getBlockType() == BlockTypes.AIR) {
                                context.setBlockState(x, y, z, aercloud);
                            }
                        }
                    }
                }
            }
        }
    }

    // ---- Crystal Islands ----
    // MCJE CrystalIslandFeature attempts the crystal tree first, then backfills the island below it.
    private void generateCrystalIslands(PopulateContext context, WorldFeatureContext featureContext,
                                        int baseX, int baseZ, Random random) {
        if (random.nextInt(50) != 0) return;
        if (crystalTree == null) return;

        int cx = baseX + random.nextInt(16);
        int cy = sampleInclusive(random, 32, 96);
        int cz = baseZ + random.nextInt(16);

        BlockState grass = selectCrystalIslandTopMaterial(context, cx, cy, cz);
        BlockState holystone = AetherBlockTypes.HOLYSTONE.getDefaultState();

        if (!crystalTree.placeFloating(featureContext, cx, cy + 1, cz, random)) {
            return;
        }

        placeCrystalIslandBase(context, cx, cy, cz, grass, holystone);
    }

    // ---- Water Springs ----
    // MCJE SpringFeature: water source in rock face with 4+ rock neighbors and 1 air opening.
    // 30 attempts per chunk, Y=8-128.

    private void generateSprings(PopulateContext context, int baseX, int baseZ, Random random) {
        for (int i = 0; i < 30; i++) {
            int x = baseX + random.nextInt(16);
            int y = 8 + random.nextInt(120);
            int z = baseZ + random.nextInt(16);

            // Block above must be valid rock
            if (!isSpringValidBlock(context.getBlockState(x, y + 1, z))) continue;

            // requiresBlockBelow: block below must be valid rock
            if (!isSpringValidBlock(context.getBlockState(x, y - 1, z))) continue;

            // Current position must be air or valid rock (vanilla allows replacing rock)
            BlockState current = context.getBlockState(x, y, z);
            if (current.getBlockType() != BlockTypes.AIR && !isSpringValidBlock(current)) continue;

            // Count rock and holes among 4 horizontal neighbors + below
            int rockCount = 0;
            int holeCount = 0;
            if (isSpringValidBlock(context.getBlockState(x - 1, y, z))) rockCount++;
            else if (context.getBlockState(x - 1, y, z).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x + 1, y, z))) rockCount++;
            else if (context.getBlockState(x + 1, y, z).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y, z - 1))) rockCount++;
            else if (context.getBlockState(x, y, z - 1).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y, z + 1))) rockCount++;
            else if (context.getBlockState(x, y, z + 1).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y - 1, z))) rockCount++;
            else if (context.getBlockState(x, y - 1, z).getBlockType() == BlockTypes.AIR) holeCount++;

            // Exactly 4 rock and 1 air opening (matches vanilla SpringFeature config)
            if (rockCount == 4 && holeCount == 1) {
                context.setBlockState(x, y, z, BlockTypes.WATER.getDefaultState());
                scheduleFluidUpdate(context, x, y, z);
            }
        }
    }

    private boolean isSpringValidBlock(BlockState state) {
        var type = state.getBlockType();
        return type == AetherBlockTypes.HOLYSTONE ||
               type == AetherBlockTypes.AETHER_DIRT;
    }

    // ---- Lakes ----
    // MCJE AetherLakeFeature: ellipsoidal water bodies. 1/15 chance per chunk.

    private void generateLakes(PopulateContext context, int baseX, int baseZ, Random random) {
        if (random.nextInt(15) != 0) return;

        int cx = baseX + random.nextInt(16);
        int cz = baseZ + random.nextInt(16);

        int worldSurfaceY = findWorldSurfaceHeight(context, cx, cz);
        if (worldSurfaceY <= MIN_Y + 4) return;

        // WORLD_SURFACE_WG places the feature at the first open block above terrain.
        int originY = worldSurfaceY - 4;

        // Generate ellipsoidal shape (16x8x16 bounding box, 4-8 random ellipsoids)
        boolean[] shape = new boolean[2048]; // 16 * 16 * 8
        int ellipCount = random.nextInt(4) + 4;

        for (int e = 0; e < ellipCount; e++) {
            double rx = random.nextDouble() * 6.0 + 3.0;
            double ry = random.nextDouble() * 4.0 + 2.0;
            double rz = random.nextDouble() * 6.0 + 3.0;
            double ecx = random.nextDouble() * (16.0 - rx - 2.0) + 1.0 + rx / 2.0;
            double ecy = random.nextDouble() * (8.0 - ry - 4.0) + 2.0 + ry / 2.0;
            double ecz = random.nextDouble() * (16.0 - rz - 2.0) + 1.0 + rz / 2.0;

            for (int lx = 1; lx < 15; lx++) {
                for (int lz = 1; lz < 15; lz++) {
                    for (int ly = 1; ly < 7; ly++) {
                        double dx = (lx - ecx) / (rx / 2.0);
                        double dy = (ly - ecy) / (ry / 2.0);
                        double dz = (lz - ecz) / (rz / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0) {
                            shape[(lx * 16 + lz) * 8 + ly] = true;
                        }
                    }
                }
            }
        }

        // Validate edges (matches vanilla LakeFeature / AetherLakeFeature validation)
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    boolean isEdge = !shape[(lx * 16 + lz) * 8 + ly] && (
                            (lx < 15 && shape[((lx + 1) * 16 + lz) * 8 + ly]) ||
                            (lx > 0 && shape[((lx - 1) * 16 + lz) * 8 + ly]) ||
                            (lz < 15 && shape[(lx * 16 + lz + 1) * 8 + ly]) ||
                            (lz > 0 && shape[(lx * 16 + (lz - 1)) * 8 + ly]) ||
                            (ly < 7 && shape[(lx * 16 + lz) * 8 + ly + 1]) ||
                            (ly > 0 && shape[(lx * 16 + lz) * 8 + (ly - 1)]));
                    if (isEdge) {
                        int wx = cx - 8 + lx;
                        int wy = originY + ly;
                        int wz = cz - 8 + lz;
                        BlockState edgeState = context.getBlockState(wx, wy, wz);
                        // Above water level: no existing liquid allowed
                        if (ly >= 4 && edgeState.getBlockType() == BlockTypes.WATER) {
                            return;
                        }
                        // Below water level: boundary must be solid (not air/fluid).
                        if (ly < 4 && !isLakeBoundarySolid(edgeState)) {
                            return;
                        }
                    }
                }
            }
        }

        BlockState water = BlockTypes.WATER.getDefaultState();
        BlockState air = BlockTypes.AIR.getDefaultState();
        BlockState grassTop = AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();

        // Place water (bottom 4 layers) and air (top 4 layers)
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    if (!shape[(lx * 16 + lz) * 8 + ly]) continue;
                    int wx = cx - 8 + lx;
                    int wy = originY + ly;
                    int wz = cz - 8 + lz;
                    BlockState existing = context.getBlockState(wx, wy, wz);
                    if (canReplaceLakeBlock(existing)) {
                        if (ly >= 4) {
                            context.setBlockState(wx, wy, wz, air);
                        } else {
                            context.setBlockState(wx, wy, wz, water);
                            scheduleFluidUpdate(context, wx, wy, wz);
                            convertSubmergedGrassToDirt(context, wx, wy - 1, wz);
                        }
                    }
                }
            }
        }

        // Place grass on exposed dirt around lake (top surface)
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 4; ly < 8; ly++) {
                    if (!shape[(lx * 16 + lz) * 8 + ly]) continue;
                    int wx = cx - 8 + lx;
                    int wy = originY + ly - 1;
                    int wz = cz - 8 + lz;
                    if (context.getBlockState(wx, wy, wz).getBlockType() == AetherBlockTypes.AETHER_DIRT) {
                        context.setBlockState(wx, wy, wz, grassTop);
                    }
                }
            }
        }
    }

    // ---- Fluid Scheduling ----

    private void scheduleFluidUpdate(PopulateContext context, int x, int y, int z) {
        if (y < MIN_Y || y > MAX_Y) return;
        UnsafeChunk chunk;
        if ((x >> 4) == context.getCurrentChunk().getX() && (z >> 4) == context.getCurrentChunk().getZ()) {
            chunk = context.getCurrentChunk();
        } else {
            chunk = context.getChunkSource().getChunk(x >> 4, z >> 4);
        }
        if (chunk == null) return;
        int localX = x & 15;
        int localZ = z & 15;
        if (!chunk.hasScheduledUpdate(localX, y, localZ)) {
            chunk.addScheduledUpdate(localX, y, localZ, 0L);
        }
    }

    private BlockState selectCrystalIslandTopMaterial(PopulateContext context, int x, int y, int z) {
        BlockState above = context.getBlockState(x, y + 1, z);
        return above.getBlockType() == BlockTypes.WATER
                ? AetherBlockTypes.AETHER_DIRT.getDefaultState()
                : AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();
    }

    private boolean isPlacementSolid(BlockState state) {
        var type = state.getBlockType();
        return type != BlockTypes.AIR &&
               type != BlockTypes.WATER &&
               type != BlockTypes.LAVA &&
               !isAercloud(type);
    }

    private boolean hasVerticalClearance(WorldFeatureContext context, int x, int y, int z, int verticalBounds) {
        for (int offset = 0; offset < verticalBounds; offset++) {
            if (context.getBlockState(x, y + offset, z).getBlockType() != BlockTypes.AIR) {
                return false;
            }
        }
        return true;
    }

    private boolean hasVerticalClearance(PopulateContext context, int x, int y, int z, int verticalBounds) {
        for (int offset = 0; offset < verticalBounds; offset++) {
            if (context.getBlockState(x, y + offset, z).getBlockType() != BlockTypes.AIR) {
                return false;
            }
        }
        return true;
    }

    private int getSurfaceWaterDepth(WorldFeatureContext context, int x, int z) {
        int oceanFloorTop = findOceanFloorHeight(context, x, z) - 1;
        if (oceanFloorTop < MIN_Y) {
            return 0;
        }

        int depth = 0;
        for (int y = oceanFloorTop + 1; y <= MAX_Y; y++) {
            if (context.getBlockState(x, y, z).getBlockType() == BlockTypes.WATER) {
                depth++;
            } else {
                break;
            }
        }
        return depth;
    }

    private int findOceanFloorHeight(WorldFeatureContext context, int x, int z) {
        for (int y = MAX_Y; y >= MIN_Y; y--) {
            if (!isIgnoredOceanFloorBlock(context.getBlockState(x, y, z))) {
                return y + 1;
            }
        }
        return MIN_Y;
    }

    private int findOnGroundPosition(PopulateContext context, int x, int z, int layer, int verticalBounds) {
        int startY = findWorldSurfaceHeight(context, x, z);
        int found = 0;

        for (int y = startY; y >= MIN_Y + 1; y--) {
            BlockState state = context.getBlockState(x, y, z);
            BlockState below = context.getBlockState(x, y - 1, z);
            if (state.getBlockType() == BlockTypes.AIR && isPlacementSolid(below) && hasVerticalClearance(context, x, y, z, verticalBounds)) {
                if (found == layer) {
                    return y;
                }
                found++;
            }
        }

        return -1;
    }

    private int findWorldSurfaceHeight(PopulateContext context, int x, int z) {
        for (int y = MAX_Y; y >= MIN_Y; y--) {
            if (!isIgnoredWorldSurfaceBlock(context.getBlockState(x, y, z))) {
                return y + 1;
            }
        }
        return MIN_Y;
    }

    private boolean isLakeBoundarySolid(BlockState state) {
        return !isIgnoredOceanFloorBlock(state);
    }

    private boolean canReplaceLakeBlock(BlockState state) {
        var type = state.getBlockType();
        return !isAercloud(type);
    }

    private void convertSubmergedGrassToDirt(PopulateContext context, int x, int y, int z) {
        if (y < MIN_Y || y > MAX_Y) {
            return;
        }
        if (context.getBlockState(x, y, z).getBlockType() == AetherBlockTypes.AETHER_GRASS_BLOCK) {
            context.setBlockState(x, y, z, AetherBlockTypes.AETHER_DIRT.getDefaultState());
        }
    }

    private boolean isIgnoredOceanFloorBlock(BlockState state) {
        var type = state.getBlockType();
        return type == BlockTypes.AIR || type == BlockTypes.WATER || isAercloud(type);
    }

    private boolean isIgnoredWorldSurfaceBlock(BlockState state) {
        var type = state.getBlockType();
        return type == BlockTypes.AIR || isAercloud(type);
    }

    private boolean isAercloud(Object blockType) {
        return blockType == AetherBlockTypes.COLD_AERCLOUD ||
               blockType == AetherBlockTypes.BLUE_AERCLOUD ||
               blockType == AetherBlockTypes.GOLDEN_AERCLOUD;
    }

    private void placeCrystalIslandBase(PopulateContext context, int cx, int cy, int cz,
                                        BlockState grass, BlockState holystone) {
        int[][] cardinals = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        int[][] diagonals = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int layer = 0; layer < 3; layer++) {
            BlockState state = layer == 0 ? grass : holystone;
            int y = cy - layer;

            context.setBlockState(cx, y, cz, state);
            for (int[] dir : cardinals) {
                context.setBlockState(cx + dir[0], y, cz + dir[1], state);
            }

            if (layer != 2) {
                for (int[] dir : cardinals) {
                    context.setBlockState(cx + dir[0] * 2, y, cz + dir[1] * 2, state);
                }
                for (int[] dir : diagonals) {
                    context.setBlockState(cx + dir[0], y, cz + dir[1], state);
                }
            }
        }
    }

    private int sampleInclusive(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    private Random createFeatureRandom(int chunkX, int chunkZ, long salt) {
        long mixed = mix64(worldSeed ^ salt);
        mixed = mix64(mixed + 0x9E3779B97F4A7C15L * chunkX);
        mixed = mix64(mixed + 0xC2B2AE3D27D4EB4FL * chunkZ);
        return new Random(mixed);
    }

    private static long mix64(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
