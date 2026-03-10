package net.aitokoto.aether.world.noise;

/**
 * Minimal multi-octave Perlin sampler modeled after Minecraft's modern
 * {@code PerlinNoise}. This is used for climate channels where The-Aether
 * relies on shifted {@code NormalNoise}, while the terrain body itself still
 * uses the old blended-noise path.
 */
public final class OctavePerlinNoiseSampler {

    private final ImprovedNoise[] noiseLevels;
    private final double[] amplitudes;
    private final double lowestFreqInputFactor;
    private final double lowestFreqValueFactor;

    public OctavePerlinNoiseSampler(long seed, int firstOctave, double... amplitudes) {
        this.amplitudes = amplitudes.clone();
        this.noiseLevels = new ImprovedNoise[amplitudes.length];

        for (int index = 0; index < amplitudes.length; index++) {
            if (amplitudes[index] == 0.0) {
                continue;
            }
            int octave = firstOctave + index;
            this.noiseLevels[index] = new ImprovedNoise(new LegacyRandom(mixSeed(seed, octave)));
        }

        int zeroOctaveIndex = -firstOctave;
        this.lowestFreqInputFactor = Math.pow(2.0, -zeroOctaveIndex);
        this.lowestFreqValueFactor = Math.pow(2.0, amplitudes.length - 1) / (Math.pow(2.0, amplitudes.length) - 1.0);
    }

    public double sample(double x, double y, double z) {
        double value = 0.0;
        double inputScale = this.lowestFreqInputFactor;
        double valueScale = this.lowestFreqValueFactor;

        for (int i = 0; i < this.noiseLevels.length; i++) {
            ImprovedNoise noise = this.noiseLevels[i];
            if (noise != null) {
                value += this.amplitudes[i] * noise.noise(
                        LegacyPerlinNoise.wrap(x * inputScale),
                        LegacyPerlinNoise.wrap(y * inputScale),
                        LegacyPerlinNoise.wrap(z * inputScale)
                ) * valueScale;
            }

            inputScale *= 2.0;
            valueScale /= 2.0;
        }

        return value;
    }

    public double maxValue() {
        double value = 0.0;
        double valueScale = this.lowestFreqValueFactor;

        for (int i = 0; i < this.noiseLevels.length; i++) {
            if (this.noiseLevels[i] != null) {
                value += this.amplitudes[i] * 2.0 * valueScale;
            }
            valueScale /= 2.0;
        }

        return value;
    }

    private static long mixSeed(long seed, int octave) {
        long mixed = seed ^ (0x9E37_79B9_7F4A_7C15L * octave);
        mixed = (mixed ^ (mixed >>> 30)) * 0xBF58_476D_1CE4_E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D0_49BB_1331_11EBL;
        return mixed ^ (mixed >>> 31);
    }
}
