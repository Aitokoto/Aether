package net.aitokoto.aether.entity;

import net.aitokoto.aether.Aether;
import net.aitokoto.aether.entity.component.EntityWhirlwindBaseComponentImpl;
import net.aitokoto.aether.entity.type.EntityWhirlwind;
import org.allaymc.api.entity.type.EntityType;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.server.entity.component.EntityAgeComponentImpl;
import org.allaymc.server.entity.type.AllayEntityType;

public final class AetherEntityTypes {

    public static EntityType<EntityWhirlwind> PASSIVE_WHIRLWIND;
    public static EntityType<EntityWhirlwind> EVIL_WHIRLWIND;

    private static boolean initialized;

    private AetherEntityTypes() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        PASSIVE_WHIRLWIND = registerWhirlwind("passive_whirlwind", 1024);
        EVIL_WHIRLWIND = registerWhirlwind("evil_whirlwind", 512);

        initialized = true;
    }

    private static EntityType<EntityWhirlwind> registerWhirlwind(String path, int maxAge) {
        return AllayEntityType.builder(EntityWhirlwind.class)
                .identifier(new Identifier("aether", path))
                .addComponent(EntityWhirlwindBaseComponentImpl::new, EntityWhirlwindBaseComponentImpl.class)
                .addComponent(() -> new EntityAgeComponentImpl(maxAge), EntityAgeComponentImpl.class)
                .build(Aether.class.getClassLoader());
    }
}
