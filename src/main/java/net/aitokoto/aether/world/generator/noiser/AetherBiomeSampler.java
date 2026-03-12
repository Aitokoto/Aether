package net.aitokoto.aether.world.generator.noiser;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.noise.NormalNoiseSampler;
import org.allaymc.api.world.biome.BiomeType;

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

    public BiomeType sample(int blockX, int blockZ) {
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

    private static BiomeType classify(double temperature, double vegetation) {
        if (temperature < -0.8) {
            return AetherBiomeTypes.SKYROOT_MEADOW;
        }
        if (temperature < 0.0) {
            return vegetation < 0.0
                    ? AetherBiomeTypes.SKYROOT_MEADOW
                    : AetherBiomeTypes.SKYROOT_FOREST;
        }
        if (temperature < 0.4) {
            if (vegetation < 0.0) {
                return AetherBiomeTypes.SKYROOT_GROVE;
            }
            return vegetation < 0.8
                    ? AetherBiomeTypes.SKYROOT_FOREST
                    : AetherBiomeTypes.SKYROOT_GROVE;
        }
        if (temperature < 0.93) {
            return vegetation < -0.1
                    ? AetherBiomeTypes.SKYROOT_GROVE
                    : AetherBiomeTypes.SKYROOT_FOREST;
        }
        if (temperature < 0.94) {
            if (vegetation < -0.6) {
                return AetherBiomeTypes.SKYROOT_MEADOW;
            }
            if (vegetation < -0.3) {
                return AetherBiomeTypes.SKYROOT_GROVE;
            }
            return AetherBiomeTypes.SKYROOT_FOREST;
        }
        if (vegetation < -0.1) {
            return AetherBiomeTypes.SKYROOT_MEADOW;
        }
        if (vegetation < 0.8) {
            return AetherBiomeTypes.SKYROOT_WOODLAND;
        }
        return AetherBiomeTypes.SKYROOT_FOREST;
    }

    private static double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }
}
