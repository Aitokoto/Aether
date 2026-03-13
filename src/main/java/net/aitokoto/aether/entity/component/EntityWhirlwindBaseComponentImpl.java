package net.aitokoto.aether.entity.component;

import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class EntityWhirlwindBaseComponentImpl extends EntityBaseComponentImpl {

    public EntityWhirlwindBaseComponentImpl(EntityInitInfo info) {
        super(info);
        this.persistent = false;
    }

    @Override
    public void onCollideWithEntity(Entity other) {
        if (other instanceof EntityPhysicsComponent physicsComponent) {
            physicsComponent.addMotion(0, 2, 0);
        }
    }

    @Override
    public AABBdc getBaseAABB() {
        return new AABBd(-0.001, 0.0, -0.001, 0.001, 1, 0.001);
    }
}
