package net.aitokoto.aether.world.noise;

/**
 * Minimal reimplementation of Minecraft's old_blended_noise (BlendedNoise).
 * <p>
 * Matches {@code BlendedNoise.createUnseeded(0.25, 0.25, 80.0, 160.0, 8.0)}
 * which is what the original Aether mod uses for skylands terrain.
 * <p>
 * Internal structure:
 * - 16-octave minLimit / maxLimit Perlin noises
 * - 8-octave main Perlin noise for blending
 * - 684.412 coordinate multiplier
 * - clampedLerp blend logic
 */
public final class BlendedNoiseSampler {

    private static final double BASE_MULTIPLIER = 684.412;

    private final LegacyPerlinNoise minLimitNoise;
    private final LegacyPerlinNoise maxLimitNoise;
    private final LegacyPerlinNoise mainNoise;

    private final double xzMultiplier;
    private final double yMultiplier;
    private final double xzFactor;
    private final double yFactor;
    private final double smearScaleMultiplier;

    /**
     * Create a BlendedNoiseSampler matching the Aether's skylands parameters.
     *
     * @param seed             world seed
     * @param xzScale          0.25 for skylands
     * @param yScale           0.25 for skylands
     * @param xzFactor         80.0 for skylands
     * @param yFactor          160.0 for skylands
     * @param smearScaleMultiplier 8.0 for skylands
     */
    public BlendedNoiseSampler(long seed, double xzScale, double yScale,
                                double xzFactor, double yFactor,
                                double smearScaleMultiplier) {
        LegacyRandom random = new LegacyRandom(seed);
        this.minLimitNoise = new LegacyPerlinNoise(random, 16);
        this.maxLimitNoise = new LegacyPerlinNoise(random, 16);
        this.mainNoise = new LegacyPerlinNoise(random, 8);

        this.xzMultiplier = BASE_MULTIPLIER * xzScale;
        this.yMultiplier = BASE_MULTIPLIER * yScale;
        this.xzFactor = xzFactor;
        this.yFactor = yFactor;
        this.smearScaleMultiplier = smearScaleMultiplier;
    }

    /**
     * Sample the blended noise at world coordinates.
     * This matches BlendedNoise.compute() from Minecraft.
     */
    public double sample(double x, double y, double z) {
        double d = x * this.xzMultiplier;
        double d1 = y * this.yMultiplier;
        double d2 = z * this.xzMultiplier;
        double d3 = d / this.xzFactor;
        double d4 = d1 / this.yFactor;
        double d5 = d2 / this.xzFactor;
        double d6 = this.yMultiplier * this.smearScaleMultiplier;
        double d7 = d6 / this.yFactor;

        double minLimit = 0.0;
        double maxLimit = 0.0;
        double main = 0.0;
        double frequency = 1.0;

        for (int octave = 0; octave < 8; octave++) {
            ImprovedNoise octaveNoise = this.mainNoise.getOctaveNoise(octave);
            if (octaveNoise != null) {
                main += octaveNoise.noise(
                        LegacyPerlinNoise.wrap(d3 * frequency),
                        LegacyPerlinNoise.wrap(d4 * frequency),
                        LegacyPerlinNoise.wrap(d5 * frequency),
                        d7 * frequency,
                        d4 * frequency
                ) / frequency;
            }

            frequency /= 2.0;
        }

        double blend = (main / 10.0 + 1.0) / 2.0;
        boolean skipMinLimit = blend >= 1.0;
        boolean skipMaxLimit = blend <= 0.0;
        frequency = 1.0;

        for (int octave = 0; octave < 16; octave++) {
            double sx = LegacyPerlinNoise.wrap(d * frequency);
            double sy = LegacyPerlinNoise.wrap(d1 * frequency);
            double sz = LegacyPerlinNoise.wrap(d2 * frequency);
            double smear = d6 * frequency;

            if (!skipMinLimit) {
                ImprovedNoise octaveNoise = this.minLimitNoise.getOctaveNoise(octave);
                if (octaveNoise != null) {
                    minLimit += octaveNoise.noise(sx, sy, sz, smear, d1 * frequency) / frequency;
                }
            }

            if (!skipMaxLimit) {
                ImprovedNoise octaveNoise = this.maxLimitNoise.getOctaveNoise(octave);
                if (octaveNoise != null) {
                    maxLimit += octaveNoise.noise(sx, sy, sz, smear, d1 * frequency) / frequency;
                }
            }

            frequency /= 2.0;
        }

        return clampedLerp(blend, minLimit / 512.0, maxLimit / 512.0) / 128.0;
    }

    private static double clampedLerp(double delta, double min, double max) {
        if (delta < 0.0) {
            return min;
        }
        if (delta > 1.0) {
            return max;
        }
        return min + delta * (max - min);
    }
}
