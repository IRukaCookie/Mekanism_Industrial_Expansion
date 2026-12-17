package cookie.mekanism_ie.common.inventory.slot;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import mekanism.common.inventory.slot.BasicInventorySlot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class ModuleInventorySlot extends BasicInventorySlot {

    private final SelectedWindowData windowData;

    public ModuleInventorySlot(Predicate<ItemStack> validator, IContentsListener listener, int x, int y) {
        this(validator, listener, x, y, SelectedWindowData.UNSPECIFIED);
    }

    public ModuleInventorySlot(Predicate<ItemStack> validator, IContentsListener listener, int x, int y, SelectedWindowData windowData) {
        super(
                1,
                (stack, automationType) -> automationType == AutomationType.MANUAL,
                (stack, automationType) -> automationType == AutomationType.MANUAL,
                validator,
                listener,
                x,
                y
        );

        this.windowData = windowData;
        setSlotType(ContainerSlotType.INPUT);
    }

    @Override
    public InventoryContainerSlot createContainerSlot() {
        return new VirtualInventoryContainerSlot(
                this,
                windowData,
                null,
                this::setStackUnchecked
        );
    }
}
