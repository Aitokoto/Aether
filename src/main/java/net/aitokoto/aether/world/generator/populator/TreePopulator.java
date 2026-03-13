package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import net.aitokoto.aether.world.feature.tree.SkyrootTreeFeature;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.generator.context.PopulateContext;

import java.util.Random;

/**
 * Places skyroot and golden oak trees using biome-specific placement passes that
 * match The-Aether's tree placed features.
 */
public class TreePopulator extends AetherPopulatorBase {

    private static final long TREE_SALT = 0x58E2_14C7L;
    private static final int TREE_VERTICAL_BOUNDS = 4;

    private final SkyrootTreeFeature skyrootTree;
    private final GoldenOakTreeFeature goldenOakTree;

    public TreePopulator(long seed, SkyrootTreeFeature skyroot, GoldenOakTreeFeature goldenOak) {
        super(seed);
        this.skyrootTree = skyroot;
        this.goldenOakTree = goldenOak;
    }

    @Override
    public boolean apply(PopulateContext context) {
        if (skyrootTree == null && goldenOakTree == null) return true;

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
        generateTreesForBiome(featureContext, chunk, baseX, baseZ, random, AetherBiomeTypes.SKYROOT_MEADOW);
        generateTreesForBiome(featureContext, chunk, baseX, baseZ, random, AetherBiomeTypes.SKYROOT_GROVE);
        generateTreesForBiome(featureContext, chunk, baseX, baseZ, random, AetherBiomeTypes.SKYROOT_WOODLAND);
        generateTreesForBiome(featureContext, chunk, baseX, baseZ, random, AetherBiomeTypes.SKYROOT_FOREST);
    }

    private void generateTreesForBiome(
            WorldFeatureContext featureContext,
            UnsafeChunk chunk,
            int baseX,
            int baseZ,
            Random random,
            BiomeType biomeType
    ) {
        int placementPasses = AetherBiomeTypes.sampleTreePlacementPasses(biomeType, random);
        for (int pass = 0; pass < placementPasses; pass++) {
            generatePlacementPass(featureContext, chunk, baseX, baseZ, random, biomeType);
        }
    }

    private void generatePlacementPass(
            WorldFeatureContext featureContext,
            UnsafeChunk chunk,
            int baseX,
            int baseZ,
            Random random,
            BiomeType biomeType
    ) {
        for (int layer = 0; ; layer++) {
            boolean foundPlacementLayer = false;
            int layerAttempts = random.nextInt(2);

            for (int attempt = 0; attempt < layerAttempts; attempt++) {
                int x = baseX + random.nextInt(16);
                int z = baseZ + random.nextInt(16);
                if (getSurfaceWaterDepth(featureContext, x, z) > 0) continue;

                int y = findOnGroundPosition(featureContext, x, z, layer, TREE_VERTICAL_BOUNDS);
                if (y < 0) continue;

                foundPlacementLayer = true;
                if (chunk.getBiome(x & 15, y, z & 15) != biomeType) continue;

                placeTree(featureContext, x, y, z, random);
            }

            if (!foundPlacementLayer) {
                break;
            }
        }
    }

    private boolean placeTree(WorldFeatureContext featureContext, int x, int y, int z, Random random) {
        if (goldenOakTree != null && random.nextFloat() < 0.01F) {
            return goldenOakTree.place(featureContext, x, y, z, random);
        }
        return skyrootTree != null && skyrootTree.place(featureContext, x, y, z, random);
    }
}
