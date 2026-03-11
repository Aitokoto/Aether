package net.aitokoto.aether.block.property;

import net.aitokoto.aether.block.property.enums.AetherStairShape;
import org.allaymc.api.block.property.type.EnumPropertyType;

public interface AetherBlockPropertyTypes {
    EnumPropertyType<AetherStairShape> STAIRS_SHAPE =
            EnumPropertyType.of("aether:stairs_shape", AetherStairShape.class, AetherStairShape.SINGLE);
}
