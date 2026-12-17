
package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.common.block.prefab.BlockTile.*;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.world.level.material.MapColor;

public final class IEMachines {

    private IEMachines() {
    }

    public static final BlockDeferredRegister BLOCKS = new BlockDeferredRegister(MekanismIE.MODID);

    public static final BlockRegistryObject<
            BlockTileModel<
                    TileEntityOreDoublingMachine,
                    Machine<TileEntityOreDoublingMachine>
                    >,
            ItemBlockTooltip<
                    BlockTileModel<
                            TileEntityOreDoublingMachine,
                            Machine<TileEntityOreDoublingMachine>
                            >
                    >
            > ORE_DOUBLING_MACHINE = BLOCKS.register(
            "ore_doubling_machine",
            () -> new BlockTileModel<>(
                    IEBlockTypes.ORE_DOUBLING_MACHINE,
                    properties -> properties
                            .mapColor(MapColor.METAL)
                            .strength(4.0F)
            ),
            (block, properties) -> new ItemBlockTooltip<>(block, false, properties)
    );
}
