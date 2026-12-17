package cookie.mekanism_ie.client.gui.tooltip;

import cookie.mekanism_ie.common.MekanismIE;
import cookie.mekanism_ie.common.registry.IEMachines;
import mekanism.api.inventory.IInventorySlot;
import mekanism.client.key.MekKeyHandler;
import mekanism.client.key.MekanismKeyHandler;
import mekanism.common.attachments.containers.ContainerType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.List;

@EventBusSubscriber(modid = MekanismIE.MODID, value = Dist.CLIENT)
public final class TooltipOreDoublingMachine {

    private TooltipOreDoublingMachine() {
    }

    @SubscribeEvent
    public static void addDoublingMultiplier(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (!stack.is(IEMachines.ORE_DOUBLING_MACHINE.getItemHolder())
                || !MekKeyHandler.isKeyPressed(MekanismKeyHandler.detailsKey)) {
            return;
        }

        List<IInventorySlot> slots =
                ContainerType.ITEM.getAttachmentContainersIfPresent(stack);

        int multiplier = getMultiplier(slots);
        event.getToolTip().add(Component.translatable(
                "tooltip.mekanism_ie.ore_doubling_multiplier",
                multiplier
        ));
    }



    private static int getMultiplier(List<IInventorySlot> slots) {
        if (slots.size() < 13) {
            return 1;
        }

        boolean[] module = new boolean[7];
        for (int i = 0; i < module.length; i++) {
            module[i] = !slots.get(6 + i).getStack().isEmpty();
        }

        if (module[0] && module[1] && module[2] && module[3]
                && module[4] && module[5] && module[6]) {
            return 5;
        }
        if (!module[0] && !module[1] && !module[2]
                && module[3] && module[4] && module[5] && module[6]) {
            return 4;
        }
        if (!module[0] && !module[1] && !module[2] && !module[3]
                && module[4] && module[5] && module[6]) {
            return 3;
        }
        if (!module[0] && !module[1] && !module[2] && !module[3]
                && !module[4] && !module[5] && module[6]) {
            return 2;
        }

        return 1;
    }
}
