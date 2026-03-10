package net.aitokoto.aether.world.noise;

/**
 * Minimal legacy Perlin noise implementation for Minecraft's old blended noise path.
 * This mirrors the legacy octave layout used by Paper's
 * {@code PerlinNoise.createLegacyForBlendedNoise(...)}.
 */
public final class LegacyPerlinNoise {

    private static final double ROUND_OFF = 3.3554432E7;

    private final ImprovedNoise[] noiseLevels;
    private final int firstOctave;
    private final double lowestFreqInputFactor;
    private final double lowestFreqValueFactor;

    /**
     * Constructs the legacy octave layout for octaves {@code [-(numOctaves - 1), 0]}.
     */
    public LegacyPerlinNoise(LegacyRandom random, int numOctaves) {
        this.firstOctave = -(numOctaves - 1);
        this.noiseLevels = new ImprovedNoise[numOctaves];

        int zeroOctaveIndex = -this.firstOctave;
        ImprovedNoise zeroOctaveNoise = new ImprovedNoise(random);
        if (zeroOctaveIndex >= 0 && zeroOctaveIndex < numOctaves) {
            this.noiseLevels[zeroOctaveIndex] = zeroOctaveNoise;
        }

        for (int index = zeroOctaveIndex - 1; index >= 0; index--) {
            this.noiseLevels[index] = new ImprovedNoise(random);
        }

        this.lowestFreqInputFactor = Math.pow(2.0, -zeroOctaveIndex);
        this.lowestFreqValueFactor = Math.pow(2.0, numOctaves - 1) / (Math.pow(2.0, numOctaves) - 1.0);
    }

    public double getValue(double x, double y, double z) {
        return this.getValue(x, y, z, 0.0, 0.0, false);
    }

    public double getValue(double x, double y, double z, double yScale, double yMax, boolean useFixedY) {
        double value = 0.0;
        double inputScale = this.lowestFreqInputFactor;
        double valueScale = this.lowestFreqValueFactor;

        for (ImprovedNoise improvedNoise : this.noiseLevels) {
            if (improvedNoise != null) {
                double sample = improvedNoise.noise(
                        wrap(x * inputScale),
                        useFixedY ? -improvedNoise.yo : wrap(y * inputScale),
                        wrap(z * inputScale),
                        yScale * inputScale,
                        yMax * inputScale
                );
                value += sample * valueScale;
            }
            inputScale *= 2.0;
            valueScale /= 2.0;
        }

        return value;
    }

    public ImprovedNoise getOctaveNoise(int octave) {
        int index = this.noiseLevels.length - 1 - octave;
        if (index < 0 || index >= this.noiseLevels.length) {
            return null;
        }
        return this.noiseLevels[index];
    }

    public double maxBrokenValue(double yMultiplier) {
        return this.edgeValue(yMultiplier + 2.0);
    }

    private double edgeValue(double multiplier) {
        double value = 0.0;
        double valueScale = this.lowestFreqValueFactor;

        for (ImprovedNoise improvedNoise : this.noiseLevels) {
            if (improvedNoise != null) {
                value += multiplier * valueScale;
            }
            valueScale /= 2.0;
        }

        return value;
    }

    public static double wrap(double value) {
        return value - floor(value / ROUND_OFF + 0.5) * ROUND_OFF;
    }

    private static int floor(double value) {
        int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
