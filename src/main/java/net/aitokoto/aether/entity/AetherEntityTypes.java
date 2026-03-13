package net.aitokoto.aether.entity;

import net.aitokoto.aether.entity.component.EntityWhirlwindBaseComponentImpl;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.type.EntityType;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.server.entity.impl.EntityImpl;
import org.allaymc.server.entity.type.AllayEntityType;

public final class AetherEntityTypes {

    public static EntityType<Entity> PASSIVE_WHIRLWIND;
    public static EntityType<Entity> EVIL_WHIRLWIND;

    private static boolean initialized;

    private AetherEntityTypes() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        PASSIVE_WHIRLWIND = registerWhirlwind("passive_whirlwind");
        EVIL_WHIRLWIND = registerWhirlwind("evil_whirlwind");

        initialized = true;
    }

    private static EntityType<Entity> registerWhirlwind(String path) {
        return AllayEntityType.builder(EntityImpl.class)
                .identifier(new Identifier("aether", path))
                .addComponent(EntityWhirlwindBaseComponentImpl::new, EntityWhirlwindBaseComponentImpl.class)
                .build();
    }
}
