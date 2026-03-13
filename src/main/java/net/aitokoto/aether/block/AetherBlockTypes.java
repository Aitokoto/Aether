package net.aitokoto.aether.block;

import net.aitokoto.aether.block.component.aercloud.BlockAercloudBaseComponentImpl;
import net.aitokoto.aether.block.component.aercloud.BlockBlueAercloudBaseComponentImpl;
import net.aitokoto.aether.block.component.leaves.BlockBerryBushBaseComponentImpl;
import net.aitokoto.aether.block.component.leaves.BlockGoldenOakLeavesBaseComponentImpl;
import net.aitokoto.aether.block.component.slab.AetherDoubleSlabBaseComponentImpl;
import net.aitokoto.aether.block.component.slab.AetherSlabBaseComponentImpl;
import net.aitokoto.aether.block.component.stairs.AetherStairsBaseComponentImpl;
import net.aitokoto.aether.block.component.stairs.AetherStairsHelper;
import net.aitokoto.aether.block.property.AetherBlockPropertyTypes;
import net.aitokoto.aether.block.property.enums.AetherStairShape;
import org.allaymc.api.block.data.BlockFace;
import org.allaymc.api.block.data.BlockStateData;
import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.property.enums.MinecraftVerticalHalf;
import org.allaymc.api.block.property.enums.PillarAxis;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.item.data.ItemTags;
import org.allaymc.api.math.voxelshape.VoxelShape;
import org.allaymc.server.block.component.BlockStateDataComponentImpl;
import org.allaymc.server.block.component.BlockStrippableComponentImpl;
import org.allaymc.server.block.component.flower.BlockSmallFlowerBaseComponentImpl;
import org.allaymc.server.block.component.plant.BlockLeavesBaseComponentImpl;
import org.allaymc.server.block.impl.*;
import org.allaymc.server.block.type.AllayBlockType;
import org.allaymc.server.block.type.BlockStateDefinition;
import org.allaymc.server.block.type.BlockStateDefinition.MaterialInstance;
import org.allaymc.server.block.type.BlockStateDefinition.Materials;
import org.allaymc.server.block.type.BlockStateDefinition.Transformation;
import org.allaymc.server.block.type.CustomBlockDefinitionGenerator;

import java.util.Set;
import java.util.function.Consumer;

public final class AetherBlockTypes {

    // Terrain
    public static BlockType<?> AETHER_GRASS_BLOCK;
    public static BlockType<?> AETHER_DIRT;
    public static BlockType<?> HOLYSTONE;
    public static BlockType<?> MOSSY_HOLYSTONE;
    public static BlockType<?> HOLYSTONE_BRICKS;
    public static BlockType<?> ICESTONE;
    public static BlockType<?> QUICKSOIL;

    // Ores
    public static BlockType<?> AMBROSIUM_ORE;
    public static BlockType<?> ZANITE_ORE;
    public static BlockType<?> GRAVITITE_ORE;

    // Aerclouds
    public static BlockType<?> COLD_AERCLOUD;
    public static BlockType<?> BLUE_AERCLOUD;
    public static BlockType<?> GOLDEN_AERCLOUD;

    // Logs & Wood
    public static BlockType<?> SKYROOT_LOG;
    public static BlockType<?> STRIPPED_SKYROOT_LOG;
    public static BlockType<?> GOLDEN_OAK_LOG;

    // Planks
    public static BlockType<?> SKYROOT_PLANKS;

    // Leaves
    public static BlockType<?> SKYROOT_LEAVES;
    public static BlockType<?> GOLDEN_OAK_LEAVES;
    public static BlockType<?> CRYSTAL_LEAVES;
    public static BlockType<?> CRYSTAL_FRUIT_LEAVES;
    public static BlockType<?> BERRY_BUSH;

    // Flowers
    public static BlockType<?> WHITE_FLOWER;
    public static BlockType<?> PURPLE_FLOWER;

    // Stairs
    public static BlockType<?> SKYROOT_STAIRS;
    public static BlockType<?> HOLYSTONE_STAIRS;
    public static BlockType<?> MOSSY_HOLYSTONE_STAIRS;
    public static BlockType<?> HOLYSTONE_BRICK_STAIRS;
    public static BlockType<?> ICESTONE_STAIRS;

    // Slabs
    public static BlockType<?> SKYROOT_SLAB;
    public static BlockType<?> SKYROOT_DOUBLE_SLAB;
    public static BlockType<?> HOLYSTONE_SLAB;
    public static BlockType<?> HOLYSTONE_DOUBLE_SLAB;
    public static BlockType<?> MOSSY_HOLYSTONE_SLAB;
    public static BlockType<?> MOSSY_HOLYSTONE_DOUBLE_SLAB;
    public static BlockType<?> HOLYSTONE_BRICK_SLAB;
    public static BlockType<?> HOLYSTONE_BRICK_DOUBLE_SLAB;
    public static BlockType<?> ICESTONE_SLAB;
    public static BlockType<?> ICESTONE_DOUBLE_SLAB;

    private AetherBlockTypes() {
    }

    public static void init() {
        initTerrain();
        initOres();
        initAerclouds();
        initLogs();
        initPlanks();
        initLeaves();
        initFlowers();
        initStairs();
        initSlabs();
    }

    private static void initTerrain() {
        AETHER_GRASS_BLOCK = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:aether_grass_block")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.6f)
                                .requiresCorrectToolForDrops(false)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder()
                                        .any("aether_dirt")
                                        .face(BlockFace.UP, "aether_grass_block_top")
                                        .sides("aether_grass_block_side"))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.DIRT, BlockTags.GRASS, BlockTags.IS_SHOVEL_ITEM_DESTRUCTIBLE))
                .build();

        AETHER_DIRT = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:aether_dirt")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.5f)
                                .requiresCorrectToolForDrops(false)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("aether_dirt"))
                .setBlockTags(Set.of(BlockTags.DIRT, BlockTags.IS_SHOVEL_ITEM_DESTRUCTIBLE))
                .build();

        HOLYSTONE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:holystone")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(1.5f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("holystone"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();

        MOSSY_HOLYSTONE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:mossy_holystone")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(1.5f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("mossy_holystone"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();

        HOLYSTONE_BRICKS = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:holystone_bricks")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(1.5f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("holystone_bricks"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.STONE_BRICKS)))
                .build();

        ICESTONE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:icestone")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(3.0f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("icestone"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();

        QUICKSOIL = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:quicksoil")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.5f)
                                .friction(1.0f)
                                .requiresCorrectToolForDrops(false)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("quicksoil"))
                .setBlockTags(Set.of(BlockTags.SAND, BlockTags.IS_SHOVEL_ITEM_DESTRUCTIBLE))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.SAND)))
                .build();
    }

    private static void initOres() {
        AMBROSIUM_ORE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:ambrosium_ore")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(3.0f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("ambrosium_ore"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();

        ZANITE_ORE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:zanite_ore")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(3.0f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("zanite_ore"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();

        GRAVITITE_ORE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:gravitite_ore")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(5.0f)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("gravitite_ore"))
                .setBlockTags(Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE))
                .build();
    }

    private static void initAerclouds() {
        var aercloudData = BlockStateData.builder()
                .hardness(0f)
                .isSolid(false)
                .lightDampening(3)
                .collisionShape(VoxelShape.builder().solid(0, 0, 0, 1, 0.1, 1).build())
                .build();

        var aercloudGeometry = BlockStateDefinition.Geometry.builder()
                .identifier("geometry.aether.aercloud")
                .culling("aether:culling.aercloud")
                .build();

        COLD_AERCLOUD = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:cold_aercloud")
                .setBaseComponentSupplier(BlockAercloudBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(aercloudData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(aercloudGeometry)
                                .materials(Materials.builder().any(buildAercloudMI("cold_aercloud")))
                                .build()
                ))
                .build();

        GOLDEN_AERCLOUD = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:golden_aercloud")
                .setBaseComponentSupplier(BlockAercloudBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(aercloudData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(aercloudGeometry)
                                .materials(Materials.builder().any(buildAercloudMI("golden_aercloud")))
                                .build()
                ))
                .build();

        BLUE_AERCLOUD = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:blue_aercloud")
                .setBaseComponentSupplier(BlockBlueAercloudBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        aercloudData.toBuilder()
                                .collisionShape(VoxelShape.builder().solid(0, 0, 0, 1, 1, 1).build())
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(aercloudGeometry)
                                .materials(Materials.builder().any(buildAercloudMI("blue_aercloud")))
                                .build()
                ))
                .build();
    }

    private static MaterialInstance buildAercloudMI(String texture) {
        return MaterialInstance.builder()
                .texture(texture)
                .ambientOcclusion(true)
                .faceDimming(true)
                .build();
    }

    private static void initLogs() {
        var logData = BlockStateData.builder()
                .hardness(2.0f)
                .requiresCorrectToolForDrops(false)
                .build();

        // Stripped skyroot log must be registered first (referenced by skyroot log's strippable component)
        STRIPPED_SKYROOT_LOG = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:stripped_skyroot_log")
                .setProperties(BlockPropertyTypes.PILLAR_AXIS)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(logData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.of(state -> {
                    var axis = state.getPropertyValue(BlockPropertyTypes.PILLAR_AXIS);
                    var materials = Materials.builder()
                            .any("stripped_skyroot_log_side")
                            .face(BlockFace.UP, "stripped_skyroot_log_top")
                            .face(BlockFace.DOWN, "stripped_skyroot_log_top");
                    var builder = BlockStateDefinition.builder().materials(materials);
                    applyPillarTransformation(builder, axis);
                    return builder.build();
                }))
                .setBlockTags(Set.of(BlockTags.LOG, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE, BlockTags.LEAVES_SUPPORTER))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.LOGS, ItemTags.LOGS_THAT_BURN)))
                .build();

        SKYROOT_LOG = AllayBlockType
                .builder(BlockWoodBehaviorImpl.class)
                .identifier("aether:skyroot_log")
                .setProperties(BlockPropertyTypes.PILLAR_AXIS)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(logData))
                .addComponent(new BlockStrippableComponentImpl(() -> STRIPPED_SKYROOT_LOG))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.of(state -> {
                    var axis = state.getPropertyValue(BlockPropertyTypes.PILLAR_AXIS);
                    var materials = Materials.builder()
                            .any("skyroot_log_side")
                            .face(BlockFace.UP, "skyroot_log_top")
                            .face(BlockFace.DOWN, "skyroot_log_top");
                    var builder = BlockStateDefinition.builder().materials(materials);
                    applyPillarTransformation(builder, axis);
                    return builder.build();
                }))
                .setBlockTags(Set.of(BlockTags.LOG, BlockTags.WOOD, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE, BlockTags.LEAVES_SUPPORTER))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.LOGS, ItemTags.LOGS_THAT_BURN)))
                .build();

        GOLDEN_OAK_LOG = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:golden_oak_log")
                .setProperties(BlockPropertyTypes.PILLAR_AXIS)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(logData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.of(state -> {
                    var axis = state.getPropertyValue(BlockPropertyTypes.PILLAR_AXIS);
                    var materials = Materials.builder()
                            .any("golden_oak_log_side")
                            .face(BlockFace.UP, "golden_oak_log_top")
                            .face(BlockFace.DOWN, "golden_oak_log_top");
                    var builder = BlockStateDefinition.builder().materials(materials);
                    applyPillarTransformation(builder, axis);
                    return builder.build();
                }))
                .setBlockTags(Set.of(BlockTags.LOG, BlockTags.WOOD, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE, BlockTags.LEAVES_SUPPORTER))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.LOGS, ItemTags.LOGS_THAT_BURN)))
                .build();
    }

    private static void initPlanks() {
        SKYROOT_PLANKS = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:skyroot_planks")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(2.0f)
                                .requiresCorrectToolForDrops(false)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("skyroot_planks"))
                .setBlockTags(Set.of(BlockTags.WOOD, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE))
                .customizeItemType(builder -> builder.setItemTags(Set.of(ItemTags.PLANKS)))
                .build();
    }

    private static void applyPillarTransformation(BlockStateDefinition.BlockStateDefinitionBuilder builder, PillarAxis axis) {
        switch (axis) {
            case X -> builder.transformation(Transformation.builder().rz(90).build());
            case Z -> builder.transformation(Transformation.builder().rx(90).build());
            // Y is default, no transformation needed
        }
    }

    private static void initLeaves() {
        var leavesData = BlockStateData.builder()
                .hardness(0.2f)
                .isSolid(false)
                .lightDampening(8)
                .requiresCorrectToolForDrops(false)
                .build();

        var leavesGeometry = BlockStateDefinition.Geometry.builder()
                .identifier("geometry.aether.leaves")
                .culling("aether:culling.leaves")
                .cullingLayer("minecraft:culling_layer.leaves")
                .build();

        SKYROOT_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:skyroot_leaves")
                .setProperties(BlockPropertyTypes.PERSISTENT_BIT, BlockPropertyTypes.UPDATE_BIT)
                .setBaseComponentSupplier(blockType -> new BlockLeavesBaseComponentImpl(blockType, () -> null, false, false))
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(leavesGeometry)
                                .materials(Materials.builder().any(buildLeavesMI("skyroot_leaves")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.LEAVES, BlockTags.IS_HOE_ITEM_DESTRUCTIBLE))
                .build();

        GOLDEN_OAK_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:golden_oak_leaves")
                .setProperties(BlockPropertyTypes.PERSISTENT_BIT, BlockPropertyTypes.UPDATE_BIT)
                .setBaseComponentSupplier(BlockGoldenOakLeavesBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(leavesGeometry)
                                .materials(Materials.builder().any(buildLeavesMI("golden_oak_leaves")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.LEAVES, BlockTags.IS_HOE_ITEM_DESTRUCTIBLE))
                .build();

        CRYSTAL_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:crystal_leaves")
                .setProperties(BlockPropertyTypes.PERSISTENT_BIT, BlockPropertyTypes.UPDATE_BIT)
                .setBaseComponentSupplier(blockType -> new BlockLeavesBaseComponentImpl(blockType, () -> null, false, false))
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(leavesGeometry)
                                .materials(Materials.builder().any(buildLeavesMI("crystal_leaves")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.LEAVES, BlockTags.IS_HOE_ITEM_DESTRUCTIBLE))
                .build();

        CRYSTAL_FRUIT_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:crystal_fruit_leaves")
                .setProperties(BlockPropertyTypes.PERSISTENT_BIT, BlockPropertyTypes.UPDATE_BIT)
                .setBaseComponentSupplier(blockType -> new BlockLeavesBaseComponentImpl(blockType, () -> null, false, false))
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(leavesGeometry)
                                .materials(Materials.builder().any(buildLeavesMI("crystal_fruit_leaves")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.LEAVES, BlockTags.IS_HOE_ITEM_DESTRUCTIBLE))
                .build();

        BERRY_BUSH = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:berry_bush")
                .setProperties(BlockPropertyTypes.PERSISTENT_BIT, BlockPropertyTypes.UPDATE_BIT)
                .setBaseComponentSupplier(BlockBerryBushBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(leavesGeometry)
                                .materials(Materials.builder().any(buildLeavesMI("berry_bush")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.LEAVES, BlockTags.IS_HOE_ITEM_DESTRUCTIBLE))
                .build();
    }

    private static MaterialInstance buildLeavesMI(String texture) {
        return MaterialInstance.builder()
                .texture(texture)
                .renderMethod(BlockStateDefinition.RenderMethod.ALPHA_TEST_TO_OPAQUE)
                .ambientOcclusion(true)
                .faceDimming(true)
                .build();
    }

    private static void initFlowers() {
        var flowerData = BlockStateData.builder()
                .hardness(0f)
                .isSolid(false)
                .collisionShape(VoxelShape.EMPTY)
                .shape(VoxelShape.builder().solid(0.3, 0, 0.3, 0.7, 0.6, 0.7).build())
                .requiresCorrectToolForDrops(false)
                .lightDampening(0)
                .build();

        var crossGeometry = BlockStateDefinition.Geometry.builder()
                .identifier("geometry.aether.cross")
                .build();

        WHITE_FLOWER = AllayBlockType
                .builder(BlockSmallFlowerImpl.class)
                .identifier("aether:white_flower")
                .setBaseComponentSupplier(BlockSmallFlowerBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(flowerData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(crossGeometry)
                                .materials(Materials.builder().any(buildFlowerMI("white_flower")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.PLANT))
                .build();

        PURPLE_FLOWER = AllayBlockType
                .builder(BlockSmallFlowerImpl.class)
                .identifier("aether:purple_flower")
                .setBaseComponentSupplier(BlockSmallFlowerBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(flowerData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .geometry(crossGeometry)
                                .materials(Materials.builder().any(buildFlowerMI("purple_flower")))
                                .build()
                ))
                .setBlockTags(Set.of(BlockTags.PLANT))
                .build();
    }

    private static MaterialInstance buildFlowerMI(String texture) {
        return MaterialInstance.builder()
                .texture(texture)
                .renderMethod(BlockStateDefinition.RenderMethod.ALPHA_TEST_SINGLE_SIDED)
                .ambientOcclusion(false)
                .faceDimming(false)
                .build();
    }

    private static void initStairs() {
        buildStairs("aether:skyroot_stairs", "skyroot_planks", 2.0f, false, s -> SKYROOT_STAIRS = s);
        buildStairs("aether:holystone_stairs", "holystone", 1.5f, true, s -> HOLYSTONE_STAIRS = s);
        buildStairs("aether:mossy_holystone_stairs", "mossy_holystone", 1.5f, true, s -> MOSSY_HOLYSTONE_STAIRS = s);
        buildStairs("aether:holystone_brick_stairs", "holystone_bricks", 1.5f, true, s -> HOLYSTONE_BRICK_STAIRS = s);
        buildStairs("aether:icestone_stairs", "icestone", 3.0f, true, s -> ICESTONE_STAIRS = s);
    }

    private static void buildStairs(String id, String texture, float hardness, boolean isStone, Consumer<BlockType<?>> setter) {
        var definitionGenerator = CustomBlockDefinitionGenerator.of(state -> {
            var direction = state.getPropertyValue(BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION);
            var half = state.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF);
            return BlockStateDefinition.builder()
                    .geometry(BlockStateDefinition.Geometry.builder()
                            .identifier(AetherStairsHelper.geometryIdentifier(direction, half))
                            .boneVisibility("single", AetherBlockPropertyTypes.STAIRS_SHAPE, AetherStairShape.SINGLE)
                            .boneVisibility("corner", AetherBlockPropertyTypes.STAIRS_SHAPE, AetherStairShape.CORNER)
                            .boneVisibility("turn", AetherBlockPropertyTypes.STAIRS_SHAPE, AetherStairShape.TURN)
                            .build())
                    .materials(Materials.builder().any(texture))
                    .build();
        });
        definitionGenerator.setRotationOffset(180.0f);
        setter.accept(AllayBlockType
                .builder(BlockStairsBehaviorImpl.class)
                .identifier(id)
                .setProperties(
                        BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION,
                        BlockPropertyTypes.MINECRAFT_VERTICAL_HALF,
                        AetherBlockPropertyTypes.STAIRS_SHAPE
                )
                .setBaseComponentSupplier(AetherStairsBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofCachedDynamic(state -> {
                    var collisionShape = AetherStairsHelper.createCollisionShape(state);
                    return BlockStateData.builder()
                            .hardness(hardness)
                            .collisionShape(collisionShape)
                            .shape(collisionShape)
                            .lightDampening(0)
                            .build();
                }))
                .blockDefinitionGenerator(definitionGenerator)
                .setBlockTags(isStone ? Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE) : Set.of(BlockTags.WOOD, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE))
                .build());
    }

    private static void initSlabs() {
        var slabGeometry = BlockStateDefinition.Geometry.builder()
                .identifier("geometry.aether.slab")
                .boneVisibility("bottom", BlockPropertyTypes.MINECRAFT_VERTICAL_HALF, MinecraftVerticalHalf.BOTTOM)
                .boneVisibility("top", BlockPropertyTypes.MINECRAFT_VERTICAL_HALF, MinecraftVerticalHalf.TOP)
                .build();

        buildSlabPair("aether:skyroot_slab", "aether:skyroot_double_slab", "skyroot_planks", 2.0f, false, slabGeometry);
        buildSlabPair("aether:holystone_slab", "aether:holystone_double_slab", "holystone", 1.5f, true, slabGeometry);
        buildSlabPair("aether:mossy_holystone_slab", "aether:mossy_holystone_double_slab", "mossy_holystone", 1.5f, true, slabGeometry);
        buildSlabPair("aether:holystone_brick_slab", "aether:holystone_brick_double_slab", "holystone_bricks", 1.5f, true, slabGeometry);
        buildSlabPair("aether:icestone_slab", "aether:icestone_double_slab", "icestone", 3.0f, true, slabGeometry);
    }

    private static void buildSlabPair(String slabId, String doubleSlabId, String texture, float hardness, boolean isStone,
                                      BlockStateDefinition.Geometry slabGeometry) {
        // We need holders for the circular reference between slab and double slab
        final BlockType<?>[] slabHolder = new BlockType<?>[1];
        final BlockType<?>[] doubleSlabHolder = new BlockType<?>[1];

        var slabTags = isStone ? Set.of(BlockTags.STONE, BlockTags.IS_PICKAXE_ITEM_DESTRUCTIBLE) : Set.of(BlockTags.WOOD, BlockTags.IS_AXE_ITEM_DESTRUCTIBLE);

        // Build single slab
        var slab = AllayBlockType
                .builder(BlockSlabBehaviorImpl.class)
                .identifier(slabId)
                .setProperties(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF)
                .setBaseComponentSupplier(blockType -> new AetherSlabBaseComponentImpl(blockType, () -> doubleSlabHolder[0]))
                .addComponent(BlockStateDataComponentImpl.ofCachedDynamic(state -> {
                    var half = state.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF);
                    boolean isTop = half == MinecraftVerticalHalf.TOP;
                    var shape = isTop
                            ? VoxelShape.builder().solid(0, 0.5, 0, 1, 1, 1).build()
                            : VoxelShape.builder().solid(0, 0, 0, 1, 0.5, 1).build();
                    return BlockStateData.builder()
                            .hardness(hardness)
                            .collisionShape(shape)
                            .shape(shape)
                            .lightDampening(0)
                            .build();
                }))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.of(state -> {
                    return BlockStateDefinition.builder()
                            .geometry(slabGeometry)
                            .materials(Materials.builder().any(texture))
                            .build();
                }))
                .setBlockTags(slabTags)
                .customizeItemType(builder -> builder.setItemTags(isStone ? Set.of() : Set.of(ItemTags.WOODEN_SLABS)))
                .build();

        // Build double slab (full block)
        var doubleSlab = AllayBlockType
                .builder(BlockDoubleSlabBehaviorImpl.class)
                .identifier(doubleSlabId)
                .setBaseComponentSupplier(blockType -> new AetherDoubleSlabBaseComponentImpl(blockType, () -> slabHolder[0]))
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(hardness)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture(texture))
                .setBlockTags(slabTags)
                .build();

        slabHolder[0] = slab;
        doubleSlabHolder[0] = doubleSlab;

        // Assign to the correct static fields
        switch (slabId) {
            case "aether:skyroot_slab" -> {
                SKYROOT_SLAB = slab;
                SKYROOT_DOUBLE_SLAB = doubleSlab;
            }
            case "aether:holystone_slab" -> {
                HOLYSTONE_SLAB = slab;
                HOLYSTONE_DOUBLE_SLAB = doubleSlab;
            }
            case "aether:mossy_holystone_slab" -> {
                MOSSY_HOLYSTONE_SLAB = slab;
                MOSSY_HOLYSTONE_DOUBLE_SLAB = doubleSlab;
            }
            case "aether:holystone_brick_slab" -> {
                HOLYSTONE_BRICK_SLAB = slab;
                HOLYSTONE_BRICK_DOUBLE_SLAB = doubleSlab;
            }
            case "aether:icestone_slab" -> {
                ICESTONE_SLAB = slab;
                ICESTONE_DOUBLE_SLAB = doubleSlab;
            }
        }
    }
}
