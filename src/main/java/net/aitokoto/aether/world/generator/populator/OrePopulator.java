package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.world.generator.context.PopulateContext;

/**
 * Places Aether ore veins (aether dirt, icestone, ambrosium, zanite, gravitite).
 */
public class OrePopulator extends AetherPopulatorBase {

    private static final long ORE_SALT = 0x4AB7_90F3L;

    public OrePopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, ORE_SALT);

        // Aether Dirt ore: size=33, count=20, Y=0-128
        generateOrePass(context, baseX, baseZ, AetherBlockTypes.AETHER_DIRT.getDefaultState(), 33, 20, 0, 128, random);

        // Icestone ore: size=32, count=10, Y=0-128
        generateOrePass(context, baseX, baseZ, AetherBlockTypes.ICESTONE.getDefaultState(), 32, 10, 0, 128, random);

        // Ambrosium ore: size=16, count=20, Y=0-128
        generateOrePass(context, baseX, baseZ, AetherBlockTypes.AMBROSIUM_ORE.getDefaultState(), 16, 20, 0, 128, random);

        // Zanite ore: size=5, count=14, Y=0-75
        generateOrePass(context, baseX, baseZ, AetherBlockTypes.ZANITE_ORE.getDefaultState(), 5, 14, 0, 75, random);

        // Buried gravitite: size=3, count=5, Y=0-74
        generateOrePass(context, baseX, baseZ, AetherBlockTypes.GRAVITITE_ORE.getDefaultState(), 3, 5, 0, 74, random);

        // Exposed gravitite: size=4, count=7, triangle-distributed Y up to 74
        for (int i = 0; i < 7; i++) {
            int y = triangleY(random, 74);
            generateOreVein(context, baseX + random.nextInt(16), y,
                    baseZ + random.nextInt(16), AetherBlockTypes.GRAVITITE_ORE.getDefaultState(), 4, random);
        }

        return true;
    }

    private void generateOrePass(PopulateContext context, int baseX, int baseZ,
                                  BlockState ore, int size, int count, int minY, int maxY,
                                  java.util.Random random) {
        int range = maxY - minY;
        for (int i = 0; i < count; i++) {
            int y = minY + (range > 0 ? random.nextInt(range) : 0);
            generateOreVein(context, baseX + random.nextInt(16), y,
                    baseZ + random.nextInt(16), ore, size, random);
        }
    }

    /** Triangle-distributed Y in [0, maxY]: biased toward the middle. */
    private int triangleY(java.util.Random random, int maxY) {
        return (int) ((random.nextFloat() + random.nextFloat()) * 0.5f * maxY);
    }

    private void generateOreVein(PopulateContext context, int x, int y, int z,
                                 BlockState ore, int size, java.util.Random random) {
        float angle = random.nextFloat() * (float) Math.PI;
        double x1 = x + Math.sin(angle) * size / 8.0;
        double x2 = x - Math.sin(angle) * size / 8.0;
        double z1 = z + Math.cos(angle) * size / 8.0;
        double z2 = z - Math.cos(angle) * size / 8.0;
        double y1 = y + random.nextInt(3) - 2;
        double y2 = y + random.nextInt(3) - 2;

        for (int i = 0; i < size; i++) {
            double t = (double) i / (double) size;
            double cx = x1 + (x2 - x1) * t;
            double cy = y1 + (y2 - y1) * t;
            double cz = z1 + (z2 - z1) * t;
            double radius = (Math.sin(t * Math.PI) + 1.0) * random.nextDouble() * size / 32.0 + 0.5;

            int minX = (int) Math.floor(cx - radius);
            int maxX = (int) Math.floor(cx + radius);
            int minY = (int) Math.floor(cy - radius);
            int maxY = (int) Math.floor(cy + radius);
            int minZ = (int) Math.floor(cz - radius);
            int maxZ = (int) Math.floor(cz + radius);

            for (int bx = minX; bx <= maxX; bx++) {
                double dx = (bx + 0.5 - cx) / radius;
                if (dx * dx >= 1.0) continue;
                for (int by = minY; by <= maxY; by++) {
                    if (by < MIN_Y || by > MAX_Y) continue;
                    double dy = (by + 0.5 - cy) / radius;
                    if (dx * dx + dy * dy >= 1.0) continue;
                    for (int bz = minZ; bz <= maxZ; bz++) {
                        double dz = (bz + 0.5 - cz) / radius;
                        if (dx * dx + dy * dy + dz * dz >= 1.0) continue;
                        BlockState existing = context.getBlockState(bx, by, bz);
                        if (existing.getBlockType() == AetherBlockTypes.HOLYSTONE) {
                            context.setBlockState(bx, by, bz, ore);
                        }
                    }
                }
            }
        }
    }
}
