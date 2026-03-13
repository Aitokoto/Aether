package net.aitokoto.aether.entity.component;

import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class EntityWhirlwindBaseComponentImpl extends EntityBaseComponentImpl {

    protected final boolean evil;

    public EntityWhirlwindBaseComponentImpl(EntityInitInfo info, boolean evil) {
        super(info);
        this.persistent = false;
        this.evil = evil;
    }

    @Override
    public void onCollideWithEntity(Entity other) {
        if (other instanceof EntityPhysicsComponent physicsComponent) {
            physicsComponent.addMotion(0, evil ? 3 : 2, 0);
        }
    }

    @Override
    public AABBdc getBaseAABB() {
        return new AABBd(-0.001, 0.0, -0.001, 0.001, 1, 0.001);
    }
}
