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

        PASSIVE_WHIRLWIND = registerWhirlwind("passive_whirlwind", false);
        EVIL_WHIRLWIND = registerWhirlwind("evil_whirlwind", true);

        initialized = true;
    }

    private static EntityType<EntityWhirlwind> registerWhirlwind(String path, boolean evil) {
        return AllayEntityType.builder(EntityWhirlwind.class)
                .identifier(new Identifier("aether", path))
                .addComponent(info -> new EntityWhirlwindBaseComponentImpl(info, evil), EntityWhirlwindBaseComponentImpl.class)
                .addComponent(() -> new EntityAgeComponentImpl(evil ? 512 : 1024), EntityAgeComponentImpl.class)
                .build(Aether.class.getClassLoader());
    }
}
