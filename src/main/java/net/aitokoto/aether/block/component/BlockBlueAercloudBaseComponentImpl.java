package net.aitokoto.aether.block.component;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.server.block.component.BlockBaseComponentImpl;

/**
 * Bounce behavior for Blue Aercloud blocks.
 */
public class BlockBlueAercloudBaseComponentImpl extends BlockBaseComponentImpl {
    public BlockBlueAercloudBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType);
    }

    @Override
    public void onEntityFallOn(Entity entity, Block block) {
        if (!(entity instanceof EntityPhysicsComponent physicsComponent)) {
            return;
        }

        if (!physicsComponent.computeMovementServerSide()) {
            return;
        }

        var lastMotion = physicsComponent.getLastMotion();
        physicsComponent.setMotion(lastMotion.x(), -lastMotion.y(), lastMotion.z());
    }

    @Override
    public float getFallDamageReductionFactor() {
        return 1f;
    }
}
