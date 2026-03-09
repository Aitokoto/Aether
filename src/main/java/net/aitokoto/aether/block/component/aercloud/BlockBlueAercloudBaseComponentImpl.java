package net.aitokoto.aether.block.component.aercloud;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.component.EntityPhysicsComponent;

/**
 * Bounce behavior for Blue Aercloud blocks.
 */
public class BlockBlueAercloudBaseComponentImpl extends BlockAercloudBaseComponentImpl {
    public BlockBlueAercloudBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType);
    }

    @Override
    public void onEntityFallOn(Entity entity, Block block) {
        if (entity instanceof EntityPhysicsComponent physics && physics.computeMovementServerSide()) {
            var lastMotion = physics.getLastMotion();
            physics.setMotion(lastMotion.x(), -lastMotion.y(), lastMotion.z());
        }
    }
}
