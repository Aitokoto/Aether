package net.aitokoto.aether.block.component.leaves;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.PlayerInteractInfo;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.block.component.plant.BlockLeavesBaseComponentImpl;
import org.joml.Vector3ic;

/**
 * @author daoge_cmd
 */
public class BlockBerryBushBaseComponentImpl extends BlockLeavesBaseComponentImpl {
    public BlockBerryBushBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType, () -> null, false, false);
    }

    @Override
    public boolean place(Dimension dimension, BlockState blockState, Vector3ic placeBlockPos, PlayerInteractInfo placementInfo) {
        return dimension.setBlockState(
                placeBlockPos.x(), placeBlockPos.y(), placeBlockPos.z(),
                blockState.setPropertyValue(BlockPropertyTypes.PERSISTENT_BIT, true), placementInfo
        );
    }
}
