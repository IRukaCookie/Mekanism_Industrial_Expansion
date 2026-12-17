package cookie.mekanism_ie.common.registry;

import cookie.mekanism_ie.common.tile.machine.TileEntityOreDoublingMachine;
import mekanism.api.text.ILangEntry;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.content.blocktype.Machine;
import org.jetbrains.annotations.NotNull;

public final class IEBlockTypes {

    public static final Machine<TileEntityOreDoublingMachine> ORE_DOUBLING_MACHINE =
            Machine.MachineBuilder.createMachine(
                    () -> IEBlockEntities.ORE_DOUBLING_MACHINE,
                    IEMachineLang.DESCRIPTION_ORE_DOUBLING_MACHINE
            )
                    .withEnergyConfig(
                            () -> 2_500L,
                            () -> 300_000L
                    )
                    .with(AttributeSideConfig.ELECTRIC_MACHINE)
                    .withGui(() -> IEMenus.ORE_DOUBLING_MACHINE)
                    .build();

    private IEBlockTypes() {
    }

    private enum IEMachineLang implements ILangEntry {
        DESCRIPTION_ORE_DOUBLING_MACHINE(
                "description.mekanism_ie.ore_doubling_machine"
        );

        private final String translationKey;

        IEMachineLang(String translationKey) {
            this.translationKey = translationKey;
        }

        @Override
        public @NotNull String getTranslationKey() {
            return translationKey;
        }
    }
}
