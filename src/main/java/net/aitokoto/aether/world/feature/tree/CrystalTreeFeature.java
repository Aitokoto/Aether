package net.aitokoto.aether.world.feature.tree;

import net.aitokoto.aether.block.AetherBlockTypes;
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
        super(
                IDENTIFIER,
                AetherBlockTypes.SKYROOT_LOG,
                AetherBlockTypes.CRYSTAL_LEAVES,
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
        return placeInternal(context, x, y, z, random, true);
    }

    public boolean placeFloating(WorldFeatureContext context, int x, int y, int z, RandomGenerator random) {
        return placeInternal(context, x, y, z, random, false);
    }

    private boolean placeInternal(WorldFeatureContext context, int x, int y, int z,
                                  RandomGenerator random, boolean requireGround) {
        if (!(requireGround ? canGenerate(context, x, y, z, TREE_HEIGHT) : canGenerateFloating(context, x, y, z))) {
            return false;
        }

        // Place main trunk
        for (int dy = 0; dy < TREE_HEIGHT; dy++) {
            placeLog(context, x, y + dy, z);
        }

        // Place cross-arms at Y=2 and Y=5 (matches MCJE CrystalTreeTrunkPlacer)
        placeCrossArms(context, x, y + 2, z);
        placeCrossArms(context, x, y + 5, z);

        // Place layered canopy (matches MCJE CrystalFoliagePlacer)
        // Attachment point at y + TREE_HEIGHT (y+7)
        // 6 layers from top (y+7) down to (y+2)

        // Layer 0 (y+7): radius 0 - just center
        placeRowCrystal(context, x, y + 7, z, 0, random);

        // Layer 1 (y+6): radius 1 cross
        placeRowCrystal(context, x, y + 6, z, 1, random);

        // Layer 2 (y+5): diamond + radius 1
        placeRowsDiamond(context, x, y + 5, z, 1, random);
        placeRowCrystal(context, x, y + 5, z, 1, random);

        // Layer 3 (y+4): radius 1 cross
        placeRowCrystal(context, x, y + 4, z, 1, random);

        // Layer 4 (y+3): diamond + radius 1
        placeRowsDiamond(context, x, y + 3, z, 1, random);
        placeRowCrystal(context, x, y + 3, z, 1, random);

        // Layer 5 (y+2): radius 2 (wider base)
        placeRowCrystal(context, x, y + 2, z, 2, random);

        return true;
    }

    private void placeCrossArms(WorldFeatureContext context, int x, int y, int z) {
        if (canPlaceLog(context, x + 1, y, z)) placeLog(context, x + 1, y, z);
        if (canPlaceLog(context, x - 1, y, z)) placeLog(context, x - 1, y, z);
        if (canPlaceLog(context, x, y, z + 1)) placeLog(context, x, y, z + 1);
        if (canPlaceLog(context, x, y, z - 1)) placeLog(context, x, y, z - 1);
    }

    private boolean canGenerateFloating(WorldFeatureContext context, int x, int y, int z) {
        for (int dy = 0; dy < TREE_HEIGHT; dy++) {
            if (!canPlaceLog(context, x, y + dy, z)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Places leaves in a square of given radius, skipping corners
     * (matches MCJE CrystalFoliagePlacer.shouldSkipLocation: |x|==range && |z|==range && range > 0).
     */
    private void placeRowCrystal(WorldFeatureContext context, int cx, int cy, int cz,
                                 int radius, RandomGenerator random) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius && Math.abs(dz) == radius && radius > 0) continue;
                placeCrystalLeaf(context, cx + dx, cy, cz + dz, random);
            }
        }
    }

    /**
     * Places additional rows centered at N/S/E/W from center
     * (matches MCJE CrystalFoliagePlacer.placeLeavesDiamond).
     */
    private void placeRowsDiamond(WorldFeatureContext context, int cx, int cy, int cz,
                                  int radius, RandomGenerator random) {
        placeRowCrystal(context, cx, cy, cz - 1, radius, random);
        placeRowCrystal(context, cx, cy, cz + 1, radius, random);
        placeRowCrystal(context, cx - 1, cy, cz, radius, random);
        placeRowCrystal(context, cx + 1, cy, cz, radius, random);
    }

    private void placeCrystalLeaf(WorldFeatureContext context, int x, int y, int z,
                                  RandomGenerator random) {
        if (canPlaceLeaves(context, x, y, z)) {
            // 4:1 weighted ratio = 20% crystal fruit leaves
            if (random.nextInt(5) == 0) {
                context.setBlockState(x, y, z, AetherBlockTypes.CRYSTAL_FRUIT_LEAVES.getDefaultState());
            } else {
                placeLeaves(context, x, y, z);
            }
        }
    }
}
