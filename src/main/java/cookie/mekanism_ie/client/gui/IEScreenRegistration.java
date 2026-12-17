package cookie.mekanism_ie.client.gui;

import cookie.mekanism_ie.client.gui.machine.GuiOreDoublingMachine;
import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.registry.IEMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(
        modid = MekanismIE.MODID,
        value = Dist.CLIENT
)

public class IEScreenRegistration {

    private IEScreenRegistration() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(
                IEMenus.ORE_DOUBLING_MACHINE.get(),
                GuiOreDoublingMachine::new
        );
    }
}
