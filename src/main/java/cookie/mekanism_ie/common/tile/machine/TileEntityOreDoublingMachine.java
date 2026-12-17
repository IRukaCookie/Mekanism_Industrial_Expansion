
package cookie.mekanism_ie.common.tile.machine;

import cookie.mekanism_ie.common.inventory.slot.ModuleInventorySlot;
import cookie.mekanism_ie.common.registry.IEMachines;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TileEntityOreDoublingMachine extends TileEntityConfigurableMachine {

    private int progress;
    private static final int MAX_PROGRESS = 1000;

    private MachineEnergyContainer<TileEntityOreDoublingMachine> energyContainer;

    private InputInventorySlot inputSlot;
    private OutputInventorySlot outputSlot1;
    private OutputInventorySlot outputSlot2;
    private OutputInventorySlot outputSlot3;
    private OutputInventorySlot outputSlot4;
    private EnergyInventorySlot energySlot;

    private ModuleInventorySlot dissolutionChamberSlot;
    private ModuleInventorySlot chemicalWasherSlot;
    private ModuleInventorySlot chemicalCrystallizerSlot;
    private ModuleInventorySlot chemicalInjectionChamberSlot;
    private ModuleInventorySlot purificationChamberSlot;
    private ModuleInventorySlot crusherSlot;
    private ModuleInventorySlot enrichmentChamberSlot;

    public TileEntityOreDoublingMachine(BlockPos pos, BlockState state) {
        super(IEMachines.ORE_DOUBLING_MACHINE, pos, state);

        configComponent.setupItemIOConfig(
                List.of(inputSlot),
                List.of(
                        outputSlot1,
                        outputSlot2,
                        outputSlot3,
                        outputSlot4
                ),
                energySlot,
                false
        );

        ConfigInfo energyConfig = configComponent.setupInputConfig(
                TransmissionType.ENERGY,
                energyContainer
        );

        if (energyConfig != null) {
            for (RelativeSide side : RelativeSide.values()) {
                energyConfig.setDataType(DataType.INPUT, side);
            }
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(
                configComponent,
                TransmissionType.ITEM
        );
    }

    private static boolean isMekanismMachine(
            ItemStack stack,
            String registryName
    ) {
        return stack.is(
                BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath(
                                "mekanism",
                                registryName
                        )
                )
        );
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(
            IContentsListener listener
    ) {
        EnergyContainerHelper builder =
                EnergyContainerHelper.forSideWithConfig(this);

        builder.addContainer(
                energyContainer = MachineEnergyContainer.input(this, listener)
        );

        return builder.build();
    }

    private boolean hasOreDoublingRecipe(ItemStack stack) {
        return true;
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(
            IContentsListener listener
    ) {
        InventorySlotHelper builder =
                InventorySlotHelper.forSideWithConfig(this);

        builder.addSlot(
                inputSlot = InputInventorySlot.at(
                        this::hasOreDoublingRecipe,
                        listener,
                        20,
                        20
                )
        );

        builder.addSlot(
                outputSlot1 = OutputInventorySlot.at(listener, 90, 20)
        );

        builder.addSlot(
                outputSlot2 = OutputInventorySlot.at(listener, 108, 20)
        );

        builder.addSlot(
                outputSlot3 = OutputInventorySlot.at(listener, 90, 38)
        );

        builder.addSlot(
                outputSlot4 = OutputInventorySlot.at(listener, 108, 38)
        );

        builder.addSlot(
                energySlot = EnergyInventorySlot.fillOrConvert(
                        energyContainer,
                        this::getLevel,
                        listener,
                        20,
                        56
                )
        );

        builder.addSlot(
                dissolutionChamberSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(
                                stack,
                                "chemical_dissolution_chamber"
                        ),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                chemicalWasherSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(stack, "chemical_washer"),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                chemicalCrystallizerSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(stack, "chemical_crystallizer"),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                chemicalInjectionChamberSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(
                                stack,
                                "chemical_injection_chamber"
                        ),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                purificationChamberSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(stack, "purification_chamber"),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                crusherSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(stack, "crusher"),
                        listener,
                        0,
                        0
                )
        );

        builder.addSlot(
                enrichmentChamberSlot = new ModuleInventorySlot(
                        stack -> isMekanismMachine(stack, "enrichment_chamber"),
                        listener,
                        0,
                        0
                )
        );

        return builder.build();
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();

        energySlot.fillContainerOrConvert();

        return sendUpdatePacket;
    }

    public int getProgress() {
        return progress;
    }

    public double getScaledProgress() {
        return Math.min(1.0, (double) progress / MAX_PROGRESS);
    }

    public void setProgress(int progress) {
        this.progress = Math.max(0, progress);
        markForSave();
    }

    public MachineEnergyContainer<TileEntityOreDoublingMachine>
    getEnergyContainer() {
        return energyContainer;
    }

    public InputInventorySlot getInputSlot() {
        return inputSlot;
    }

    public OutputInventorySlot getOutputSlot1() {
        return outputSlot1;
    }

    public OutputInventorySlot getOutputSlot2() {
        return outputSlot2;
    }

    public OutputInventorySlot getOutputSlot3() {
        return outputSlot3;
    }

    public OutputInventorySlot getOutputSlot4() {
        return outputSlot4;
    }

    public List<ModuleInventorySlot> getModuleSlots() {
        return List.of(
                dissolutionChamberSlot,
                chemicalWasherSlot,
                chemicalCrystallizerSlot,
                chemicalInjectionChamberSlot,
                purificationChamberSlot,
                crusherSlot,
                enrichmentChamberSlot
        );
    }
}
