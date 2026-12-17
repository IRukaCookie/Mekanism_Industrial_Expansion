package cookie.mekanism_ie.client.gui;

import cookie.mekanism_ie.common.inventory.slot.ModuleInventorySlot;
import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class GuiModuleWindow extends GuiWindow {

    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 50;

    private final TileEntityOreDoublingMachine tile;

    private static final List<ItemStack> GHOST_ITEMS = List.of(
            new ItemStack(MekanismBlocks.CHEMICAL_DISSOLUTION_CHAMBER),
            new ItemStack(MekanismBlocks.CHEMICAL_WASHER),
            new ItemStack(MekanismBlocks.CHEMICAL_CRYSTALLIZER),
            new ItemStack(MekanismBlocks.CHEMICAL_INJECTION_CHAMBER),
            new ItemStack(MekanismBlocks.PURIFICATION_CHAMBER),
            new ItemStack(MekanismBlocks.CRUSHER),
            new ItemStack(MekanismBlocks.ENRICHMENT_CHAMBER)
    );

    public GuiModuleWindow(
            IGuiWrapper gui,
            int x,
            int y,
            TileEntityOreDoublingMachine tile,
            SelectedWindowData windowData
    ) {
        super(gui, x, y, WINDOW_WIDTH, WINDOW_HEIGHT, windowData);

        this.interactionStrategy = InteractionStrategy.ALL;
        this.tile = tile;

        addModuleSlots();
    }

    private void addModuleSlots() {
        MekanismTileContainer<?> container =
                (MekanismTileContainer<?>) ((GuiMekanism<?>) gui()).getMenu();

        List<ModuleInventorySlot> moduleSlots = tile.getModuleSlots();

        for (int index = 0; index < moduleSlots.size(); index++) {
            ModuleInventorySlot moduleSlot = moduleSlots.get(index);

            VirtualInventoryContainerSlot virtualSlot =
                    findVirtualSlot(container, moduleSlot);

            if (virtualSlot == null) {
                continue;
            }

            addChild(new GuiModuleSlot(
                    this,
                    gui(),
                    relativeX + 25 + index * 18,
                    relativeY + 25,
                    virtualSlot,
                    moduleSlot,
                    GHOST_ITEMS.get(index)
            ));
        }
    }

    private VirtualInventoryContainerSlot findVirtualSlot(
            MekanismTileContainer<?> container,
            ModuleInventorySlot moduleSlot
    ) {
        for (Slot slot : container.slots) {
            if (slot instanceof VirtualInventoryContainerSlot virtualSlot
                    && virtualSlot.getInventorySlot() == moduleSlot) {
                return virtualSlot;
            }
        }

        return null;
    }

    @Override
    public void renderForeground(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY
    ) {
        super.renderForeground(guiGraphics, mouseX, mouseY);
        drawTitleText(guiGraphics, Component.literal("Modules"), 5);
    }

    public TileEntityOreDoublingMachine getTile() {
        return tile;
    }
}