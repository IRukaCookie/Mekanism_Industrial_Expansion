package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;

public final class IEMenus {

    public static final ContainerTypeDeferredRegister MENUS =
            new ContainerTypeDeferredRegister(MekanismIE.MODID);

    public static final ContainerTypeRegistryObject<
            MekanismTileContainer<TileEntityOreDoublingMachine>
            > ORE_DOUBLING_MACHINE = MENUS
            .custom("ore_doubling_machine", TileEntityOreDoublingMachine.class)
            .offset(50, 0)
            .build();

    private IEMenus() {
    }
}
