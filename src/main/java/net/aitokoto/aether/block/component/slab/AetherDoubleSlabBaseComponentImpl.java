package net.aitokoto.aether.block.component.slab;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.component.BlockDoubleSlabBaseComponent;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.item.ItemStack;
import org.allaymc.server.block.component.BlockBaseComponentImpl;

import java.util.Set;
import java.util.function.Supplier;

public class AetherDoubleSlabBaseComponentImpl extends BlockBaseComponentImpl implements BlockDoubleSlabBaseComponent {
    private final Supplier<BlockType<?>> singleSlabTypeSupplier;

    public AetherDoubleSlabBaseComponentImpl(BlockType<? extends BlockBehavior> blockType, Supplier<BlockType<?>> singleSlabTypeSupplier) {
        super(blockType);
        this.singleSlabTypeSupplier = singleSlabTypeSupplier;
    }

    @Override
    public BlockType<?> getSingleSlabBlockType() {
        return singleSlabTypeSupplier.get();
    }

    @Override
    public Set<ItemStack> getDrops(Block block, ItemStack usedItem, Entity entity) {
        return Set.of(getSingleSlabBlockType().getItemType().createItemStack(2));
    }
}
