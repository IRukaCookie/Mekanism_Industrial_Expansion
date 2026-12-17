package cookie.mekanism_ie.common.inventory.slot;

import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;

import java.util.function.BooleanSupplier;

public class DynamicChemicalInventorySlot extends ChemicalInventorySlot {

    private final BooleanSupplier active;
    private final int x;
    private final int y;

    public DynamicChemicalInventorySlot(
            IChemicalTank tank,
            IContentsListener listener,
            int x,
            int y,
            BooleanSupplier active
    ) {
        super(
                tank,
                ChemicalInventorySlot.getFillExtractPredicate(tank),
                stack -> ChemicalInventorySlot.fillInsertCheck(tank, stack),
                listener,
                x,
                y
        );
        this.active = active;
        this.x = x;
        this.y = y;
        setSlotType(ContainerSlotType.INPUT);
        setSlotOverlay(SlotOverlay.MINUS);
    }

    @Override
    public InventoryContainerSlot createContainerSlot() {
        return new InventoryContainerSlot(
                this,
                x,
                y,
                ContainerSlotType.INPUT,
                SlotOverlay.MINUS,
                null,
                this::setStackUnchecked
        ) {
            @Override
            public boolean isActive() {
                return active.getAsBoolean();
            }
        };
    }
}
