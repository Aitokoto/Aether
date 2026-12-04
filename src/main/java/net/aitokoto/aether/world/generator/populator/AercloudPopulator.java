package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.generator.context.PopulateContext;

import java.util.Random;

/**
 * Places small floating aerclouds (cold, blue, golden).
 * Mirrors MCJE's AercloudFeature: segment-based cloud generation.
 */
public class AercloudPopulator extends AetherPopulatorBase {

    private static final long AERCLOUD_SALT = 0x6CF9_5AA2L;

    public AercloudPopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, AERCLOUD_SALT);

        // Cold Aercloud: Y=32-96, 1/7 chance, 16 segments
        if (random.nextInt(7) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 32, 96),
                    baseZ + random.nextInt(16), AetherBlockTypes.COLD_AERCLOUD.getDefaultState(), 16, random);
        }

        // Blue Aercloud: Y=32-96, 1/24 chance, 8 segments
        if (random.nextInt(24) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 32, 96),
                    baseZ + random.nextInt(16), AetherBlockTypes.BLUE_AERCLOUD.getDefaultState(), 8, random);
        }

        // Golden Aercloud: Y=96-128, 1/75 chance, 4 segments
        if (random.nextInt(75) == 0) {
            generateAercloud(context, baseX + random.nextInt(16), sampleInclusive(random, 96, 128),
                    baseZ + random.nextInt(16), AetherBlockTypes.GOLDEN_AERCLOUD.getDefaultState(), 4, random);
        }

        return true;
    }

    private void generateAercloud(PopulateContext context, int originX, int originY, int originZ,
                                  BlockState aercloud, int bounds, Random random) {
        boolean direction = random.nextBoolean();
        int posX = originX - random.nextInt(8);
        int posY = originY;
        int posZ = originZ + (direction ? 8 : 0) - random.nextInt(8);

        int minY = getDimensionMinY(context);
        int maxY = getDimensionMaxY(context);
        for (int amount = 0; amount < bounds; amount++) {
            int xOffset = random.nextInt(2);
            int yOffset = random.nextBoolean() ? random.nextInt(3) - 1 : 0;
            int zOffset = random.nextInt(2);

            if (direction) {
                posX += xOffset;
                posY += yOffset;
                posZ -= zOffset;
            } else {
                posX += xOffset;
                posY += yOffset;
                posZ += zOffset;
            }

            int xLen = random.nextInt(2) + 3;
            int yLen = random.nextInt(1) + 2;
            int zLen = random.nextInt(2) + 3;

            for (int x = posX; x < posX + xLen; x++) {
                for (int y = posY; y < posY + yLen; y++) {
                    for (int z = posZ; z < posZ + zLen; z++) {
                        if (y < minY || y > maxY) continue;
                        if (Math.abs(x - posX) + Math.abs(y - posY) + Math.abs(z - posZ) < 4 + random.nextInt(2)) {
                            if (context.getBlockState(x, y, z).getBlockType() == BlockTypes.AIR) {
                                context.setBlockState(x, y, z, aercloud);
                            }
                        }
                    }
                }
            }
        }
    }
}
