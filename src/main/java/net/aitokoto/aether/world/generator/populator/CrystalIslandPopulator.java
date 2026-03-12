package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.feature.tree.CrystalTreeFeature;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;

/**
 * Places crystal islands with a crystal tree on top.
 * Mirrors MCJE's CrystalIslandFeature: places the crystal tree first, then backfills the island below it.
 */
public class CrystalIslandPopulator extends AetherPopulatorBase {

    private static final long CRYSTAL_ISLAND_SALT = 0x7D04_C31BL;

    private final CrystalTreeFeature crystalTree;

    public CrystalIslandPopulator(long seed, CrystalTreeFeature crystalTree) {
        super(seed);
        this.crystalTree = crystalTree;
    }

    @Override
    public boolean apply(PopulateContext context) {
        if (crystalTree == null) return true;

        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, CRYSTAL_ISLAND_SALT);
        if (random.nextInt(50) != 0) return true;

        int cx = baseX + random.nextInt(16);
        int cy = sampleInclusive(random, 32, 96);
        int cz = baseZ + random.nextInt(16);

        WorldFeatureContext featureContext = new WorldFeatureContext(context.getChunkSource());
        BlockState grass = selectTopMaterial(context, cx, cy, cz);
        BlockState holystone = AetherBlockTypes.HOLYSTONE.getDefaultState();

        if (!crystalTree.placeFloating(featureContext, cx, cy + 1, cz, random)) return true;

        placeCrystalIslandBase(context, cx, cy, cz, grass, holystone);

        return true;
    }

    private BlockState selectTopMaterial(PopulateContext context, int x, int y, int z) {
        BlockState above = context.getBlockState(x, y + 1, z);
        return above.getBlockType() == BlockTypes.WATER
                ? AetherBlockTypes.AETHER_DIRT.getDefaultState()
                : AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();
    }

    private void placeCrystalIslandBase(PopulateContext context, int cx, int cy, int cz,
                                        BlockState grass, BlockState holystone) {
        int[][] cardinals = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        int[][] diagonals = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int layer = 0; layer < 3; layer++) {
            BlockState state = layer == 0 ? grass : holystone;
            int y = cy - layer;

            context.setBlockState(cx, y, cz, state);
            for (int[] dir : cardinals) {
                context.setBlockState(cx + dir[0], y, cz + dir[1], state);
            }

            if (layer != 2) {
                for (int[] dir : cardinals) {
                    context.setBlockState(cx + dir[0] * 2, y, cz + dir[1] * 2, state);
                }
                for (int[] dir : diagonals) {
                    context.setBlockState(cx + dir[0], y, cz + dir[1], state);
                }
            }
        }
    }
}
