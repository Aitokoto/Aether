package net.aitokoto.aether.block;

import net.aitokoto.aether.block.component.aercloud.BlockAercloudBaseComponentImpl;
import org.allaymc.api.block.data.BlockFace;
import org.allaymc.api.block.data.BlockStateData;
import org.allaymc.api.block.property.enums.PillarAxis;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.server.block.component.BlockStateDataComponentImpl;
import org.allaymc.server.block.impl.BlockBehaviorImpl;
import org.allaymc.server.block.type.AllayBlockType;
import org.allaymc.server.block.type.BlockStateDefinition;
import org.allaymc.server.block.type.BlockStateDefinition.MaterialInstance;
import org.allaymc.server.block.type.BlockStateDefinition.Materials;
import org.allaymc.server.block.type.BlockStateDefinition.Transformation;
import org.allaymc.server.block.type.CustomBlockDefinitionGenerator;
import net.aitokoto.aether.block.component.aercloud.BlockBlueAercloudBaseComponentImpl;

public final class AetherBlockTypes {

    // Terrain
    public static BlockType<?> AETHER_GRASS_BLOCK;
    public static BlockType<?> AETHER_DIRT;
    public static BlockType<?> HOLYSTONE;
    public static BlockType<?> ICESTONE;
    public static BlockType<?> QUICKSOIL;

    // Aerclouds
    public static BlockType<?> COLD_AERCLOUD;
    public static BlockType<?> BLUE_AERCLOUD;
    public static BlockType<?> GOLDEN_AERCLOUD;

    // Logs
    public static BlockType<?> SKYROOT_LOG;
    public static BlockType<?> GOLDEN_OAK_LOG;

    // Leaves
    public static BlockType<?> SKYROOT_LEAVES;
    public static BlockType<?> GOLDEN_OAK_LEAVES;
    public static BlockType<?> CRYSTAL_LEAVES;
    public static BlockType<?> CRYSTAL_FRUIT_LEAVES;

    // Plants
    public static BlockType<?> BERRY_BUSH;

    private AetherBlockTypes() {}

    public static void init() {
        initTerrain();
        initAerclouds();
        initLogs();
        initLeaves();
        initPlants();
    }

    private static void initTerrain() {
        AETHER_GRASS_BLOCK = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:aether_grass_block")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.6f)
                                .friction(0.6f)
                                .isSolid(true)
                                .lightDampening(15)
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
                .build();

        AETHER_DIRT = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:aether_dirt")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.5f)
                                .friction(0.6f)
                                .isSolid(true)
                                .lightDampening(15)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("aether_dirt"))
                .build();

        HOLYSTONE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:holystone")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(1.5f)
                                .friction(0.6f)
                                .isSolid(true)
                                .lightDampening(15)
                                .requiresCorrectToolForDrops(true)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("holystone"))
                .build();

        ICESTONE = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:icestone")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(3.0f)
                                .friction(0.6f)
                                .isSolid(true)
                                .lightDampening(15)
                                .requiresCorrectToolForDrops(true)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("icestone"))
                .build();

        QUICKSOIL = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:quicksoil")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.5f)
                                .friction(1.1f)
                                .isSolid(true)
                                .lightDampening(15)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofTexture("quicksoil"))
                .build();
    }

    private static void initAerclouds() {
        var aercloudData = BlockStateData.builder()
                .hardness(0.3f)
                .friction(0.6f)
                .isSolid(false)
                .lightDampening(3)
                .build();

        COLD_AERCLOUD = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:cold_aercloud")
                .setBaseComponentSupplier(BlockAercloudBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(aercloudData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.blend("cold_aercloud")))
                                .build()
                ))
                .build();

        BLUE_AERCLOUD = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:blue_aercloud")
                .setBaseComponentSupplier(BlockBlueAercloudBaseComponentImpl::new)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(aercloudData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.blend("blue_aercloud")))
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
                                .materials(Materials.builder().any(MaterialInstance.blend("golden_aercloud")))
                                .build()
                ))
                .build();
    }

    private static void initLogs() {
        var logData = BlockStateData.builder()
                .hardness(2.0f)
                .friction(0.6f)
                .isSolid(true)
                .lightDampening(15)
                .build();

        SKYROOT_LOG = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:skyroot_log")
                .setProperties(BlockPropertyTypes.PILLAR_AXIS)
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(logData))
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
                .friction(0.6f)
                .isSolid(true)
                .lightDampening(1)
                .build();

        SKYROOT_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:skyroot_leaves")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.alphaTest("skyroot_leaves")))
                                .build()
                ))
                .build();

        GOLDEN_OAK_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:golden_oak_leaves")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.alphaTest("golden_oak_leaves")))
                                .build()
                ))
                .build();

        CRYSTAL_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:crystal_leaves")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.alphaTest("crystal_leaves")))
                                .build()
                ))
                .build();

        CRYSTAL_FRUIT_LEAVES = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:crystal_fruit_leaves")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(leavesData))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.alphaTest("crystal_fruit_leaves")))
                                .build()
                ))
                .build();
    }

    private static void initPlants() {
        BERRY_BUSH = AllayBlockType
                .builder(BlockBehaviorImpl.class)
                .identifier("aether:berry_bush")
                .addComponent(BlockStateDataComponentImpl.ofGlobalStatic(
                        BlockStateData.builder()
                                .hardness(0.2f)
                                .friction(0.6f)
                                .isSolid(false)
                                .lightDampening(0)
                                .build()
                ))
                .blockDefinitionGenerator(CustomBlockDefinitionGenerator.ofConstant(
                        BlockStateDefinition.builder()
                                .materials(Materials.builder().any(MaterialInstance.alphaTest("berry_bush")))
                                .build()
                ))
                .build();
    }
}
