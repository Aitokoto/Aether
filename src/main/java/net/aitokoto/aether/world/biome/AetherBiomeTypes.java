package net.aitokoto.aether.world.biome;

import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.biome.BiomeData;
import org.allaymc.api.world.biome.BiomeTag;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.biome.BiomeTypes;
import org.allaymc.server.world.biome.AllayBiomeType;

import java.awt.*;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Registers Aether custom biomes using values extracted from The-Aether's generated
 * biome JSON files, while falling back to PLAINS for fields that do not exist there.
 */
public final class AetherBiomeTypes {

    public static BiomeTag TAG_AETHER;

    public static BiomeType SKYROOT_MEADOW;
    public static BiomeType SKYROOT_GROVE;
    public static BiomeType SKYROOT_WOODLAND;
    public static BiomeType SKYROOT_FOREST;

    private static boolean initialized;

    private AetherBiomeTypes() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        TAG_AETHER = new BiomeTag("aether");

        SKYROOT_MEADOW = register("skyroot_meadow");
        SKYROOT_GROVE = register("skyroot_grove");
        SKYROOT_WOODLAND = register("skyroot_woodland");
        SKYROOT_FOREST = register("skyroot_forest");

        initialized = true;
    }

    public static int sampleTreePlacementPasses(BiomeType biomeType, RandomGenerator random) {
        if (biomeType == SKYROOT_MEADOW) {
            return 1;
        }
        if (biomeType == SKYROOT_GROVE) {
            return sampleCountExtra(random, 2, 0.1F, 1);
        }
        if (biomeType == SKYROOT_WOODLAND) {
            return sampleCountExtra(random, 5, 0.1F, 1);
        }
        if (biomeType == SKYROOT_FOREST) {
            return sampleCountExtra(random, 6, 0.1F, 1);
        }
        return 0;
    }

    public static boolean supportsGoldenOakGroves(BiomeType biomeType) {
        return biomeType == SKYROOT_GROVE ||
               biomeType == SKYROOT_WOODLAND ||
               biomeType == SKYROOT_FOREST;
    }

    private static int sampleCountExtra(RandomGenerator random, int baseCount, float extraChance, int extraCount) {
        return baseCount + (random.nextFloat() < extraChance ? extraCount : 0);
    }

    private static BiomeType register(String path) {
        var plains = BiomeTypes.PLAINS.getBiomeData();
        return new AllayBiomeType(
                new Identifier("aether", path),
                BiomeData.builder()
                        .temperature(0.8f)
                        .downfall(0.0f)
                        .redSporeDensity(plains.redSporeDensity())
                        .blueSporeDensity(plains.blueSporeDensity())
                        .ashDensity(plains.ashDensity())
                        .whiteAshDensity(plains.whiteAshDensity())
                        .foliageSnow(plains.foliageSnow())
                        .depth(plains.depth())
                        .scale(plains.scale())
                        .mapWaterColor(new Color(0x3F76E4))
                        .rain(false)
                        .tags(List.of(TAG_AETHER))
                        .build()
        );
    }
}
