package cookie.mekanism_ie.common.tile.machine;

import cookie.mekanism_ie.common.inventory.slot.ModuleInventorySlot;
import cookie.mekanism_ie.common.recipe.machine.OreDoublingRecipe;
import cookie.mekanism_ie.common.registry.IEMachines;
import cookie.mekanism_ie.common.registry.IERecipeTypes;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.ChemicalSlotInfo;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

public class TileEntityOreDoublingMachine extends TileEntityConfigurableMachine {

    private static final int MAX_PROGRESS = 1_000;
    private static final long MAX_CHEMICAL = 10L * FluidType.BUCKET_VOLUME;

    private int progress;

    private MachineEnergyContainer<TileEntityOreDoublingMachine> energyContainer;

    private InputInventorySlot inputSlot;
    private OutputInventorySlot outputSlot1;
    private OutputInventorySlot outputSlot2;
    private OutputInventorySlot outputSlot3;
    private OutputInventorySlot outputSlot4;
    private OutputInventorySlot secondaryOutputSlot;
    private EnergyInventorySlot energySlot;

    private ChemicalInventorySlot oxygenInputSlot;
    private ChemicalInventorySlot hydrogenChlorideInputSlot;
    private ChemicalInventorySlot sulfuricAcidInputSlot;

    private IChemicalTank oxygenTank;
    private IChemicalTank hydrogenChlorideTank;
    private IChemicalTank sulfuricAcidTank;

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
                List.of(outputSlot1, outputSlot2, outputSlot3, outputSlot4, secondaryOutputSlot),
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

        ConfigInfo chemicalConfig = configComponent.getConfig(TransmissionType.CHEMICAL);
        if (chemicalConfig != null) {
            chemicalConfig.addSlotInfo(
                    DataType.INPUT,
                    new ChemicalSlotInfo(
                            true,
                            false,
                            oxygenTank,
                            hydrogenChlorideTank,
                            sulfuricAcidTank
                    )
            );
            for (RelativeSide side : RelativeSide.values()) {
                chemicalConfig.setDataType(DataType.INPUT, side);
            }
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM);
    }

    private static boolean isMekanismMachine(ItemStack stack, String registryName) {
        return stack.is(
                BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath("mekanism", registryName)
                )
        );
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(
            IContentsListener listener
    ) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSideWithConfig(this);
        builder.addTank(oxygenTank = BasicChemicalTank.inputModern(
                MAX_CHEMICAL,
                stack -> true,
                stack -> stack.getChemical() == MekanismChemicals.OXYGEN.get(),
                listener
        ));
        builder.addTank(hydrogenChlorideTank = BasicChemicalTank.inputModern(
                MAX_CHEMICAL,
                stack -> true,
                stack -> stack.getChemical() == MekanismChemicals.HYDROGEN_CHLORIDE.get(),
                listener
        ));
        builder.addTank(sulfuricAcidTank = BasicChemicalTank.inputModern(
                MAX_CHEMICAL,
                stack -> true,
                stack -> stack.getChemical() == MekanismChemicals.SULFURIC_ACID.get(),
                listener
        ));
        return builder.build();
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(
            IContentsListener listener
    ) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSideWithConfig(this);
        builder.addContainer(
                energyContainer = MachineEnergyContainer.input(this, listener)
        );
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(
            IContentsListener listener
    ) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);

        builder.addSlot(inputSlot = InputInventorySlot.at(
                this::hasOreDoublingRecipe,
                listener,
                20,
                56
        ));
        builder.addSlot(outputSlot1 = OutputInventorySlot.at(listener, 90, 20));
        builder.addSlot(outputSlot2 = OutputInventorySlot.at(listener, 108, 20));
        builder.addSlot(outputSlot3 = OutputInventorySlot.at(listener, 90, 38));
        builder.addSlot(outputSlot4 = OutputInventorySlot.at(listener, 108, 38));
        builder.addSlot(secondaryOutputSlot = OutputInventorySlot.at(listener, 72, 56));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(
                energyContainer,
                this::getLevel,
                listener,
                20,
                74
        ));

        builder.addSlot(oxygenInputSlot = new MultiplierChemicalInventorySlot(
                oxygenTank,
                listener,
                7,
                43,
                this::isOxygenSlotVisible
        ));
        builder.addSlot(hydrogenChlorideInputSlot = new MultiplierChemicalInventorySlot(
                hydrogenChlorideTank,
                listener,
                25,
                43,
                this::isHydrogenChlorideSlotVisible
        ));
        builder.addSlot(sulfuricAcidInputSlot = new MultiplierChemicalInventorySlot(
                sulfuricAcidTank,
                listener,
                43,
                43,
                this::isSulfuricAcidSlotVisible
        ));

        builder.addSlot(dissolutionChamberSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "chemical_dissolution_chamber"),
                listener,
                0,
                0
        ));
        builder.addSlot(chemicalWasherSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "chemical_washer"),
                listener,
                0,
                0
        ));
        builder.addSlot(chemicalCrystallizerSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "chemical_crystallizer"),
                listener,
                0,
                0
        ));
        builder.addSlot(chemicalInjectionChamberSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "chemical_injection_chamber"),
                listener,
                0,
                0
        ));
        builder.addSlot(purificationChamberSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "purification_chamber"),
                listener,
                0,
                0
        ));
        builder.addSlot(crusherSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "crusher"),
                listener,
                0,
                0
        ));
        builder.addSlot(enrichmentChamberSlot = new ModuleInventorySlot(
                stack -> isMekanismMachine(stack, "enrichment_chamber"),
                listener,
                0,
                0
        ));
        return builder.build();
    }

    private boolean hasOreDoublingRecipe(ItemStack stack) {
        return findRecipe(stack) != null;
    }

    private OreDoublingRecipe findRecipe(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return null;
        }
        return level.getRecipeManager()
                .getAllRecipesFor(IERecipeTypes.ORE_DOUBLING_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .filter(recipe -> recipe.matches(new SingleRecipeInput(stack), level))
                .findFirst()
                .orElse(null);
    }

    public int getMultiplier() {
        boolean dissolution = !dissolutionChamberSlot.getStack().isEmpty();
        boolean washer = !chemicalWasherSlot.getStack().isEmpty();
        boolean crystallizer = !chemicalCrystallizerSlot.getStack().isEmpty();
        boolean injection = !chemicalInjectionChamberSlot.getStack().isEmpty();
        boolean purification = !purificationChamberSlot.getStack().isEmpty();
        boolean crusher = !crusherSlot.getStack().isEmpty();
        boolean enrichment = !enrichmentChamberSlot.getStack().isEmpty();

        if (dissolution && washer && crystallizer && injection && purification && crusher && enrichment) {
            return 5;
        }
        if (injection && purification && crusher && enrichment) {
            return 4;
        }
        if (purification && crusher && enrichment) {
            return 3;
        }
        return enrichment ? 2 : 1;
    }

    private boolean isOxygenSlotVisible() {
        return getMultiplier() >= 3;
    }

    private boolean isHydrogenChlorideSlotVisible() {
        return getMultiplier() >= 4;
    }

    private boolean isSulfuricAcidSlotVisible() {
        return getMultiplier() >= 5;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();
        oxygenInputSlot.fillTank();
        hydrogenChlorideInputSlot.fillTank();
        sulfuricAcidInputSlot.fillTank();
        processRecipe();
        return sendUpdatePacket;
    }

    private void processRecipe() {
        OreDoublingRecipe recipe = findRecipe(inputSlot.getStack());
        int multiplier = getMultiplier();
        ItemStack result = recipe == null ? ItemStack.EMPTY : getResult(recipe, multiplier);
        ItemStack secondaryResult = recipe == null
                ? ItemStack.EMPTY
                : getSecondaryResult(recipe, multiplier);

        if (recipe == null
                || !hasRequiredInputs(recipe, multiplier)
                || result.isEmpty()
                || !canOutput(result)
                || (recipe.secondaryOutputChance() > 0 && !recipe.secondaryOutput().isEmpty()
                && !canOutput(secondaryOutputSlot, getSecondaryResult(recipe, multiplier)))
                || energyContainer.getEnergy() < energyContainer.getEnergyPerTick()) {
            setProgress(0);
            setActive(false);
            return;
        }

        energyContainer.extract(
                energyContainer.getEnergyPerTick(),
                Action.EXECUTE,
                AutomationType.INTERNAL
        );
        setActive(true);

        if (progress + 1 >= MAX_PROGRESS) {
            inputSlot.extractItem(
                    recipe.getItemCount(multiplier),
                    Action.EXECUTE,
                    AutomationType.INTERNAL
            );
            consumeChemicals(recipe.getChemicalInput(multiplier));
            insertOutput(result);
            if (!secondaryResult.isEmpty()
                    && level != null
                    && level.getRandom().nextFloat() < recipe.secondaryOutputChance()) {
                insertOutput(secondaryOutputSlot, secondaryResult);
            }
            setProgress(0);
        } else {
            setProgress(progress + 1);
        }
    }

    private boolean hasRequiredInputs(OreDoublingRecipe recipe, int multiplier) {
        if (recipe.getItemCount(multiplier) <= 0
                || inputSlot.getCount() < recipe.getItemCount(multiplier)) {
            return false;
        }
        for (Map.Entry<String, Integer> requirement : recipe.getChemicalInput(multiplier).entrySet()) {
            IChemicalTank tank = getTank(requirement.getKey());
            if (tank == null || requirement.getValue() <= 0
                    || tank.getStored() < requirement.getValue()) {
                return false;
            }
        }
        return true;
    }

    private ItemStack getResult(OreDoublingRecipe recipe, int multiplier) {
        long count = (long) recipe.output().getCount() * multiplier;
        if (count <= 0 || count > (long) recipe.output().getMaxStackSize() * 4) {
            return ItemStack.EMPTY;
        }
        return recipe.output().copyWithCount((int) count);
    }

    private ItemStack getSecondaryResult(OreDoublingRecipe recipe, int multiplier) {
        if (recipe.secondaryOutput().isEmpty()) {
            return ItemStack.EMPTY;
        }
        long count = (long) recipe.secondaryOutput().getCount() * multiplier;
        if (count <= 0 || count > recipe.secondaryOutput().getMaxStackSize()) {
            return ItemStack.EMPTY;
        }
        return recipe.secondaryOutput().copyWithCount((int) count);
    }

    private IChemicalTank getTank(String chemicalId) {
        return switch (chemicalId) {
            case "mekanism:oxygen" -> oxygenTank;
            case "mekanism:hydrogen_chloride" -> hydrogenChlorideTank;
            case "mekanism:sulfuric_acid" -> sulfuricAcidTank;
            default -> null;
        };
    }

    private void consumeChemicals(Map<String, Integer> requirements) {
        requirements.forEach((chemicalId, amount) -> {
            IChemicalTank tank = getTank(chemicalId);
            if (tank != null) {
                tank.extract(amount, Action.EXECUTE, AutomationType.INTERNAL);
            }
        });
    }

    private List<OutputInventorySlot> getOutputSlots() {
        return List.of(outputSlot1, outputSlot2, outputSlot3, outputSlot4);
    }

    private boolean canOutput(ItemStack result) {
        int remaining = result.getCount();
        for (OutputInventorySlot slot : getOutputSlots()) {
            ItemStack stored = slot.getStack();
            if (stored.isEmpty()) {
                remaining -= result.getMaxStackSize();
            } else if (ItemStack.isSameItemSameComponents(stored, result)) {
                remaining -= Math.max(0, stored.getMaxStackSize() - stored.getCount());
            }
            if (remaining <= 0) {
                return true;
            }
        }
        return false;
    }

    private boolean canOutput(OutputInventorySlot slot, ItemStack result) {
        ItemStack stored = slot.getStack();
        return stored.isEmpty()
                || (ItemStack.isSameItemSameComponents(stored, result)
                && stored.getCount() + result.getCount() <= stored.getMaxStackSize());
    }

    private void insertOutput(ItemStack result) {
        int remaining = result.getCount();
        for (OutputInventorySlot slot : getOutputSlots()) {
            ItemStack stored = slot.getStack();
            if (!stored.isEmpty() && !ItemStack.isSameItemSameComponents(stored, result)) {
                continue;
            }
            int currentCount = stored.isEmpty() ? 0 : stored.getCount();
            int amount = Math.min(remaining, result.getMaxStackSize() - currentCount);
            if (amount <= 0) {
                continue;
            }
            ItemStack updated = stored.isEmpty() ? result.copyWithCount(amount) : stored.copy();
            if (!stored.isEmpty()) {
                updated.grow(amount);
            }
            slot.setStackUnchecked(updated);
            remaining -= amount;
            if (remaining == 0) {
                return;
            }
        }
    }

    private void insertOutput(OutputInventorySlot slot, ItemStack result) {
        ItemStack stored = slot.getStack();
        if (stored.isEmpty()) {
            slot.setStackUnchecked(result.copy());
        } else if (ItemStack.isSameItemSameComponents(stored, result)
                && stored.getCount() + result.getCount() <= stored.getMaxStackSize()) {
            ItemStack updated = stored.copy();
            updated.grow(result.getCount());
            slot.setStackUnchecked(updated);
        }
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

    public MachineEnergyContainer<TileEntityOreDoublingMachine> getEnergyContainer() {
        return energyContainer;
    }

    public IChemicalTank getOxygenTank() {
        return oxygenTank;
    }

    public IChemicalTank getHydrogenChlorideTank() {
        return hydrogenChlorideTank;
    }

    public IChemicalTank getSulfuricAcidTank() {
        return sulfuricAcidTank;
    }

    public List<IChemicalTank> getChemicalTankList() {
        return List.of(oxygenTank, hydrogenChlorideTank, sulfuricAcidTank);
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

    private static final class MultiplierChemicalInventorySlot extends ChemicalInventorySlot {

        private final BooleanSupplier active;
        private final int x;
        private final int y;

        private MultiplierChemicalInventorySlot(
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
}
