package net.aitokoto.aether.world.feature.tree;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.server.world.feature.tree.TreeWorldFeature;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Golden Oak tree feature - large tree with spherical canopy.
 * Height 10, sphere canopy with branches at heights 5-8.
 * Matches MCJE GoldenOakTrunkPlacer + GoldenOakFoliagePlacer.
 */
public class GoldenOakTreeFeature extends TreeWorldFeature {

    public static final Identifier IDENTIFIER = new Identifier("aether:golden_oak_tree");

    private static final int TREE_HEIGHT = 10;
    private static final int CANOPY_RADIUS = 4;

    public GoldenOakTreeFeature() {
        super(
                IDENTIFIER,
                AetherBlockTypes.GOLDEN_OAK_LOG,
                AetherBlockTypes.GOLDEN_OAK_LEAVES,
                null,
                TREE_HEIGHT, TREE_HEIGHT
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
        if (!canGenerate(context, x, y, z, TREE_HEIGHT)) {
            return false;
        }

        // Place main trunk with MCJE branching logic
        for (int i = 0; i < TREE_HEIGHT; i++) {
            // Branch at heights 5-8 with 67% chance
            if (i > 4 && random.nextInt(3) > 0 && i < 9) {
                int slant = i / 4 - 1;
                placeBranch(context, x, y + i, z, slant, random);
            }
            placeLog(context, x, y + i, z);
        }

        // Place spherical canopy centered at attachment point (top of trunk)
        // MCJE: foliageHeight=7, offset=1, shouldSkipLocation: x² + (y+2)² + z² > 12+rand(5)
        // Attachment is at y + TREE_HEIGHT, layers from offset(1) down to offset-7(-6)
        int attachY = y + TREE_HEIGHT;
        double threshold = 12 + random.nextInt(5);

        for (int dy = 1; dy >= -6; dy--) {
            for (int dx = -CANOPY_RADIUS; dx <= CANOPY_RADIUS; dx++) {
                for (int dz = -CANOPY_RADIUS; dz <= CANOPY_RADIUS; dz++) {
                    double dist = dx * dx + (dy + 2) * (dy + 2) + dz * dz;
                    if (dist > threshold) continue;
                    placeLeaves(context, x + dx, attachY + dy, z + dz);
                }
            }
        }

        return true;
    }

    /**
     * MCJE branch: picks random diagonal direction (-1/0/+1 for both x and z),
     * extends 1-2 blocks with vertical slant.
     */
    private void placeBranch(WorldFeatureContext context, int bx, int by, int bz,
                             int slant, RandomGenerator random) {
        int dirX = random.nextInt(3) - 1;
        int dirZ = random.nextInt(3) - 1;
        int length = random.nextInt(2) + 1;

        for (int n = 0; n < length; n++) {
            bx += dirX;
            by += slant;
            bz += dirZ;
            if (canPlaceLog(context, bx, by, bz)) {
                placeLog(context, bx, by, bz);
            }
        }
    }
}
