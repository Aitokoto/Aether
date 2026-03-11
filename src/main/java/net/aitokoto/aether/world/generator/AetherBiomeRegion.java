package net.aitokoto.aether.world.generator;

import java.util.random.RandomGenerator;

/**
 * Approximation of The-Aether's skyroot biome split used by decoration and
 * chunk biome assignment.
 */
public enum AetherBiomeRegion {
    MEADOW,
    GROVE,
    WOODLAND,
    FOREST;

    public double expectedTreeCount() {
        return switch (this) {
            case MEADOW -> 1.0;
            case GROVE -> 2.1;
            case WOODLAND -> 5.1;
            case FOREST -> 6.1;
        };
    }

    public int sampleTreeCount(RandomGenerator random) {
        return switch (this) {
            case MEADOW -> 1;
            case GROVE -> random.nextInt(10) == 0 ? 3 : 2;
            case WOODLAND -> random.nextInt(10) == 0 ? 6 : 5;
            case FOREST -> random.nextInt(10) == 0 ? 7 : 6;
        };
    }
}
