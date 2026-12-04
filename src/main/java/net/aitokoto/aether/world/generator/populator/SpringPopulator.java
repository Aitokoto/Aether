package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.generator.context.PopulateContext;

/**
 * Places water springs in holystone faces.
 * Mirrors MCJE's SpringFeature: 30 attempts per chunk, Y=8-128.
 */
public class SpringPopulator extends AetherPopulatorBase {

    private static final long SPRING_SALT = 0x39D1_62E4L;

    public SpringPopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, SPRING_SALT);

        int maxSpringY = Math.min(128, getDimensionMaxY(context) - 1);
        for (int i = 0; i < 30; i++) {
            int x = baseX + random.nextInt(16);
            int y = sampleInclusive(random, 8, maxSpringY);
            int z = baseZ + random.nextInt(16);

            if (!isSpringValidBlock(context.getBlockState(x, y + 1, z))) continue;
            if (!isSpringValidBlock(context.getBlockState(x, y - 1, z))) continue;

            BlockState current = context.getBlockState(x, y, z);
            if (current.getBlockType() != BlockTypes.AIR && !isSpringValidBlock(current)) continue;

            int rockCount = 0;
            int holeCount = 0;
            if (isSpringValidBlock(context.getBlockState(x - 1, y, z))) rockCount++;
            else if (context.getBlockState(x - 1, y, z).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x + 1, y, z))) rockCount++;
            else if (context.getBlockState(x + 1, y, z).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y, z - 1))) rockCount++;
            else if (context.getBlockState(x, y, z - 1).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y, z + 1))) rockCount++;
            else if (context.getBlockState(x, y, z + 1).getBlockType() == BlockTypes.AIR) holeCount++;
            if (isSpringValidBlock(context.getBlockState(x, y - 1, z))) rockCount++;
            else if (context.getBlockState(x, y - 1, z).getBlockType() == BlockTypes.AIR) holeCount++;

            if (rockCount == 4 && holeCount == 1) {
                context.setBlockState(x, y, z, BlockTypes.WATER.getDefaultState());
                scheduleFluidUpdate(context, x, y, z);
            }
        }

        return true;
    }

    private boolean isSpringValidBlock(BlockState state) {
        var type = state.getBlockType();
        return type == AetherBlockTypes.HOLYSTONE ||
               type == AetherBlockTypes.AETHER_DIRT;
    }
}
