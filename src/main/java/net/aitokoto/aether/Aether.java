package net.aitokoto.aether;

import net.aitokoto.aether.block.AetherBlockTypes;
import net.aitokoto.aether.entity.AetherEntityTypes;
import net.aitokoto.aether.world.generator.AetherWorldGeneration;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.item.ItemStack;
import org.allaymc.api.item.creative.CreativeItemGroup;
import org.allaymc.api.item.recipe.Recipe;
import org.allaymc.api.item.recipe.ShapedRecipe;
import org.allaymc.api.item.recipe.ShapelessRecipe;
import org.allaymc.api.item.recipe.descriptor.ItemDescriptor;
import org.allaymc.api.item.recipe.descriptor.ItemTypeDescriptor;
import org.allaymc.api.item.type.ItemTypes;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.utils.identifier.Identifier;

import java.util.List;
import java.util.Map;

public class Aether extends Plugin {

    @Override
    public void onLoad() {
        AetherBlockTypes.init();
        AetherEntityTypes.init();
        AetherWorldGeneration.init();
        pluginLogger.info("Aether blocks, entities, dimension and world generator registered!");
    }

    @Override
    public void onEnable() {
        registerCreativeItems();
        registerRecipes();
        pluginLogger.info("Aether plugin enabled!");
    }

    @Override
    public void onDisable() {
        pluginLogger.info("Aether plugin disabled!");
    }

    private void registerCreativeItems() {
        var category = Registries.CREATIVE_ITEMS.getNatureCategory();
        var group = category.registerGroup("itemGroup.name.aether", AetherBlockTypes.AETHER_GRASS_BLOCK.getItemType().createItemStack());

        registerBlockItem(group, AetherBlockTypes.AETHER_GRASS_BLOCK);
        registerBlockItem(group, AetherBlockTypes.AETHER_DIRT);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE);
        registerBlockItem(group, AetherBlockTypes.MOSSY_HOLYSTONE);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE_BRICKS);
        registerBlockItem(group, AetherBlockTypes.ICESTONE);
        registerBlockItem(group, AetherBlockTypes.QUICKSOIL);
        registerBlockItem(group, AetherBlockTypes.AMBROSIUM_ORE);
        registerBlockItem(group, AetherBlockTypes.ZANITE_ORE);
        registerBlockItem(group, AetherBlockTypes.GRAVITITE_ORE);
        registerBlockItem(group, AetherBlockTypes.COLD_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.BLUE_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_AERCLOUD);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_LOG);
        registerBlockItem(group, AetherBlockTypes.STRIPPED_SKYROOT_LOG);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_OAK_LOG);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_PLANKS);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_LEAVES);
        registerBlockItem(group, AetherBlockTypes.GOLDEN_OAK_LEAVES);
        registerBlockItem(group, AetherBlockTypes.CRYSTAL_LEAVES);
        registerBlockItem(group, AetherBlockTypes.CRYSTAL_FRUIT_LEAVES);
        registerBlockItem(group, AetherBlockTypes.BERRY_BUSH);
        registerBlockItem(group, AetherBlockTypes.WHITE_FLOWER);
        registerBlockItem(group, AetherBlockTypes.PURPLE_FLOWER);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_STAIRS);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE_STAIRS);
        registerBlockItem(group, AetherBlockTypes.MOSSY_HOLYSTONE_STAIRS);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE_BRICK_STAIRS);
        registerBlockItem(group, AetherBlockTypes.ICESTONE_STAIRS);
        registerBlockItem(group, AetherBlockTypes.SKYROOT_SLAB);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE_SLAB);
        registerBlockItem(group, AetherBlockTypes.MOSSY_HOLYSTONE_SLAB);
        registerBlockItem(group, AetherBlockTypes.HOLYSTONE_BRICK_SLAB);
        registerBlockItem(group, AetherBlockTypes.ICESTONE_SLAB);
    }

    private static void registerBlockItem(CreativeItemGroup group, BlockType<?> blockType) {
        group.registerItem(blockType.getItemType().createItemStack());
    }

    private void registerRecipes() {
        Registries.RECIPES.register(recipes -> {
            var skyrootLog = AetherBlockTypes.SKYROOT_LOG.getItemType();
            var skyrootPlanks = AetherBlockTypes.SKYROOT_PLANKS.getItemType();

            // Skyroot Log -> 4 Skyroot Planks
            recipes.put(new Identifier("aether:skyroot_planks"), new ShapelessRecipe(
                    new Identifier("aether:skyroot_planks"),
                    new ItemStack[]{skyrootPlanks.createItemStack(4)},
                    0,
                    new ItemTypeDescriptor[]{new ItemTypeDescriptor(skyrootLog)},
                    ShapelessRecipe.Type.CRAFTING
            ));

            // Skyroot Planks -> Skyroot Stairs (6)
            recipes.put(new Identifier("aether:skyroot_stairs"), new ShapedRecipe(
                    new Identifier("aether:skyroot_stairs"),
                    new ItemStack[]{AetherBlockTypes.SKYROOT_STAIRS.getItemType().createItemStack(4)},
                    0,
                    ShapedRecipe.PatternHelper.build("P  ", "PP ", "PPP"),
                    Map.of('P', new ItemTypeDescriptor(skyrootPlanks))
            ));

            // Skyroot Planks -> Skyroot Slab (6)
            recipes.put(new Identifier("aether:skyroot_slab"), new ShapedRecipe(
                    new Identifier("aether:skyroot_slab"),
                    new ItemStack[]{AetherBlockTypes.SKYROOT_SLAB.getItemType().createItemStack(6)},
                    0,
                    ShapedRecipe.PatternHelper.build(List.of("PPP")),
                    Map.of('P', new ItemTypeDescriptor(skyrootPlanks))
            ));

            // White flower -> white dye
            recipes.put(new Identifier("aether:white_flower_to_dye"), new ShapelessRecipe(
                    new Identifier("aether:white_flower_to_dye"),
                    new ItemStack[]{ItemTypes.WHITE_DYE.createItemStack()},
                    0,
                    new ItemDescriptor[]{new ItemTypeDescriptor(AetherBlockTypes.WHITE_FLOWER.getItemType())},
                    ShapelessRecipe.Type.CRAFTING
            ));

            // Purple flower -> purple dye
            recipes.put(new Identifier("aether:purple_flower_to_dye"), new ShapelessRecipe(
                    new Identifier("aether:purple_flower_to_dye"),
                    new ItemStack[]{ItemTypes.PURPLE_DYE.createItemStack()},
                    0,
                    new ItemDescriptor[]{new ItemTypeDescriptor(AetherBlockTypes.PURPLE_FLOWER.getItemType())},
                    ShapelessRecipe.Type.CRAFTING
            ));

            // Stone stairs and slabs (crafting + stonecutter)
            registerStoneStairsAndSlabRecipes(recipes, "holystone", AetherBlockTypes.HOLYSTONE, AetherBlockTypes.HOLYSTONE_STAIRS, AetherBlockTypes.HOLYSTONE_SLAB);
            registerStoneStairsAndSlabRecipes(recipes, "mossy_holystone", AetherBlockTypes.MOSSY_HOLYSTONE, AetherBlockTypes.MOSSY_HOLYSTONE_STAIRS, AetherBlockTypes.MOSSY_HOLYSTONE_SLAB);
            registerStoneStairsAndSlabRecipes(recipes, "holystone_brick", AetherBlockTypes.HOLYSTONE_BRICKS, AetherBlockTypes.HOLYSTONE_BRICK_STAIRS, AetherBlockTypes.HOLYSTONE_BRICK_SLAB);
            registerStoneStairsAndSlabRecipes(recipes, "icestone", AetherBlockTypes.ICESTONE, AetherBlockTypes.ICESTONE_STAIRS, AetherBlockTypes.ICESTONE_SLAB);
        });
    }

    private static void registerStoneStairsAndSlabRecipes(Map<Identifier, Recipe> recipes, String name, BlockType<?> baseBlock, BlockType<?> stairsBlock, BlockType<?> slabBlock) {
        var baseItem = baseBlock.getItemType();
        var stairsItem = stairsBlock.getItemType();
        var slabItem = slabBlock.getItemType();

        // Crafting: base -> stairs (4)
        recipes.put(new Identifier("aether:" + name + "_stairs"), new ShapedRecipe(
                new Identifier("aether:" + name + "_stairs"),
                new ItemStack[]{stairsItem.createItemStack(4)},
                0,
                ShapedRecipe.PatternHelper.build("B  ", "BB ", "BBB"),
                Map.of('B', new ItemTypeDescriptor(baseItem))
        ));

        // Crafting: base -> slab (6)
        recipes.put(new Identifier("aether:" + name + "_slab"), new ShapedRecipe(
                new Identifier("aether:" + name + "_slab"),
                new ItemStack[]{slabItem.createItemStack(6)},
                0,
                ShapedRecipe.PatternHelper.build(List.of("BBB")),
                Map.of('B', new ItemTypeDescriptor(baseItem))
        ));

        // Stonecutter: base -> stairs (1)
        recipes.put(new Identifier("aether:" + name + "_stairs_from_stonecutter"), new ShapelessRecipe(
                new Identifier("aether:" + name + "_stairs_from_stonecutter"),
                new ItemStack[]{stairsItem.createItemStack(1)},
                0,
                new ItemTypeDescriptor[]{new ItemTypeDescriptor(baseItem)},
                ShapelessRecipe.Type.STONECUTTER
        ));

        // Stonecutter: base -> slab (2)
        recipes.put(new Identifier("aether:" + name + "_slab_from_stonecutter"), new ShapelessRecipe(
                new Identifier("aether:" + name + "_slab_from_stonecutter"),
                new ItemStack[]{slabItem.createItemStack(2)},
                0,
                new ItemTypeDescriptor[]{new ItemTypeDescriptor(baseItem)},
                ShapelessRecipe.Type.STONECUTTER
        ));
    }
}
