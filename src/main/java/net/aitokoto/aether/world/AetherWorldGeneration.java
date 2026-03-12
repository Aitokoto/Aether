package net.aitokoto.aether.world;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.feature.AetherWorldFeatures;
import net.aitokoto.aether.world.generator.noiser.AetherTerrainNoiser;
import net.aitokoto.aether.world.generator.noiser.BottomAercloudNoiser;
import net.aitokoto.aether.world.generator.populator.*;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.world.generator.WorldGenerator;

/**
 * Registers the Aether world generator and tree features.
 */
public final class AetherWorldGeneration {

    private AetherWorldGeneration() {}

    public static void init() {
        AetherBiomeTypes.init();

        Registries.WORLD_GENERATOR_FACTORIES.register("AETHER", preset -> {
            long seed = parseSeed(preset);

            return WorldGenerator.builder()
                    .name("AETHER")
                    .preset(preset)
                    .noisers(
                            new AetherTerrainNoiser(),
                            new BottomAercloudNoiser()
                    )
                    .populators(
                            new QuicksoilPopulator(seed),
                            new LakePopulator(seed),
                            new SpringPopulator(seed),
                            new OrePopulator(seed),
                            new TreePopulator(seed,
                                    AetherWorldFeatures.SKYROOT_TREE,
                                    AetherWorldFeatures.GOLDEN_OKA_TREE,
                                    AetherWorldFeatures.CRYSTAL_TREE),
                            new VegetationPopulator(seed),
                            new AercloudPopulator(seed),
                            new CrystalIslandPopulator(seed, AetherWorldFeatures.CRYSTAL_TREE)
                    )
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
