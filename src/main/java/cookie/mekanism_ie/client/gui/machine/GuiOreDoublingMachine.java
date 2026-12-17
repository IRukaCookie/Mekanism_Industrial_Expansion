package cookie.mekanism_ie.client.gui.machine;

import cookie.mekanism_ie.client.gui.GuiModuleWindowTab;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiOreDoublingMachine extends GuiConfigurableTile<TileEntityOreDoublingMachine, MekanismTileContainer<TileEntityOreDoublingMachine>> {

    private GuiModuleWindowTab moduleWindowTab;
    private GuiChemicalGauge oxygenGauge;
    private GuiChemicalGauge hydrogenChlorideGauge;
    private GuiChemicalGauge sulfuricAcidGauge;

    public GuiOreDoublingMachine(
            MekanismTileContainer<TileEntityOreDoublingMachine> container,
            Inventory inventory,
            Component title
    ) {
        super(container, inventory, title);

        imageWidth += 100;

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
                        214,
                        15
                )
        );

        oxygenGauge = addRenderableWidget(new GuiChemicalGauge(
                tile::getOxygenTank,
                tile::getChemicalTankList,
                GaugeType.SMALL,
                this,
                57,
                13
        ).setLabel(Component.translatable("chemical.mekanism.oxygen")));
        hydrogenChlorideGauge = addRenderableWidget(new GuiChemicalGauge(
                tile::getHydrogenChlorideTank,
                tile::getChemicalTankList,
                GaugeType.SMALL,
                this,
                75,
                13
        ).setLabel(Component.translatable("chemical.mekanism.hydrogen_chloride")));
        sulfuricAcidGauge = addRenderableWidget(new GuiChemicalGauge(
                tile::getSulfuricAcidTank,
                tile::getChemicalTankList,
                GaugeType.SMALL,
                this,
                93,
                13
        ).setLabel(Component.translatable("chemical.mekanism.sulfuric_acid")));

        addRenderableWidget(
                new GuiProgress(
                        tile::getActive,
                        ProgressType.LARGE_RIGHT,
                        this,
                        114,
                        39
                )
        );

        moduleWindowTab = new GuiModuleWindowTab(
                this,
                tile,
                () -> moduleWindowTab
        );

        addRenderableWidget(moduleWindowTab);
        updateChemicalGaugeVisibility();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateChemicalGaugeVisibility();
    }

    private void updateChemicalGaugeVisibility() {
        int multiplier = tile.getMultiplier();
        oxygenGauge.visible = multiplier >= 3;
        hydrogenChlorideGauge.visible = multiplier >= 4;
        sulfuricAcidGauge.visible = multiplier >= 5;
    }
}
