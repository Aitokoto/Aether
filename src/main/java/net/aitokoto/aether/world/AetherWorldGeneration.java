package net.aitokoto.aether.world;

import net.aitokoto.aether.world.feature.tree.CrystalTreeFeature;
import net.aitokoto.aether.world.feature.tree.GoldenOakTreeFeature;
import net.aitokoto.aether.world.feature.tree.SkyrootTreeFeature;
import net.aitokoto.aether.world.generator.AetherNoiser;
import net.aitokoto.aether.world.generator.AetherPopulator;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.world.generator.WorldGenerator;

/**
 * Registers the Aether world generator and tree features.
 */
public final class AetherWorldGeneration {

    private AetherWorldGeneration() {}

    public static void init() {
        // Register tree features (auto-registered in Registries.WORLD_FEATURES via AbstractWorldFeature)
        var skyrootTree = new SkyrootTreeFeature();
        var goldenOakTree = new GoldenOakTreeFeature();
        var crystalTree = new CrystalTreeFeature();

        // Register AETHER world generator factory
        Registries.WORLD_GENERATOR_FACTORIES.register("AETHER", preset -> {
            long seed = parseSeed(preset);
            var populator = new AetherPopulator(seed);
            populator.setTreeFeatures(skyrootTree, goldenOakTree, crystalTree);

            return WorldGenerator.builder()
                    .name("AETHER")
                    .preset(preset)
                    .noisers(new AetherNoiser())
                    .populators(populator)
                    .build();
        });
    }

    private static long parseSeed(String preset) {
        if (preset != null && !preset.isBlank()) {
            for (var entry : preset.split("[,;]")) {
                var parts = entry.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equalsIgnoreCase("seed")) {
                    try {
                        return Long.parseLong(parts[1].trim());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return 0L;
    }
}
