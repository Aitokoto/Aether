package net.aitokoto.aether.block.component.aercloud;

import org.allaymc.api.block.BlockBehavior;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.world.sound.CustomSound;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Bounce behavior for Blue Aercloud blocks.
 */
public class BlockBlueAercloudBaseComponentImpl extends BlockAercloudBaseComponentImpl {
    private static final String BOUNCE_SOUND = "block.aercloud.blue_aercloud_bounce";

    public BlockBlueAercloudBaseComponentImpl(BlockType<? extends BlockBehavior> blockType) {
        super(blockType);
    }

    @Override
    public void onEntityFallOn(Entity entity, Block block) {
        if (entity instanceof EntityPhysicsComponent physics) {
            if (entity instanceof EntityPlayer player && player.isSneaking()) {
                return;
            }

            physics.addMotion(0, 1.5, 0);
            float pitch = 0.5f + ThreadLocalRandom.current().nextFloat() * 0.5f;
            block.addSound(new CustomSound(BOUNCE_SOUND, 0.8f, pitch));
        }
    }
}
