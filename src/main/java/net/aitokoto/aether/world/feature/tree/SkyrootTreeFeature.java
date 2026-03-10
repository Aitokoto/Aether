package net.aitokoto.aether.world.feature.tree;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.server.world.feature.tree.TreeWorldFeature;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Skyroot tree feature - standard Aether tree, similar to oak.
 * Height 4-6, blob-shaped canopy with radius 2.
 */
public class SkyrootTreeFeature extends TreeWorldFeature {

    public static final Identifier IDENTIFIER = new Identifier("aether:skyroot_tree");

    public SkyrootTreeFeature() {
        super(
                IDENTIFIER,
                AetherBlockTypes.SKYROOT_LOG,
                AetherBlockTypes.SKYROOT_LEAVES,
                null,
                4, 6
        );
    }

    @Override
    protected boolean canGrowOn(BlockState blockState) {
        var type = blockState.getBlockType();
        return super.canGrowOn(blockState) ||
               type == AetherBlockTypes.AETHER_GRASS_BLOCK ||
               type == AetherBlockTypes.AETHER_DIRT;
    }

    @Override
    public boolean place(WorldFeatureContext context, int x, int y, int z) {
        return place(context, x, y, z, ThreadLocalRandom.current());
    }

    public boolean place(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        int height = sampleHeight(random);

        if (!canGenerate(context, x, y, z, height)) {
            return false;
        }

        // Place trunk
        for (int dy = 0; dy < height; dy++) {
            placeLog(context, x, y + dy, z);
        }

        // Place leaves - oak-style blob canopy
        int leafStart = height - 3;
        for (int dy = leafStart; dy <= height; dy++) {
            int radius;
            if (dy == height) {
                radius = 1;
            } else if (dy == leafStart) {
                radius = 1;
            } else {
                radius = 2;
            }

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                        if (random.nextBoolean()) continue;
                    }
                    if (dx == 0 && dz == 0 && dy < height) continue;
                    placeLeaves(context, x + dx, y + dy, z + dz);
                }
            }
        }

        placeLeaves(context, x, y + height, z);
        return true;
    }

    private int sampleHeight(RandomGenerator random) {
        return minHeight + random.nextInt(maxHeight - minHeight + 1);
    }
}
