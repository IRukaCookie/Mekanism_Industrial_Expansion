package cookie.mekanism_ie.client.gui;

import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.tab.window.GuiWindowCreatorTab;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class GuiModuleWindowTab extends GuiWindowCreatorTab<TileEntityOreDoublingMachine, GuiModuleWindowTab> {

    private static final SelectedWindowData WINDOW_DATA = new SelectedWindowData(SelectedWindowData.WindowType.UNSPECIFIED);

    public GuiModuleWindowTab(IGuiWrapper gui, TileEntityOreDoublingMachine tile, Supplier<GuiModuleWindowTab> elementSupplier) {
        super(
                MekanismUtils.getResource(MekanismUtils.ResourceType.GUI, "upgrade.png"),
                gui,
                tile,
                gui.getXSize(),
                70,
                26,
                18,
                false,
                elementSupplier
        );

        setTooltip(Tooltip.create(
                Component.translatable("gui.mekanism_ie.module")
        ));
    }

    @Override
    protected void colorTab(GuiGraphics guiGraphics) {
        MekanismRenderer.color(guiGraphics, SpecialColors.TAB_UPGRADE);
    }

    @Override
    protected GuiWindow createWindow(SelectedWindowData windowData) {
        return new GuiModuleWindow(
                gui(),
                (getGuiWidth() - 198) / 2,
                15,
                dataSource,
                windowData
        );
    }

    @Override
    protected SelectedWindowData getNextWindowData() {
        return WINDOW_DATA;
    }
}