package net.aitokoto.aether.block.component;

import org.allaymc.api.block.component.BlockStrippableComponent;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;

import java.util.function.Supplier;

public class AetherStrippableComponentImpl implements BlockStrippableComponent {

    private final Supplier<BlockType<?>> strippedTypeSupplier;

    public AetherStrippableComponentImpl(Supplier<BlockType<?>> strippedTypeSupplier) {
        this.strippedTypeSupplier = strippedTypeSupplier;
    }

    @Override
    public BlockState getStrippedBlockState(BlockState unstrippedBlockState) {
        return strippedTypeSupplier.get().copyPropertyValuesFrom(unstrippedBlockState);
    }

    @Override
    public boolean isStripped(BlockState blockState) {
        return blockState.getBlockType().equals(strippedTypeSupplier.get());
    }
}
