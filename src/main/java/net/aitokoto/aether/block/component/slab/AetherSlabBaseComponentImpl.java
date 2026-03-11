package net.aitokoto.aether.block.component.slab;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.component.BlockSlabBaseComponent;
import org.allaymc.api.block.data.BlockFace;
import org.allaymc.api.block.dto.PlayerInteractInfo;
import org.allaymc.api.block.property.enums.MinecraftVerticalHalf;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.block.component.BlockBaseComponentImpl;
import org.joml.Vector3ic;

import java.util.function.Supplier;

public class AetherSlabBaseComponentImpl extends BlockBaseComponentImpl implements BlockSlabBaseComponent {
    private final Supplier<BlockType<?>> doubleSlabTypeSupplier;

    public AetherSlabBaseComponentImpl(BlockType<? extends BlockBehavior> blockType, Supplier<BlockType<?>> doubleSlabTypeSupplier) {
        super(blockType);
        this.doubleSlabTypeSupplier = doubleSlabTypeSupplier;
    }

    @Override
    public boolean place(Dimension dimension, BlockState blockState, Vector3ic placeBlockPos, PlayerInteractInfo placementInfo) {
        if (placementInfo == null) {
            return dimension.setBlockState(placeBlockPos.x(), placeBlockPos.y(), placeBlockPos.z(), blockState);
        }

        var face = placementInfo.blockFace();
        var clickedPos = placementInfo.clickedPos();
        var clickedBlockPos = placementInfo.clickedBlockPos();
        var clickedBlock = placementInfo.getClickedBlock();
        switch (face) {
            case UP -> {
                if (clickedBlock.getBlockType() == this.blockType &&
                    clickedBlock.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF) == MinecraftVerticalHalf.BOTTOM &&
                    dimension.setBlockState(clickedBlockPos, getDoubleSlabBlockType().getDefaultState())) {
                    // NOTICE: this is a workaround to remove the fake block client-side
                    replaceClientSideFakeBlock(placementInfo, clickedBlockPos);
                    return true;
                } else {
                    return dimension.setBlockState(placeBlockPos, blockState.setPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF, MinecraftVerticalHalf.BOTTOM));
                }
            }
            case DOWN -> {
                if (clickedBlock.getBlockType() == this.blockType &&
                    clickedBlock.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF) == MinecraftVerticalHalf.TOP &&
                    dimension.setBlockState(clickedBlockPos, getDoubleSlabBlockType().getDefaultState())) {
                    replaceClientSideFakeBlock(placementInfo, clickedBlockPos);
                    return true;
                } else {
                    return dimension.setBlockState(placeBlockPos, blockState.setPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF, MinecraftVerticalHalf.TOP));
                }
            }
            default -> {
                return dimension.setBlockState(placeBlockPos, blockState.setPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF, clickedPos.y() > 0.5f ? MinecraftVerticalHalf.TOP : MinecraftVerticalHalf.BOTTOM));
            }
        }
    }

    @Override
    public boolean combine(Dimension dimension, BlockState blockState, Vector3ic combineBlockPos, PlayerInteractInfo placementInfo) {
        var existingBlock = dimension.getBlockState(combineBlockPos);
        if (existingBlock.getBlockType() != this.blockType) {
            return false;
        }

        var existingHalf = existingBlock.getPropertyValue(BlockPropertyTypes.MINECRAFT_VERTICAL_HALF);
        var clickedHalf = placementInfo != null && placementInfo.clickedPos().y() > 0.5f ? MinecraftVerticalHalf.TOP : MinecraftVerticalHalf.BOTTOM;
        if (existingHalf != clickedHalf) {
            dimension.setBlockState(combineBlockPos, getDoubleSlabBlockType().getDefaultState());

            // NOTICE: this is a workaround to remove the fake block client-side
            if (placementInfo != null) {
                replaceClientSideFakeBlock(placementInfo, combineBlockPos);
            }

            return true;
        }

        return false;
    }

    // NOTICE: this is a workaround to remove the fake block client-side
    private static void replaceClientSideFakeBlock(PlayerInteractInfo placementInfo, Vector3ic clickedBlockPos) {
        var player = placementInfo.player().getController();
        if (player != null) {
            player.viewBlockUpdate(placementInfo.blockFace().offsetPos(clickedBlockPos), 0, BlockTypes.AIR.getDefaultState());
        }
    }

    @Override
    public boolean canLiquidFlowIntoSide(BlockState blockState, BlockFace blockFace) {
        return !blockState.getBlockStateData().collisionShape().isFull(blockFace);
    }

    @Override
    public BlockType<?> getDoubleSlabBlockType() {
        return doubleSlabTypeSupplier.get();
    }
}
