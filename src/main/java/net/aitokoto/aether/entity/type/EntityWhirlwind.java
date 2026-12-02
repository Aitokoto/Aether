package net.aitokoto.aether.entity.type;

import lombok.experimental.Delegate;
import org.allaymc.api.component.Component;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.component.EntityAgeComponent;
import org.allaymc.server.component.ComponentProvider;
import org.allaymc.server.entity.impl.EntityImpl;

import java.util.List;

/**
 * @author daoge_cmd
 */
public class EntityWhirlwind extends EntityImpl implements EntityAgeComponent {

    @Delegate
    private EntityAgeComponent ageComponent;

    protected EntityWhirlwind() {
        super();
    }

    public EntityWhirlwind(EntityInitInfo initInfo, List<ComponentProvider<? extends Component>> componentProviders) {
        super(initInfo, componentProviders);
    }
}
