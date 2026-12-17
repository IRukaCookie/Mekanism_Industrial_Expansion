package cookie.mekanism_ie.common.inventory.container;

import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import net.minecraft.world.entity.player.Inventory;

public class ContainerOreDoublingMachine
        extends MekanismTileContainer<TileEntityOreDoublingMachine> {

    public ContainerOreDoublingMachine(
            ContainerTypeRegistryObject<?> type,
            int id,
            Inventory inventory,
            TileEntityOreDoublingMachine tile
    ) {
        super(type, id, inventory, tile);
    }

    @Override
    protected int getInventoryXOffset() {
        return 58;
    }
}