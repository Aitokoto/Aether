package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;

import java.util.ArrayList;
import java.util.Random;

/**
 * Rarely places a small grove of Golden Oak trees to approximate the dense
 * clusters that normally appear on Gold Dungeon islands in The-Aether.
 */
public class GoldenOakGrovePopulator extends AetherPopulatorBase {

    private static final long GOLDEN_OAK_GROVE_SALT = 0x4A3E_92D1L;
    private static final int GROVE_RARITY = 384;
    private static final int CENTER_ATTEMPTS = 12;
    private static final int TREE_CLEARANCE_BOUNDS = 12;
    private static final int TREE_TARGET_MIN = 4;
    private static final int TREE_TARGET_VARIATION = 4;
    private static final int TREE_ATTEMPTS = 32;
    private static final int MIN_TREE_RADIUS = 2;
    private static final int MAX_TREE_RADIUS = 10;
    private static final int MIN_TREE_SPACING_SQ = 36;

    private final GoldenOakTreeFeature goldenOakTree;

    public GoldenOakGrovePopulator(long seed, GoldenOakTreeFeature goldenOakTree) {
        super(seed);
        this.goldenOakTree = goldenOakTree;
    }

    @Override
    public boolean apply(PopulateContext context) {
        if (goldenOakTree == null) return true;

        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, GOLDEN_OAK_GROVE_SALT);
        if (random.nextInt(GROVE_RARITY) != 0) return true;

        WorldFeatureContext featureContext = new WorldFeatureContext(context.getChunkSource());
        TreeTarget center = findGroveCenter(context, featureContext, baseX, baseZ, random);
        if (center == null) return true;

        generateGrove(context, featureContext, center, random);
        return true;
    }

    private TreeTarget findGroveCenter(
            PopulateContext context,
            WorldFeatureContext featureContext,
            int baseX,
            int baseZ,
            Random random
    ) {
        for (int attempt = 0; attempt < CENTER_ATTEMPTS; attempt++) {
            int x = baseX + 4 + random.nextInt(8);
            int z = baseZ + 4 + random.nextInt(8);
            if (getSurfaceWaterDepth(featureContext, x, z) > 0) continue;

            int y = findOnGroundPosition(featureContext, x, z, 0, TREE_CLEARANCE_BOUNDS);
            if (y < 0) continue;

            if (!AetherBiomeTypes.supportsGoldenOakGroves(getBiome(context, x, y, z))) {
                continue;
            }

            return new TreeTarget(x, y, z);
        }

        return null;
    }

    private void generateGrove(
            PopulateContext context,
            WorldFeatureContext featureContext,
            TreeTarget center,
            Random random
    ) {
        var placedTrees = new ArrayList<TreeTarget>();
        int targetCount = TREE_TARGET_MIN + random.nextInt(TREE_TARGET_VARIATION);

        if (goldenOakTree.place(featureContext, center.x(), center.y(), center.z(), random)) {
            placedTrees.add(center);
        }

        for (int attempt = 0; attempt < TREE_ATTEMPTS && placedTrees.size() < targetCount; attempt++) {
            int radius = sampleInclusive(random, MIN_TREE_RADIUS, MAX_TREE_RADIUS);
            double angle = random.nextDouble() * Math.PI * 2.0;
            int x = center.x() + (int) Math.round(Math.cos(angle) * radius);
            int z = center.z() + (int) Math.round(Math.sin(angle) * radius);

            if (isTooCloseToExistingTree(placedTrees, x, z)) continue;
            if (getSurfaceWaterDepth(featureContext, x, z) > 0) continue;

            int y = findOnGroundPosition(featureContext, x, z, 0, TREE_CLEARANCE_BOUNDS);
            if (y < 0) continue;

            if (!AetherBiomeTypes.supportsGoldenOakGroves(getBiome(context, x, y, z))) {
                continue;
            }

            if (goldenOakTree.place(featureContext, x, y, z, random)) {
                placedTrees.add(new TreeTarget(x, y, z));
            }
        }
    }

    private boolean isTooCloseToExistingTree(ArrayList<TreeTarget> placedTrees, int x, int z) {
        for (TreeTarget placedTree : placedTrees) {
            int dx = x - placedTree.x();
            int dz = z - placedTree.z();
            if (dx * dx + dz * dz < MIN_TREE_SPACING_SQ) {
                return true;
            }
        }
        return false;
    }

    private BiomeType getBiome(PopulateContext context, int x, int y, int z) {
        UnsafeChunk chunk = context.getChunkSource().getChunk(x >> 4, z >> 4);
        if (chunk == null) return null;
        return chunk.getBiome(x & 15, y, z & 15);
    }

    private record TreeTarget(int x, int y, int z) {
    }
}
