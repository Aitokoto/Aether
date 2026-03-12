package net.aitokoto.aether.block.component.aercloud;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.item.ItemStack;
import org.allaymc.server.block.component.BlockBaseComponentImpl;

import java.util.Set;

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

    @Override
    public Set<ItemStack> getDrops(Block block, ItemStack usedItem, Entity entity) {
        return Set.of();
    }
}
