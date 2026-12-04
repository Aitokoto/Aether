package net.aitokoto.aether.world.dimension;

import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.dimension.DimensionType;
import org.allaymc.server.world.dimension.AllayDimensionType;

/**
 * Registers the Aether custom dimension type matching The-Aether's
 * {@code aether:the_aether} dimension type and cloud-height configuration.
 */
public final class AetherDimensionTypes {

    public static DimensionType THE_AETHER;

    private static boolean initialized;

    private AetherDimensionTypes() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        // Matches JE The-Aether's dimension_type/the_aether.json (min_y=0, height=256)
        // and AetherSkyRenderEffects (cloudLevel=9.5F -> 10).
        THE_AETHER = new AllayDimensionType(
                new Identifier("aether", "the_aether"),
                0,
                255,
                true,
                true,
                false,
                false,
                10,
                true
        );

        initialized = true;
    }
}
