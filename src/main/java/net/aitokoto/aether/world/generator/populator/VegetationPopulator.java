package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.noise.SimplexNoise;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.generator.context.PopulateContext;

import java.util.Random;

/**
 * Places surface vegetation: grass, tall grass, white/purple flowers, and berry bushes.
 */
public class VegetationPopulator extends AetherPopulatorBase {

    private static final long SURFACE_VEGETATION_SALT = 0x63A5_27DEL;
    private static final double GRASS_NOISE_THRESHOLD = -0.8;
    private static final int PATCH_VERTICAL_BOUNDS = 4;
    private static final int GRASS_PATCH_TRIES = 32;
    private static final int FLOWER_PATCH_TRIES = 64;
    private static final int TALL_GRASS_PATCH_TRIES = 96;
    private static final int PATCH_XZ_SPREAD = 7;
    private static final int PATCH_Y_SPREAD = 3;
    private static final SimplexNoise VEGETATION_DENSITY_NOISE = new SimplexNoise(2345L);

    public VegetationPopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, SURFACE_VEGETATION_SALT);

        BlockState shortGrass = BlockTypes.SHORT_GRASS.getDefaultState();
        BlockState tallGrassLower = BlockTypes.TALL_GRASS.getDefaultState()
                .setPropertyValue(BlockPropertyTypes.UPPER_BLOCK_BIT, false);
        BlockState tallGrassUpper = BlockTypes.TALL_GRASS.getDefaultState()
                .setPropertyValue(BlockPropertyTypes.UPPER_BLOCK_BIT, true);

        generateLayeredPatches(context, baseX, baseZ, random,
                sampleNoiseThresholdCount(baseX, baseZ, GRASS_NOISE_THRESHOLD, 5, 10),
                1, GRASS_PATCH_TRIES, PATCH_XZ_SPREAD, PATCH_Y_SPREAD, shortGrass, null);

        generateLayeredPatches(context, baseX, baseZ, random,
                sampleNoiseThresholdCount(baseX, baseZ, GRASS_NOISE_THRESHOLD, 0, 7),
                32, TALL_GRASS_PATCH_TRIES, PATCH_XZ_SPREAD, PATCH_Y_SPREAD, tallGrassLower, tallGrassUpper);

        generateLayeredPatches(context, baseX, baseZ, random,
                1, 8, FLOWER_PATCH_TRIES, PATCH_XZ_SPREAD, PATCH_Y_SPREAD,
                AetherBlockTypes.WHITE_FLOWER.getDefaultState(), null);

        generateLayeredPatches(context, baseX, baseZ, random,
                1, 16, FLOWER_PATCH_TRIES, PATCH_XZ_SPREAD, PATCH_Y_SPREAD,
                AetherBlockTypes.PURPLE_FLOWER.getDefaultState(), null);

        generateLayeredPatches(context, baseX, baseZ, random,
                1, 8, GRASS_PATCH_TRIES, PATCH_XZ_SPREAD, PATCH_Y_SPREAD,
                AetherBlockTypes.BERRY_BUSH.getDefaultState()
                        .setPropertyValue(BlockPropertyTypes.PERSISTENT_BIT, true), null);

        return true;
    }

    private void generateLayeredPatches(
            PopulateContext context,
            int baseX, int baseZ, Random random,
            int originRepeats, int rarity, int patchTries, int xzSpread, int ySpread,
            BlockState lowerState, BlockState upperState
    ) {
        for (int repeat = 0; repeat < originRepeats; repeat++) {
            if (rarity > 1 && random.nextInt(rarity) != 0) continue;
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
                if (y < 0) continue;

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

            if (!canPlaceSurfacePlant(context, x, y, z, upperState != null)) continue;

            context.setBlockState(x, y, z, lowerState);
            if (upperState != null) {
                context.setBlockState(x, y + 1, z, upperState);
            }
        }
    }

    private boolean canPlaceSurfacePlant(PopulateContext context, int x, int y, int z, boolean doubleHeight) {
        if (y <= MIN_Y || y > MAX_Y) return false;
        if (context.getBlockState(x, y, z).getBlockType() != BlockTypes.AIR) return false;

        BlockState below = context.getBlockState(x, y - 1, z);
        if (!canSupportSurfacePlant(below)) return false;

        if (!doubleHeight) return true;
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
}
