package net.aitokoto.aether.world.biome;

import net.aitokoto.aether.world.generator.AetherBiomeRegion;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.biome.BiomeData;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.biome.BiomeTypes;
import org.allaymc.server.world.biome.AllayBiomeType;

import java.awt.Color;
import java.util.List;

/**
 * Registers Aether custom biomes using values extracted from The-Aether's generated
 * biome JSON files, while falling back to PLAINS for fields that do not exist there.
 */
public final class AetherBiomeTypes {

    public static BiomeType SKYROOT_MEADOW;
    public static BiomeType SKYROOT_GROVE;
    public static BiomeType SKYROOT_WOODLAND;
    public static BiomeType SKYROOT_FOREST;

    private static boolean initialized;

    private AetherBiomeTypes() {}

    public static void init() {
        if (initialized) {
            return;
        }

        // The-Aether's generated biome files currently expose the same climate and water
        // values for all four skyroot biomes. Allay custom biomes tint plants from
        // temperature/downfall, so keeping those original values is the closest match.
        var source = new AetherBiomeSource(0.8f, 0.0f, 0x3F76E4, false);

        SKYROOT_MEADOW = register("skyroot_meadow", source);
        SKYROOT_GROVE = register("skyroot_grove", source);
        SKYROOT_WOODLAND = register("skyroot_woodland", source);
        SKYROOT_FOREST = register("skyroot_forest", source);

        initialized = true;
    }

    public static BiomeType fromRegion(AetherBiomeRegion region) {
        return switch (region) {
            case MEADOW -> SKYROOT_MEADOW;
            case GROVE -> SKYROOT_GROVE;
            case WOODLAND -> SKYROOT_WOODLAND;
            case FOREST -> SKYROOT_FOREST;
        };
    }

    private static BiomeType register(String path, AetherBiomeSource source) {
        return new AllayBiomeType(new Identifier("aether", path), buildBiomeData(source));
    }

    private static BiomeData buildBiomeData(AetherBiomeSource source) {
        var plains = BiomeTypes.PLAINS.getBiomeData();
        return BiomeData.builder()
                .temperature(source.temperature() != null ? source.temperature() : plains.temperature())
                .downfall(source.downfall() != null ? source.downfall() : plains.downfall())
                .redSporeDensity(plains.redSporeDensity())
                .blueSporeDensity(plains.blueSporeDensity())
                .ashDensity(plains.ashDensity())
                .whiteAshDensity(plains.whiteAshDensity())
                .foliageSnow(plains.foliageSnow())
                .depth(plains.depth())
                .scale(plains.scale())
                .mapWaterColor(resolveWaterColor(source.waterColorRgb(), plains))
                .rain(source.rain() != null ? source.rain() : plains.rain())
                .tags(List.copyOf(plains.tags()))
                .build();
    }

    private static Color resolveWaterColor(Integer waterColorRgb, BiomeData plains) {
        if (waterColorRgb == null) {
            return plains.mapWaterColor();
        }

        int red = (waterColorRgb >> 16) & 0xFF;
        int green = (waterColorRgb >> 8) & 0xFF;
        int blue = waterColorRgb & 0xFF;
        return new Color(red, green, blue, plains.mapWaterColor().getAlpha());
    }

    private record AetherBiomeSource(Float temperature, Float downfall, Integer waterColorRgb, Boolean rain) {}
}
