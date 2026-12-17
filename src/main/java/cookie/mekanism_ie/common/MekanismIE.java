
package cookie.mekanism_ie.common;

import com.mojang.logging.LogUtils;
import cookie.mekanism_ie.common.registry.*;

import mekanism.common.attachments.containers.ContainerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

import org.slf4j.Logger;

@Mod(MekanismIE.MODID)
public class MekanismIE {

    public static final String MODID = "mekanism_ie";

    public static final Logger LOGGER = LogUtils.getLogger();

    public MekanismIE(IEventBus modEventBus, ModContainer modContainer) {

        LOGGER.info("Initializing Mekanism: Industrial Expansion");

        IEMachines.BLOCKS.register(modEventBus);
        IEBlocks.BLOCKS.register(modEventBus);
        IEItems.ITEMS.register(modEventBus);
        IETabs.TABS.register(modEventBus);
        IEBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        IEMenus.MENUS.register(modEventBus);

        LOGGER.info("Mekanism: Industrial Expansion initialized successfully.");
    }
}
