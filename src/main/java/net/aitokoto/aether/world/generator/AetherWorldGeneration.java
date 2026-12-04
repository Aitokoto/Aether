package net.aitokoto.aether.world.generator;

import net.aitokoto.aether.world.biome.AetherBiomeTypes;
import net.aitokoto.aether.world.dimension.AetherDimensionTypes;
import net.aitokoto.aether.world.feature.AetherWorldFeatures;
import net.aitokoto.aether.world.generator.noiser.AetherTerrainNoiser;
import net.aitokoto.aether.world.generator.noiser.BottomAercloudNoiser;
import net.aitokoto.aether.world.generator.populator.*;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.world.WorldData;
import org.allaymc.api.world.gamerule.GameRule;
import org.allaymc.api.world.generator.WorldGenerator;

/**
 * Registers the Aether dimension type, biomes, and world generator.
 */
public final class AetherWorldGeneration {

    private AetherWorldGeneration() {}

    public static void init() {
        AetherDimensionTypes.init();
        AetherBiomeTypes.init();
        Registries.WORLD_GENERATOR_FACTORIES.register("AETHER", preset -> {
            long seed = AetherGeneratorUtil.parseSeed(preset);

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
                            new OrePopulator(seed),
                            new SpringPopulator(seed),
                            new TreePopulator(seed,
                                    AetherWorldFeatures.SKYROOT_TREE,
                                    AetherWorldFeatures.GOLDEN_OKA_TREE),
                            new GoldenOakGrovePopulator(seed, AetherWorldFeatures.GOLDEN_OKA_TREE),
                            new VegetationPopulator(seed),
                            new CrystalIslandPopulator(seed, AetherWorldFeatures.CRYSTAL_TREE),
                            new AercloudPopulator(seed)
                    )
                    .onDimensionSet(dimension -> {
                        dimension.getWorld().getWorldData().setGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE, false);
                        dimension.getWorld().getWorldData().setTimeOfDay(WorldData.TIME_NOON);
                        dimension.getScheduler().scheduleRepeating(dimension, new WhirlwindSpawner(dimension), WhirlwindSpawner.SPAWN_PERIOD_TICKS);
                    })
                    .build();
        });
    }
}
