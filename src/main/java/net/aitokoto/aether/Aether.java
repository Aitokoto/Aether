package net.aitokoto.aether;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.world.AetherWorldGeneration;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.item.creative.CreativeItemGroup;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.registry.Registries;

public class Aether extends Plugin {

    @Override
    public void onLoad() {
        AetherBlockTypes.init();
        AetherWorldGeneration.init();
        pluginLogger.info("Aether blocks and world generator registered!");
    }

    @Override
    public void onEnable() {
        registerCreativeItems();
        pluginLogger.info("Aether plugin enabled!");
    }

    @Override
    public void onDisable() {
        pluginLogger.info("Aether plugin disabled!");
    }

    private void registerCreativeItems() {
        var category = Registries.CREATIVE_ITEMS.getConstructionCategory();
        var group = category.registerGroup("itemGroup.name.aether", AetherBlockTypes.AETHER_GRASS_BLOCK.getItemType().createItemStack());

        registerBlockItem(group, AetherBlockTypes.AETHER_GRASS_BLOCK);
        registerBlockItem(group, AetherBlockTypes.AETHER_DIRT);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE);
        registerBlockItem(group, AetherBlockTypes.ICESTONE);
        registerBlockItem(group, AetherBlockTypes.QUICKSOIL);
        registerBlockItem(group, AetherBlockTypes.COLD_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.BLUE_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_LOG);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_OAK_LOG);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_LEAVES);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_OAK_LEAVES);
        registerBlockItem(group, AetherBlockTypes.CRYSTAL_LEAVES);
        registerBlockItem(group, AetherBlockTypes.CRYSTAL_FRUIT_LEAVES);
        registerBlockItem(group, AetherBlockTypes.BERRY_BUSH);
    }

    private static void registerBlockItem(CreativeItemGroup group, BlockType<?> blockType) {
        group.registerItem(blockType.getItemType().createItemStack());
    }
}
