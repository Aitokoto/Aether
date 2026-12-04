# Aether

[![Build](https://github.com/AllayMC/Aether/actions/workflows/gradle.yml/badge.svg)](https://github.com/AllayMC/Aether/actions/workflows/gradle.yml)
[![Allay API](https://img.shields.io/badge/Allay_API-0.31.0-blue)](https://github.com/AllayMC/Allay)
[![License](https://img.shields.io/github/license/AllayMC/Aether)](LICENSE)

An Aether mod/plugin for the [Allay](https://github.com/AllayMC/Allay) Minecraft: Bedrock Edition server platform, bringing core content and world generation from Java Edition's [The Aether](https://github.com/The-Aether-Team/The-Aether) to Bedrock servers while showcasing Allay's custom content APIs.

## Features

- **Custom Dimension (`aether:the_aether`)**
  - Build height `0` to `255`, skylight enabled, beds enabled, respawn anchors disabled, water does not evaporate.
  - Custom client cloud layer at `Y = 10` (matching JE's `AetherSkyRenderEffects` on MCBE 1.26.60+ clients).
- **JE-Aligned World Generation (`AETHER`)**
  - Floating skylands terrain powered by a reimplementation of Minecraft's `old_blended_noise` pipeline and surface rules.
  - Four custom biomes (`aether:skyroot_meadow`, `aether:skyroot_grove`, `aether:skyroot_woodland`, `aether:skyroot_forest`) with custom sky, fog, water, grass, and foliage colors.
  - Bottom large cold aercloud layer (`large_aercloud`), floating Cold/Blue/Golden Aerclouds, floating Crystal Islands with Crystal Trees, Quicksoil shelves, water lakes and springs, ore veins (Aether Dirt, Icestone, Ambrosium, Zanite, and buried/exposed Gravitite), Skyroot and Golden Oak trees, and surface vegetation (short/tall grass, white and purple flowers, berry bushes).
- **Custom Blocks, Creative Items & Recipes**
  - Terrain and ores: Aether Grass Block, Aether Dirt, Holystone, Mossy Holystone, Holystone Bricks, Icestone, Quicksoil, Ambrosium Ore, Zanite Ore, Gravitite Ore.
  - Aerclouds: Cold, Blue (bounces entities with custom sound unless sneaking), and Golden Aerclouds with fall-damage negation.
  - Wood, leaves, and plants: Skyroot Log (strippable into Stripped Skyroot Log), Golden Oak Log, Skyroot Planks, Skyroot Leaves, Golden Oak Leaves (emitting golden amber particles), Crystal Leaves, Crystal Fruit Leaves, Berry Bush, White Flower, Purple Flower.
  - Stairs and slabs: Skyroot, Holystone, Mossy Holystone, Holystone Brick, and Icestone Stairs (with automatic corner/turn shapes) and Slabs / Double Slabs.
  - Dedicated creative inventory group (`itemGroup.name.aether`) plus crafting and stonecutter recipes.
- **Custom Entities**
  - Passive and Evil Whirlwinds (`aether:passive_whirlwind`, `aether:evil_whirlwind`) with custom particle emitters and natural surface spawning.
- **Embedded Resource Pack**
  - All textures, block/entity geometries, culling rules, client biomes, fogs, particles, sounds, and `en_US` / `zh_CN` language files are bundled directly inside the plugin JAR (`src/main/resources/assets/resource_pack`).

## Requirements

- **Java 21**
- **Allay `0.16.0`+** (Allay API `0.31.0`+)
- **Minecraft: Bedrock Edition `1.26.60`+** recommended for custom dimension cloud-height rendering

## Installation & Setup

1. Download the latest shaded JAR from [GitHub Actions](https://github.com/AllayMC/Aether/actions) or build it locally with `./gradlew shadowJar`.
2. Place `Aether-*-shaded.jar` into your Allay server's `plugins/` directory.
3. Add `aether:the_aether` with the `AETHER` generator to `worlds/world-settings.yml`:

```yaml
worlds:
  world:
    storage-type: LEVELDB
    use-virtual-thread: false
    dimensions:
      minecraft:overworld:
        generator-type: FLAT
        generator-preset: ''
        enable-light-calculation: true
      aether:the_aether:
        generator-type: AETHER
        generator-preset: ''
        enable-light-calculation: true
```

   You can optionally pass a world seed via `generator-preset: 'seed=12345'`.

4. *(Recommended)* Set `resource-pack-settings.force-resource-packs: true` in `server-settings.yml` so joining clients automatically load the bundled Aether resource pack.
5. Start the server and teleport to the dimension in-game:

```text
/world tp world aether:the_aether
```

## Building & Development

```bash
# Build the distributable shaded plugin JAR (output: build/libs/Aether-*-shaded.jar)
./gradlew shadowJar

# Launch a local Allay development server with Aether loaded (working dir: build/run)
./gradlew runServer
```

## Credits

- World generation, blocks, biomes, and entities are inspired by and adapted from [The-Aether-Team/The-Aether](https://github.com/The-Aether-Team/The-Aether).

## License

This project is licensed under the [MIT License](LICENSE).
