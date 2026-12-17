
package cookie.mekanism_ie.common;

import com.mojang.logging.LogUtils;
import cookie.mekanism_ie.common.registry.*;

import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.item.ItemSlotsBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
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
        IERecipeTypes.RECIPE_TYPES.register(modEventBus);
        IERecipeTypes.RECIPE_SERIALIZERS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Mekanism: Industrial Expansion initialized successfully.");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> ContainerType.ITEM.addDefaultCreators(
                null,
                IEMachines.ORE_DOUBLING_MACHINE.asItem(),
                () -> ItemSlotsBuilder.builder()
                        .addInput(1)
                        .addOutput(4)
                        .addEnergy()
                        .addBasic(7)
                        .build()
        ));
    }
}
