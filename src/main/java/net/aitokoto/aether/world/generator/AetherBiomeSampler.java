package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.world.noise.NormalNoiseSampler;

/**
 * Approximation of The-Aether's multi-noise biome split for decoration and
 * custom biome assignment.
 * This follows the same broad routing shape as the original dimension:
 * {@code shift_x/shift_z -> shifted temperature/vegetation noise -> threshold map}.
 */
public final class AetherBiomeSampler {

    private static final double XZ_SCALE = 0.25;

    private final NormalNoiseSampler shiftNoise;
    private final NormalNoiseSampler temperatureNoise;
    private final NormalNoiseSampler vegetationNoise;

    public AetherBiomeSampler(long seed) {
        this.shiftNoise = new NormalNoiseSampler(seed + 0x28_61_4DL, -3, 1.0, 1.0, 1.0, 0.0);
        this.temperatureNoise = new NormalNoiseSampler(seed + 0x70_11_5BL, -8, 1.5, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        this.vegetationNoise = new NormalNoiseSampler(seed + 0x7F_26_89L, -7, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    public AetherBiomeRegion sample(int blockX, int blockZ) {
        double shiftX = sampleShiftX(blockX, blockZ);
        double shiftZ = sampleShiftZ(blockX, blockZ);
        double temperature = clamp(this.temperatureNoise.sample(blockX * XZ_SCALE + shiftX, 0.0, blockZ * XZ_SCALE + shiftZ));
        double vegetation = clamp(this.vegetationNoise.sample(blockX * XZ_SCALE + shiftX, 0.0, blockZ * XZ_SCALE + shiftZ));

        return classify(temperature, vegetation);
    }

    private double sampleShiftX(int blockX, int blockZ) {
        return this.shiftNoise.sample(blockX * XZ_SCALE, 0.0, blockZ * XZ_SCALE) * 4.0;
    }

    private double sampleShiftZ(int blockX, int blockZ) {
        return this.shiftNoise.sample(blockZ * XZ_SCALE, blockX * XZ_SCALE, 0.0) * 4.0;
    }

    private static AetherBiomeRegion classify(double temperature, double vegetation) {
        if (temperature < -0.8) {
            return AetherBiomeRegion.MEADOW;
        }
        if (temperature < 0.0) {
            return vegetation < 0.0 ? AetherBiomeRegion.MEADOW : AetherBiomeRegion.FOREST;
        }
        if (temperature < 0.4) {
            if (vegetation < 0.0) {
                return AetherBiomeRegion.GROVE;
            }
            return vegetation < 0.8 ? AetherBiomeRegion.FOREST : AetherBiomeRegion.GROVE;
        }
        if (temperature < 0.93) {
            return vegetation < -0.1 ? AetherBiomeRegion.GROVE : AetherBiomeRegion.FOREST;
        }
        if (temperature < 0.94) {
            if (vegetation < -0.6) {
                return AetherBiomeRegion.MEADOW;
            }
            if (vegetation < -0.3) {
                return AetherBiomeRegion.GROVE;
            }
            return AetherBiomeRegion.FOREST;
        }
        if (vegetation < -0.1) {
            return AetherBiomeRegion.MEADOW;
        }
        if (vegetation < 0.8) {
            return AetherBiomeRegion.WOODLAND;
        }
        return AetherBiomeRegion.FOREST;
    }

    private static double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }
}
