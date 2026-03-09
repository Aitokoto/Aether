package net.aitokoto.aether.block.component.aercloud;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.server.block.component.BlockBaseComponentImpl;

/**
 * Bounce behavior for Aercloud blocks.
 */
public class BlockAercloudBaseComponentImpl extends BlockBaseComponentImpl {
    public BlockAercloudBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType);
    }

    @Override
    public float getFallDamageReductionFactor() {
        return 1f;
    }
}
