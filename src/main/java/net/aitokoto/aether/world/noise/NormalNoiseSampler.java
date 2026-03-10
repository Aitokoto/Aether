package net.aitokoto.aether.world.noise;

/**
 * Minimal {@code NormalNoise} reimplementation for Aether climate sampling.
 * The sampler is intentionally limited to the 2D/3D value path needed by the
 * biome proxy and does not attempt to mirror Minecraft's full random-state API.
 */
public final class NormalNoiseSampler {

    private static final double INPUT_FACTOR = 1.0181268882175227;
    private static final double TARGET_DEVIATION = 1.0 / 6.0;

    private final OctavePerlinNoiseSampler first;
    private final OctavePerlinNoiseSampler second;
    private final double valueFactor;
    private final double maxValue;

    public NormalNoiseSampler(long seed, int firstOctave, double... amplitudes) {
        this.first = new OctavePerlinNoiseSampler(mixSeed(seed, 0x51_7E_2AL), firstOctave, amplitudes);
        this.second = new OctavePerlinNoiseSampler(mixSeed(seed, 0x61_93_44L), firstOctave, amplitudes);

        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int index = 0; index < amplitudes.length; index++) {
            if (amplitudes[index] == 0.0) {
                continue;
            }
            min = Math.min(min, index);
            max = Math.max(max, index);
        }

        int span = max == Integer.MIN_VALUE ? 0 : max - min;
        this.valueFactor = TARGET_DEVIATION / expectedDeviation(span);
        this.maxValue = (this.first.maxValue() + this.second.maxValue()) * this.valueFactor;
    }

    public double sample(double x, double y, double z) {
        double secondX = x * INPUT_FACTOR;
        double secondY = y * INPUT_FACTOR;
        double secondZ = z * INPUT_FACTOR;
        return (this.first.sample(x, y, z) + this.second.sample(secondX, secondY, secondZ)) * this.valueFactor;
    }

    public double maxValue() {
        return this.maxValue;
    }

    private static double expectedDeviation(int span) {
        return 0.1 * (1.0 + 1.0 / (span + 1));
    }

    private static long mixSeed(long seed, long salt) {
        long mixed = seed ^ salt;
        mixed = (mixed ^ (mixed >>> 30)) * 0xBF58_476D_1CE4_E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D0_49BB_1331_11EBL;
        return mixed ^ (mixed >>> 31);
    }
}
