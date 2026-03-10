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
                AetherBlockTypes.GOLDEN_OAK_LEAVES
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
        if (!canGrowOn(context.getBlockState(x, y - 1, z)) || !hasTrunkSpace(context, x, y, z)) {
            return false;
        }

        for (int i = 0; i < TREE_HEIGHT; i++) {
            if (i > 4 && random.nextInt(3) > 0 && i < 9) {
                int slant = i / 4 - 1;
                placeBranch(context, x, y + i, z, slant, random);
            }
            placeLog(context, x, y + i, z);
        }

        int attachY = y + TREE_HEIGHT;
        double threshold = 12 + random.nextInt(5);
        for (int dy = 1; dy >= -6; dy--) {
            for (int dx = -CANOPY_RADIUS; dx <= CANOPY_RADIUS; dx++) {
                for (int dz = -CANOPY_RADIUS; dz <= CANOPY_RADIUS; dz++) {
                    double dist = dx * dx + (dy + 2) * (dy + 2) + dz * dz;
                    if (dist <= threshold) {
                        placeLeavesIfValid(context, x + dx, attachY + dy, z + dz);
                    }
                }
            }
        }

        return true;
    }

    private void placeBranch(WorldFeatureContext context, int bx, int by, int bz,
                             int slant, RandomGenerator random) {
        int dirX = random.nextInt(3) - 1;
        int dirZ = random.nextInt(3) - 1;
        int length = random.nextInt(2) + 1;

        for (int n = 0; n < length; n++) {
            bx += dirX;
            by += slant;
            bz += dirZ;
            placeLogIfValid(context, bx, by, bz);
        }
    }

    private boolean hasTrunkSpace(WorldFeatureContext context, int x, int y, int z) {
        for (int dy = 0; dy < TREE_HEIGHT; dy++) {
            if (!validTreePos(context, x, y + dy, z)) {
                return false;
            }
        }
        return true;
    }

    private void placeLeavesIfValid(WorldFeatureContext context, int x, int y, int z) {
        if (canReplace(context.getBlockState(x, y, z))) {
            context.setBlockState(x, y, z, leavesType.getDefaultState());
        }
    }
}
