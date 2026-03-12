package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.feature.tree.CrystalTreeFeature;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import net.aitokoto.aether.world.feature.tree.SkyrootTreeFeature;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;

import java.util.Random;

/**
 * Places skyroot, golden oak, and crystal trees. Tree density is sampled from biome data.
 */
public class TreePopulator extends AetherPopulatorBase {

    private static final long TREE_SALT = 0x58E2_14C7L;
    private static final int TREE_VERTICAL_BOUNDS = 4;
    private static final int TREE_SAMPLE_SPACING = 4;
    private static final int TREE_LAYER_ATTEMPT_FACTOR = 4;

    private final SkyrootTreeFeature skyrootTree;
    private final GoldenOakTreeFeature goldenOakTree;
    private final CrystalTreeFeature crystalTree;

    public TreePopulator(long seed, SkyrootTreeFeature skyroot, GoldenOakTreeFeature goldenOak, CrystalTreeFeature crystal) {
        super(seed);
        this.skyrootTree = skyroot;
        this.goldenOakTree = goldenOak;
        this.crystalTree = crystal;
    }

    @Override
    public boolean apply(PopulateContext context) {
        if (skyrootTree == null) return true;

        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, TREE_SALT);
        WorldFeatureContext featureContext = new WorldFeatureContext(context.getChunkSource());

        generateTrees(featureContext, chunk, baseX, baseZ, random);

        return true;
    }

    private void generateTrees(WorldFeatureContext featureContext, UnsafeChunk chunk, int baseX, int baseZ, Random random) {
        int treeBudget = sampleTreeBudget(chunk, random);
        if (treeBudget <= 0) return;

        int placed = 0;
        for (int layer = 0; placed < treeBudget; layer++) {
            boolean placedInLayer = false;
            int attempts = Math.max(8, treeBudget * TREE_LAYER_ATTEMPT_FACTOR);

            for (int i = 0; i < attempts && placed < treeBudget; i++) {
                int x = baseX + random.nextInt(16);
                int z = baseZ + random.nextInt(16);
                if (getSurfaceWaterDepth(featureContext, x, z) > 0) continue;

                int y = findOnGroundPosition(featureContext, x, z, layer, TREE_VERTICAL_BOUNDS);
                if (y < 0) continue;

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

            if (!placedInLayer) break;
        }
    }

    private int sampleTreeBudget(UnsafeChunk chunk, Random random) {
        double total = 0.0;
        int samples = 0;
        int biomeSampleY = chunk.getDimensionInfo().minHeight();

        for (int x = TREE_SAMPLE_SPACING / 2; x < 16; x += TREE_SAMPLE_SPACING) {
            for (int z = TREE_SAMPLE_SPACING / 2; z < 16; z += TREE_SAMPLE_SPACING) {
                total += AetherBiomeTypes.expectedTreeCount(chunk.getBiome(x, biomeSampleY, z));
                samples++;
            }
        }

        double expected = total / samples;
        int floor = (int) Math.floor(expected);
        return floor + (random.nextDouble() < expected - floor ? 1 : 0);
    }
}
