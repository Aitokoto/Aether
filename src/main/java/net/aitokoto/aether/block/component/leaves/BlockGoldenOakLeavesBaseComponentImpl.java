package net.aitokoto.aether.block.component.leaves;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.math.MathUtils;
import org.allaymc.api.world.particle.CustomParticle;
import org.allaymc.server.block.component.plant.BlockLeavesBaseComponentImpl;

/**
 * Emits golden ambience particles from golden oak leaves.
 */
public class BlockGoldenOakLeavesBaseComponentImpl extends BlockLeavesBaseComponentImpl {
    private static final CustomParticle GOLDEN_AMBER_PARTICLE = new CustomParticle("aether:golden_oak_leaves");

    public BlockGoldenOakLeavesBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType, () -> null, false, false);
    }

    @Override
    public void onRandomUpdate(Block block) {
        super.onRandomUpdate(block);
        block.getDimension().addParticle(MathUtils.center(block.getPosition()), GOLDEN_AMBER_PARTICLE);
    }
}
