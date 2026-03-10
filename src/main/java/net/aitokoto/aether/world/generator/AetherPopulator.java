package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.feature.tree.CrystalTreeFeature;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import net.aitokoto.aether.world.feature.tree.SkyrootTreeFeature;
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

    private static final long QUICKSOIL_SALT = 0x11A3_4F2DL;
    private static final long LAKE_SALT = 0x24C8_75B1L;
    private static final long SPRING_SALT = 0x39D1_62E4L;
    private static final long ORE_SALT = 0x4AB7_90F3L;
    private static final long TREE_SALT = 0x58E2_14C7L;
    private static final long AERCLOUD_SALT = 0x6CF9_5AA2L;
    private static final long CRYSTAL_ISLAND_SALT = 0x7D04_C31BL;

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

        // 6. Aerclouds (small floating clouds)
        generateAerclouds(context, baseX, baseZ, createFeatureRandom(chunkX, chunkZ, AERCLOUD_SALT));

        // 7. Crystal Islands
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
                    if (by < 0 || by >= 128) continue;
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
    // Tree density and rare golden oak selection are driven from that partition instead of a standalone threshold noise.
    private void generateTrees(WorldFeatureContext featureContext, int baseX, int baseZ, Random random) {
        if (skyrootTree == null) return;

        AetherBiomeRegion biomeRegion = biomeSampler.sample(baseX + 8, baseZ + 8);
        int treeCount = biomeRegion.sampleTreeCount(random);

        for (int i = 0; i < treeCount; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int y = findSurface(featureContext, x, z);
            if (y > 0) {
                if (goldenOakTree != null && random.nextFloat() < 0.01F) {
                    goldenOakTree.place(featureContext, x, y, z, random);
                } else {
                    skyrootTree.place(featureContext, x, y, z, random);
                }
            }
        }
    }

    private int findSurface(WorldFeatureContext context, int x, int z) {
        for (int y = 127; y > 0; y--) {
            BlockState state = context.getBlockState(x, y, z);
            if (state.getBlockType() == AetherBlockTypes.AETHER_GRASS_BLOCK ||
                state.getBlockType() == AetherBlockTypes.AETHER_DIRT) {
                return y + 1;
            }
        }
        return -1;
    }

    // ---- Aerclouds ----
    // MCJE AercloudFeature: segment-based cloud generation with bounds parameter

    private void generateAerclouds(PopulateContext context, int baseX, int baseZ, Random random) {
        // Cold Aercloud: Y=32-96, 1/7 chance, 16 segments
        if (random.nextInt(7) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), 32 + random.nextInt(64),
                    baseZ + random.nextInt(16), AetherBlockTypes.COLD_AERCLOUD.getDefaultState(), 16, random);
        }

        // Blue Aercloud: Y=32-96, 1/24 chance, 8 segments
        if (random.nextInt(24) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), 32 + random.nextInt(64),
                    baseZ + random.nextInt(16), AetherBlockTypes.BLUE_AERCLOUD.getDefaultState(), 8, random);
        }

        // Golden Aercloud: Y=96-128, 1/75 chance, 4 segments
        if (random.nextInt(75) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), 96 + random.nextInt(32),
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
                        if (y < 0 || y >= 128) continue;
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
        int cy = 32 + random.nextInt(64);
        int cz = baseZ + random.nextInt(16);

        BlockState grass = AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();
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

    private boolean isTerrainSolid(BlockState state) {
        var type = state.getBlockType();
        return type == AetherBlockTypes.HOLYSTONE ||
               type == AetherBlockTypes.AETHER_DIRT ||
               type == AetherBlockTypes.AETHER_GRASS_BLOCK ||
               type == AetherBlockTypes.ICESTONE;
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

        // Find surface
        int surfaceY = -1;
        for (int y = 127; y > 4; y--) {
            var type = context.getBlockState(cx, y, cz).getBlockType();
            if (type == AetherBlockTypes.AETHER_GRASS_BLOCK || type == AetherBlockTypes.AETHER_DIRT) {
                surfaceY = y;
                break;
            }
        }
        if (surfaceY < 8) return;

        // Origin shifted down 4 blocks (matching MCJE)
        int originY = surfaceY - 4;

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
                        // Below water level: boundary must be solid (not air/liquid)
                        if (ly < 4 && !isTerrainSolid(edgeState)) {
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
                    if (isTerrainSolid(existing) || existing.getBlockType() == BlockTypes.AIR) {
                        if (ly >= 4) {
                            context.setBlockState(wx, wy, wz, air);
                        } else {
                            context.setBlockState(wx, wy, wz, water);
                            scheduleFluidUpdate(context, wx, wy, wz);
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
        if (y < 0 || y >= 128) return;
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
