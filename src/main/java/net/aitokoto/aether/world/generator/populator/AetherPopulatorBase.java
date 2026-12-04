package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.generator.AetherGeneratorUtil;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;
import org.allaymc.api.world.generator.function.Populator;

import java.util.Random;

/**
 * Base class for Aether populators, providing shared seed management and world-query utilities.
 */
abstract class AetherPopulatorBase implements Populator {

    protected static final int MIN_Y = 0;
    protected static final int MAX_Y = 127;

    protected final long worldSeed;

    protected AetherPopulatorBase(long seed) {
        this.worldSeed = seed;
    }

    protected Random createFeatureRandom(int chunkX, int chunkZ, long salt) {
        long mixed = AetherGeneratorUtil.mix64(worldSeed ^ salt);
        mixed = AetherGeneratorUtil.mix64(mixed + 0x9E3779B97F4A7C15L * chunkX);
        mixed = AetherGeneratorUtil.mix64(mixed + 0xC2B2AE3D27D4EB4FL * chunkZ);
        return new Random(mixed);
    }

    protected int sampleInclusive(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Triangle-distributed integer in [{@code min}, {@code max}] inclusive,
     * matching MCJE's {@code TrapezoidHeight} with plateau 0 (peaked at the midpoint).
     */
    protected int sampleTriangle(Random random, int min, int max) {
        int span = max - min;
        int half1 = span / 2;
        int half2 = span - half1;
        return min + random.nextInt(half1 + 1) + random.nextInt(half2 + 1);
    }

    protected int getDimensionMinY(PopulateContext context) {
        return context.getCurrentChunk().getDimensionType().getMinHeight();
    }

    protected int getDimensionMaxY(PopulateContext context) {
        return context.getCurrentChunk().getDimensionType().getMaxHeight();
    }

    protected boolean isAercloud(Object blockType) {
        return blockType == AetherBlockTypes.COLD_AERCLOUD ||
               blockType == AetherBlockTypes.BLUE_AERCLOUD ||
               blockType == AetherBlockTypes.GOLDEN_AERCLOUD;
    }

    protected boolean isPlacementSolid(BlockState state) {
        var type = state.getBlockType();
        return type != BlockTypes.AIR &&
               type != BlockTypes.WATER &&
               type != BlockTypes.LAVA &&
               !isAercloud(type);
    }

    protected boolean isIgnoredOceanFloorBlock(BlockState state) {
        var type = state.getBlockType();
        return type == BlockTypes.AIR || type == BlockTypes.WATER || isAercloud(type);
    }

    protected boolean isIgnoredWorldSurfaceBlock(BlockState state) {
        var type = state.getBlockType();
        return type == BlockTypes.AIR || isAercloud(type);
    }

    // ---- Height finders ----

    protected int findWorldSurfaceHeight(PopulateContext context, int x, int z) {
        for (int y = MAX_Y; y >= MIN_Y; y--) {
            if (!isIgnoredWorldSurfaceBlock(context.getBlockState(x, y, z))) {
                return y + 1;
            }
        }
        return MIN_Y;
    }

    protected int findOceanFloorHeight(WorldFeatureContext context, int x, int z) {
        for (int y = MAX_Y; y >= MIN_Y; y--) {
            if (!isIgnoredOceanFloorBlock(context.getBlockState(x, y, z))) {
                return y + 1;
            }
        }
        return MIN_Y;
    }

    protected int getSurfaceWaterDepth(WorldFeatureContext context, int x, int z) {
        int oceanFloorTop = findOceanFloorHeight(context, x, z) - 1;
        if (oceanFloorTop < MIN_Y) return 0;

        int depth = 0;
        for (int y = oceanFloorTop + 1; y <= MAX_Y; y++) {
            if (context.getBlockState(x, y, z).getBlockType() == BlockTypes.WATER) {
                depth++;
            } else {
                break;
            }
        }
        return depth;
    }

    // ---- On-ground position finders ----

    protected int findOnGroundPosition(WorldFeatureContext context, int x, int z, int layer, int verticalBounds) {
        int startY = findOceanFloorHeight(context, x, z);
        int found = 0;

        for (int y = startY; y >= MIN_Y + 1; y--) {
            BlockState state = context.getBlockState(x, y, z);
            BlockState below = context.getBlockState(x, y - 1, z);
            if (state.getBlockType() == BlockTypes.AIR && isPlacementSolid(below) && hasVerticalClearance(context, x, y, z, verticalBounds)) {
                if (found == layer) return y;
                found++;
            }
        }

        return -1;
    }

    protected int findOnGroundPosition(PopulateContext context, int x, int z, int layer, int verticalBounds) {
        int startY = findWorldSurfaceHeight(context, x, z);
        int found = 0;

        for (int y = startY; y >= MIN_Y + 1; y--) {
            BlockState state = context.getBlockState(x, y, z);
            BlockState below = context.getBlockState(x, y - 1, z);
            if (state.getBlockType() == BlockTypes.AIR && isPlacementSolid(below) && hasVerticalClearance(context, x, y, z, verticalBounds)) {
                if (found == layer) return y;
                found++;
            }
        }

        return -1;
    }

    // ---- Vertical clearance checks ----

    protected boolean hasVerticalClearance(WorldFeatureContext context, int x, int y, int z, int verticalBounds) {
        for (int offset = 0; offset < verticalBounds; offset++) {
            if (context.getBlockState(x, y + offset, z).getBlockType() != BlockTypes.AIR) return false;
        }
        return true;
    }

    protected boolean hasVerticalClearance(PopulateContext context, int x, int y, int z, int verticalBounds) {
        for (int offset = 0; offset < verticalBounds; offset++) {
            if (context.getBlockState(x, y + offset, z).getBlockType() != BlockTypes.AIR) return false;
        }
        return true;
    }

    // ---- Fluid scheduling ----

    protected void scheduleFluidUpdate(PopulateContext context, int x, int y, int z) {
        if (y < getDimensionMinY(context) || y > getDimensionMaxY(context)) return;
        var chunk = (x >> 4) == context.getCurrentChunk().getX() && (z >> 4) == context.getCurrentChunk().getZ()
                ? context.getCurrentChunk()
                : context.getChunkSource().getChunk(x >> 4, z >> 4);
        if (chunk == null) return;
        int localX = x & 15;
        int localZ = z & 15;
        if (!chunk.hasScheduledUpdate(localX, y, localZ)) {
            chunk.addScheduledUpdate(localX, y, localZ, 0L);
        }
    }
}
