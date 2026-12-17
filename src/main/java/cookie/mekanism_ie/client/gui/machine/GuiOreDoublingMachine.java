package cookie.mekanism_ie.client.gui.machine;

import cookie.mekanism_ie.client.gui.GuiModuleWindowTab;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiOreDoublingMachine extends GuiConfigurableTile<TileEntityOreDoublingMachine, MekanismTileContainer<TileEntityOreDoublingMachine>> {

    private GuiModuleWindowTab moduleWindowTab;

    public GuiOreDoublingMachine(
            MekanismTileContainer<TileEntityOreDoublingMachine> container,
            Inventory inventory,
            Component title
    ) {
        super(container, inventory, title);

        dynamicSlots = true;
        titleLabelY = 5;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();

        addRenderableWidget(
                new GuiVerticalPowerBar(
                        this,
                        tile.getEnergyContainer(),
                        164,
                        15
                )
        );

        addRenderableWidget(
                new GuiProgress(
                        tile::getActive,
                        ProgressType.LARGE_RIGHT,
                        this,
                        64,
                        39
                )
        );

        moduleWindowTab = new GuiModuleWindowTab(
                this,
                tile,
                () -> moduleWindowTab
        );

        addRenderableWidget(moduleWindowTab);
    }
}
