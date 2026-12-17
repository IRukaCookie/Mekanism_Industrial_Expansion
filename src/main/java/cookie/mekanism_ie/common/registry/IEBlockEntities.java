package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;

public final class IEBlockEntities {

    public static final TileEntityTypeDeferredRegister BLOCK_ENTITIES =
            new TileEntityTypeDeferredRegister(MekanismIE.MODID);

    public static final TileEntityTypeRegistryObject<TileEntityOreDoublingMachine>
            ORE_DOUBLING_MACHINE = BLOCK_ENTITIES.mekBuilder(
            IEMachines.ORE_DOUBLING_MACHINE,
            TileEntityOreDoublingMachine::new
    ).build();

    private IEBlockEntities() {
    }
}
