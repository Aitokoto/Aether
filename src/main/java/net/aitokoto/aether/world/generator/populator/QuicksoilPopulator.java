package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.generator.context.PopulateContext;

/**
 * Places quicksoil shelves under grass overhangs.
 * Mirrors MCJE's ShelfFeature: scans for overhangs (air with grass above) and places quicksoil disks.
 */
public class QuicksoilPopulator extends AetherPopulatorBase {

    private static final long QUICKSOIL_SALT = 0x11A3_4F2DL;
    private static final double SHELF_RADIUS_SQ = 12.0; // radius ~3.464 = sqrt(12)
    private static final int SHELF_RADIUS = 4; // ceil(sqrt(12))

    public QuicksoilPopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int baseX = chunk.getX() << 4;
        int baseZ = chunk.getZ() << 4;

        var random = createFeatureRandom(chunk.getX(), chunk.getZ(), QUICKSOIL_SALT);
        if (random.nextInt(5) != 0) return true;

        BlockState quicksoil = AetherBlockTypes.QUICKSOIL.getDefaultState();

        for (int x = baseX; x < baseX + 16; x++) {
            for (int z = baseZ; z < baseZ + 16; z++) {
                for (int y = 0; y < 48; y++) {
                    if (context.getBlockState(x, y, z).getBlockType() != BlockTypes.AIR) continue;
                    if (context.getBlockState(x, y + 1, z).getBlockType() != AetherBlockTypes.AETHER_GRASS_BLOCK) continue;
                    if (context.getBlockState(x, y + 2, z).getBlockType() != BlockTypes.AIR) continue;

                    placeDisk(context, quicksoil, x, y, z);
                    break; // Only one shelf per column
                }
            }
        }

        return true;
    }

    private void placeDisk(PopulateContext context, BlockState block, int cx, int cy, int cz) {
        for (int dx = -SHELF_RADIUS; dx <= SHELF_RADIUS; dx++) {
            for (int dz = -SHELF_RADIUS; dz <= SHELF_RADIUS; dz++) {
                if (dx * dx + dz * dz > SHELF_RADIUS_SQ) continue;
                int x = cx + dx;
                int z = cz + dz;
                if (context.getBlockState(x, cy, z).getBlockType() == BlockTypes.AIR) {
                    context.setBlockState(x, cy, z, block);
                }
            }
        }
    }
}
