package net.aitokoto.aether.world.feature.tree;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.server.world.feature.tree.TreeWorldFeature;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Crystal tree feature - skyroot log with crystal leaves.
 * Height 7, layered canopy matching MCJE CrystalFoliagePlacer pattern.
 * Trunk has cross-arms at Y=2 and Y=5.
 * 20% crystal fruit leaves (4:1 weighted ratio).
 */
public class CrystalTreeFeature extends TreeWorldFeature {

    public static final Identifier IDENTIFIER = new Identifier("aether:crystal_tree");

    private static final int TREE_HEIGHT = 7;

    public CrystalTreeFeature() {
        super(IDENTIFIER, AetherBlockTypes.SKYROOT_LOG, AetherBlockTypes.CRYSTAL_LEAVES);
    }

    @Override
    public boolean place(WorldFeatureContext context, int x, int y, int z) {
        return place(context, x, y, z, ThreadLocalRandom.current());
    }

    public boolean place(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        return placeInternal(context, x, y, z, random, true);
    }

    public boolean placeFloating(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        return placeInternal(context, x, y, z, random, false);
    }

    private boolean placeInternal(WorldFeatureContext context, int x, int y, int z,
                                  RandomGenerator random, boolean requireGround) {
        if (requireGround && !canGrowOn(context.getBlockState(x, y - 1, z))) {
            return false;
        }
        if (!hasTrunkSpace(context, x, y, z)) {
            return false;
        }

        if (requireGround) {
            placeDirtUnder(context, x, y - 1, z);
        }

        for (int dy = 0; dy < TREE_HEIGHT; dy++) {
            placeLog(context, x, y + dy, z);
        }

        placeCrossArms(context, x, y + 2, z);
        placeCrossArms(context, x, y + 5, z);

        placeRowCrystal(context, x, y + 7, z, 0, random);
        placeRowCrystal(context, x, y + 6, z, 1, random);
        placeRowsDiamond(context, x, y + 5, z, 1, random);
        placeRowCrystal(context, x, y + 5, z, 1, random);
        placeRowCrystal(context, x, y + 4, z, 1, random);
        placeRowsDiamond(context, x, y + 3, z, 1, random);
        placeRowCrystal(context, x, y + 3, z, 1, random);
        placeRowCrystal(context, x, y + 2, z, 2, random);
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
    protected boolean validTreePos(WorldFeatureContext context, int x, int y, int z) {
        return super.validTreePos(context, x, y, z) || context.getBlockState(x, y, z).getBlockType().hasBlockTag(BlockTags.LEAVES);
    }

    private void placeCrossArms(WorldFeatureContext context, int x, int y, int z) {
        placeLogIfValid(context, x + 1, y, z);
        placeLogIfValid(context, x - 1, y, z);
        placeLogIfValid(context, x, y, z + 1);
        placeLogIfValid(context, x, y, z - 1);
    }

    private boolean hasTrunkSpace(WorldFeatureContext context, int x, int y, int z) {
        for (int dy = 0; dy < TREE_HEIGHT; dy++) {
            if (!validTreePos(context, x, y + dy, z)) {
                return false;
            }
        }
        return true;
    }

    private void placeRowCrystal(WorldFeatureContext context, int cx, int cy, int cz,
                                 int radius, RandomGenerator random) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius && Math.abs(dz) == radius && radius > 0) {
                    continue;
                }
                placeCrystalLeaf(context, cx + dx, cy, cz + dz, random);
            }
        }
    }

    private void placeRowsDiamond(WorldFeatureContext context, int cx, int cy, int cz,
                                  int radius, RandomGenerator random) {
        placeRowCrystal(context, cx, cy, cz - 1, radius, random);
        placeRowCrystal(context, cx, cy, cz + 1, radius, random);
        placeRowCrystal(context, cx - 1, cy, cz, radius, random);
        placeRowCrystal(context, cx + 1, cy, cz, radius, random);
    }

    private void placeCrystalLeaf(WorldFeatureContext context, int x, int y, int z,
                                  RandomGenerator random) {
        if (canReplace(context.getBlockState(x, y, z))) {
            if (random.nextInt(5) == 0) {
                context.setBlockState(x, y, z, AetherBlockTypes.CRYSTAL_FRUIT_LEAVES.getDefaultState());
            } else {
                context.setBlockState(x, y, z, leavesType.getDefaultState());
            }
        }
    }
}
