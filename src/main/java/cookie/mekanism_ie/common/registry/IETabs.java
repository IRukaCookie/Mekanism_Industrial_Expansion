package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.MekanismIE;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IETabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(
                    Registries.CREATIVE_MODE_TAB,
                    MekanismIE.MODID
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> IE_TAB =
            TABS.register("ie_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("mekanism_industrial_expansion"))
                    .icon(() -> new ItemStack(IEMachines.ORE_DOUBLING_MACHINE.asItem()))
                    .displayItems((parameters, output) -> {
                        output.accept(IEMachines.ORE_DOUBLING_MACHINE.asItem());
                    })
                    .build()
            );


    private IETabs() {
    }
}
