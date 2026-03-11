package net.aitokoto.aether.block.component.stairs;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.data.BlockFace;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.dto.PlayerInteractInfo;
import org.allaymc.api.block.property.enums.MinecraftVerticalHalf;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.block.component.BlockBaseComponentImpl;
import org.joml.Vector3ic;

public class AetherStairsBaseComponentImpl extends BlockBaseComponentImpl {
    public AetherStairsBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType);
    }

    @Override
    public boolean place(Dimension dimension, BlockState blockState, Vector3ic placeBlockPos, PlayerInteractInfo placementInfo) {
        if (placementInfo == null) {
            dimension.setBlockState(placeBlockPos.x(), placeBlockPos.y(), placeBlockPos.z(), blockState);
            return true;
        }

        blockState = blockState
                .setPropertyValue(
                        BlockPropertyTypes.MINECRAFT_CARDINAL_DIRECTION,
                        placementInfo.player().getHorizontalFace().opposite().toMinecraftCardinalDirection()
                )
                .setPropertyValue(
                        BlockPropertyTypes.MINECRAFT_VERTICAL_HALF,
                        isTopHalf(placementInfo) ? MinecraftVerticalHalf.TOP : MinecraftVerticalHalf.BOTTOM
                );
        return dimension.setBlockState(placeBlockPos.x(), placeBlockPos.y(), placeBlockPos.z(), blockState, placementInfo);
    }

    @Override
    public void afterPlaced(Block oldBlock, BlockState newBlockState, PlayerInteractInfo placementInfo) {
        super.afterPlaced(oldBlock, newBlockState, placementInfo);

        var placedBlock = new Block(oldBlock.getDimension(), oldBlock.getPosition());
        refreshStair(placedBlock);
        refreshHorizontalNeighbors(placedBlock);
    }

    @Override
    public void afterReplaced(Block oldBlock, BlockState newBlockState, PlayerInteractInfo placementInfo) {
        super.afterReplaced(oldBlock, newBlockState, placementInfo);
        refreshHorizontalNeighbors(oldBlock);
    }

    @Override
    public void onNeighborUpdate(Block block, Block neighbor, BlockFace face, BlockState oldNeighborState) {
        super.onNeighborUpdate(block, neighbor, face, oldNeighborState);
        switch (face) {
            case NORTH, SOUTH, EAST, WEST -> refreshStair(block);
            default -> {
            }
        }
    }

    private static boolean isTopHalf(PlayerInteractInfo placementInfo) {
        var blockFace = placementInfo.blockFace();
        return (placementInfo.clickedPos().y() > 0.5f && blockFace != BlockFace.UP) || blockFace == BlockFace.DOWN;
    }

    @Override
    public boolean canLiquidFlowIntoSide(BlockState blockState, BlockFace blockFace) {
        return !blockState.getBlockStateData().collisionShape().isFull(blockFace);
    }

    private static void refreshHorizontalNeighbors(Block block) {
        for (var face : BlockFace.getHorizontalBlockFaces()) {
            refreshStair(block.offsetPos(face));
        }
    }

    private static void refreshStair(Block block) {
        var currentState = block.getBlockState();
        if (!AetherStairsHelper.isAetherStair(currentState)) {
            return;
        }

        var resolvedState = AetherStairsHelper.resolveStairState(block);
        if (resolvedState.blockStateHash() == currentState.blockStateHash()) {
            return;
        }

        block.getDimension().setBlockState(
                block.getPosition(),
                resolvedState,
                block.getLayer(),
                true,
                true,
                false,
                null
        );
    }
}
