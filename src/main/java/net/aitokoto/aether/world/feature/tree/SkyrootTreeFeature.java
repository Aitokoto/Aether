package net.aitokoto.aether.world.feature.tree;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.server.world.feature.tree.TreeWorldFeature;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Skyroot tree feature - standard Aether tree, similar to oak.
 * Height 4-6, blob-shaped canopy with radius 2.
 */
public class SkyrootTreeFeature extends TreeWorldFeature {

    public static final Identifier IDENTIFIER = new Identifier("aether:skyroot_tree");
    private static final int MIN_HEIGHT = 4;
    private static final int HEIGHT_VARIATION = 3;
    private static final int FOLIAGE_HEIGHT = 3;
    private static final int FOLIAGE_RADIUS = 2;

    public SkyrootTreeFeature() {
        super(IDENTIFIER, AetherBlockTypes.SKYROOT_LOG, AetherBlockTypes.SKYROOT_LEAVES);
    }

    @Override
    public boolean place(WorldFeatureContext context, int x, int y, int z) {
        return place(context, x, y, z, ThreadLocalRandom.current());
    }

    public boolean place(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        int height = calculateSkyrootHeight(random);
        if (!canGrowOn(context.getBlockState(x, y - 1, z))) {
            return false;
        }

        int maxFreeTreeHeight = getMaxFreeTreeHeight(context, height, x, y, z, (treeHeight, currentHeight) -> currentHeight < 1 ? 0 : 1, true);
        if (maxFreeTreeHeight < height) {
            return false;
        }

        placeDirtUnder(context, x, y - 1, z);

        for (int dy = 0; dy < maxFreeTreeHeight; dy++) {
            placeLog(context, x, y + dy, z);
        }

        placeSkyrootFoliage(context, x, y + maxFreeTreeHeight, z, random);
        return true;
    }

    @Override
    protected void placeDirtUnder(WorldFeatureContext context, int x, int y, int z) {
        if (context.getBlockState(x, y, z).getBlockType() == AetherBlockTypes.AETHER_GRASS_BLOCK) {
            context.setBlockState(x, y, z, AetherBlockTypes.AETHER_DIRT.getDefaultState());
            return;
        }
        super.placeDirtUnder(context, x, y, z);
    }

    @Override
    protected boolean isFree(WorldFeatureContext context, int x, int y, int z) {
        return super.isFree(context, x, y, z) || context.getBlockState(x, y, z).getBlockType().hasBlockTag(BlockTags.LEAVES);
    }

    private int calculateSkyrootHeight(RandomGenerator random) {
        return MIN_HEIGHT + random.nextInt(HEIGHT_VARIATION);
    }

    private void placeSkyrootFoliage(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        var placedLeaves = new ArrayList<Vector3i>();
        for (int localY = 0; localY >= -FOLIAGE_HEIGHT; localY--) {
            int range = Math.max(FOLIAGE_RADIUS - 1 - localY / 2, 0);
            placeSkyrootLeavesRow(context, x, y, z, range, localY, random, placedLeaves);
        }
    }

    private void placeSkyrootLeavesRow(
            WorldFeatureContext context,
            int x, int y, int z,
            int range, int localY,
            RandomGenerator random,
            ArrayList<Vector3i> placedLeaves
    ) {
        for (int signedX = -range; signedX <= range; signedX++) {
            for (int signedZ = -range; signedZ <= range; signedZ++) {
                int localX = Math.abs(signedX);
                int localZ = Math.abs(signedZ);
                boolean shouldSkip = localX == range && localZ == range && (random.nextInt(2) == 0 || localY == 0);
                if (!shouldSkip) {
                    tryPlaceLeaves(context, x + signedX, y + localY, z + signedZ, placedLeaves);
                }
            }
        }
    }
}
