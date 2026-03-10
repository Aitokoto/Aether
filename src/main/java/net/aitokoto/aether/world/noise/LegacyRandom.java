package net.aitokoto.aether.world.noise;

/**
 * Minimal reimplementation of Minecraft's legacy java.util.Random-compatible RNG.
 * Matches the sequence that BlendedNoise / PerlinNoise depend on.
 */
public final class LegacyRandom {

    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long ADDEND = 0xBL;
    private static final long MASK = (1L << 48) - 1;

    private long seed;

    public LegacyRandom(long seed) {
        this.setSeed(seed);
    }

    public void setSeed(long seed) {
        this.seed = (seed ^ MULTIPLIER) & MASK;
    }

    private int next(int bits) {
        seed = (seed * MULTIPLIER + ADDEND) & MASK;
        return (int) (seed >>> (48 - bits));
    }

    public int nextInt() {
        return next(32);
    }

    public int nextInt(int bound) {
        if ((bound & (bound - 1)) == 0) {
            return (int) ((bound * (long) next(31)) >> 31);
        }
        int bits, val;
        do {
            bits = next(31);
            val = bits % bound;
        } while (bits - val + (bound - 1) < 0);
        return val;
    }

    public double nextDouble() {
        return (((long) next(26) << 27) + next(27)) * 0x1.0p-53;
    }

    public long nextLong() {
        return ((long) next(32) << 32) + next(32);
    }

    /**
     * Consume values the same way Minecraft's RandomSource.consumeCount does.
     */
    public void consumeCount(int count) {
        for (int i = 0; i < count; i++) {
            nextInt();
        }
    }
}
