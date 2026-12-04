package net.aitokoto.aether.world.generator.populator;

import net.aitokoto.aether.block.AetherBlockTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.generator.context.PopulateContext;

/**
 * Places ellipsoidal water lakes in the Aether.
 * Mirrors MCJE's AetherLakeFeature. 1/15 chance per chunk.
 */
public class LakePopulator extends AetherPopulatorBase {

    private static final long LAKE_SALT = 0x24C8_75B1L;

    public LakePopulator(long seed) {
        super(seed);
    }

    @Override
    public boolean apply(PopulateContext context) {
        var chunk = context.getCurrentChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        var random = createFeatureRandom(chunkX, chunkZ, LAKE_SALT);
        if (random.nextInt(15) != 0) return true;

        int cx = baseX + random.nextInt(16);
        int cz = baseZ + random.nextInt(16);

        int worldSurfaceY = findWorldSurfaceHeight(context, cx, cz);
        if (worldSurfaceY <= MIN_Y + 4) return true;

        int originY = worldSurfaceY - 4;

        // Generate ellipsoidal shape (16x8x16 bounding box, 4-8 random ellipsoids)
        boolean[] shape = new boolean[2048]; // 16 * 16 * 8
        int ellipCount = random.nextInt(4) + 4;

        for (int e = 0; e < ellipCount; e++) {
            double rx = random.nextDouble() * 6.0 + 3.0;
            double ry = random.nextDouble() * 4.0 + 2.0;
            double rz = random.nextDouble() * 6.0 + 3.0;
            double ecx = random.nextDouble() * (16.0 - rx - 2.0) + 1.0 + rx / 2.0;
            double ecy = random.nextDouble() * (8.0 - ry - 4.0) + 2.0 + ry / 2.0;
            double ecz = random.nextDouble() * (16.0 - rz - 2.0) + 1.0 + rz / 2.0;

            for (int lx = 1; lx < 15; lx++) {
                for (int lz = 1; lz < 15; lz++) {
                    for (int ly = 1; ly < 7; ly++) {
                        double dx = (lx - ecx) / (rx / 2.0);
                        double dy = (ly - ecy) / (ry / 2.0);
                        double dz = (lz - ecz) / (rz / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0) {
                            shape[(lx * 16 + lz) * 8 + ly] = true;
                        }
                    }
                }
            }
        }

        // Validate edges
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    boolean isEdge = !shape[(lx * 16 + lz) * 8 + ly] && (
                            (lx < 15 && shape[((lx + 1) * 16 + lz) * 8 + ly]) ||
                            (lx > 0 && shape[((lx - 1) * 16 + lz) * 8 + ly]) ||
                            (lz < 15 && shape[(lx * 16 + lz + 1) * 8 + ly]) ||
                            (lz > 0 && shape[(lx * 16 + (lz - 1)) * 8 + ly]) ||
                            (ly < 7 && shape[(lx * 16 + lz) * 8 + ly + 1]) ||
                            (ly > 0 && shape[(lx * 16 + lz) * 8 + (ly - 1)]));
                    if (isEdge) {
                        int wx = cx - 8 + lx;
                        int wy = originY + ly;
                        int wz = cz - 8 + lz;
                        BlockState edgeState = context.getBlockState(wx, wy, wz);
                        if (ly >= 4 && edgeState.getBlockType() == BlockTypes.WATER) return true;
                        if (ly < 4 && !isLakeBoundarySolid(edgeState)) return true;
                    }
                }
            }
        }

        BlockState water = BlockTypes.WATER.getDefaultState();
        BlockState air = BlockTypes.AIR.getDefaultState();
        BlockState grassTop = AetherBlockTypes.AETHER_GRASS_BLOCK.getDefaultState();

        // Place water (bottom 4 layers) and air (top 4 layers)
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    if (!shape[(lx * 16 + lz) * 8 + ly]) continue;
                    int wx = cx - 8 + lx;
                    int wy = originY + ly;
                    int wz = cz - 8 + lz;
                    BlockState existing = context.getBlockState(wx, wy, wz);
                    if (canReplaceLakeBlock(existing)) {
                        if (ly >= 4) {
                            context.setBlockState(wx, wy, wz, air);
                        } else {
                            context.setBlockState(wx, wy, wz, water);
                            scheduleFluidUpdate(context, wx, wy, wz);
                            convertSubmergedGrassToDirt(context, wx, wy - 1, wz);
                        }
                    }
                }
            }
        }

        // Place grass on exposed dirt around lake (top surface)
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 4; ly < 8; ly++) {
                    if (!shape[(lx * 16 + lz) * 8 + ly]) continue;
                    int wx = cx - 8 + lx;
                    int wy = originY + ly - 1;
                    int wz = cz - 8 + lz;
                    if (context.getBlockState(wx, wy, wz).getBlockType() == AetherBlockTypes.AETHER_DIRT
                            && isExposedToSky(context, wx, wy + 1, wz)) {
                        context.setBlockState(wx, wy, wz, grassTop);
                    }
                }
            }
        }

        return true;
    }

    private boolean isLakeBoundarySolid(BlockState state) {
        var type = state.getBlockType();
        if (type == BlockTypes.WATER) {
            return true;
        }
        return state.getBlockStateData().isSolid() && !isAercloud(type);
    }

    private boolean isExposedToSky(PopulateContext context, int x, int startY, int z) {
        for (int y = startY; y <= MAX_Y; y++) {
            var state = context.getBlockState(x, y, z);
            if (state.getBlockStateData().lightDampening() > 0 && !isAercloud(state.getBlockType())) {
                return false;
            }
        }
        return true;
    }

    private boolean canReplaceLakeBlock(BlockState state) {
        return !isAercloud(state.getBlockType());
    }

    private void convertSubmergedGrassToDirt(PopulateContext context, int x, int y, int z) {
        if (y < MIN_Y || y > MAX_Y) return;
        if (context.getBlockState(x, y, z).getBlockType() == AetherBlockTypes.AETHER_GRASS_BLOCK) {
            context.setBlockState(x, y, z, AetherBlockTypes.AETHER_DIRT.getDefaultState());
        }
    }
}
