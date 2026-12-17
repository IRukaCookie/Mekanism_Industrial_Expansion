
package cookie.mekanism_ie.client.gui;

import cookie.mekanism_ie.common.inventory.slot.ModuleInventorySlot;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.slot.GuiVirtualSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import com.mojang.blaze3d.vertex.VertexConsumer;

public class GuiModuleSlot extends GuiVirtualSlot {

    private static final int GHOST_ALPHA = 0xA68B8B8B;

    private final ModuleInventorySlot inventorySlot;
    private final ItemStack ghostStack;

    public GuiModuleSlot(
            IGUIWindow window,
            IGuiWrapper gui,
            int x,
            int y,
            VirtualInventoryContainerSlot containerSlot,
            ModuleInventorySlot inventorySlot,
            ItemStack ghostStack
    ) {
        super(window, SlotType.NORMAL, gui, x, y, containerSlot);
        this.inventorySlot = inventorySlot;
        this.ghostStack = ghostStack.copy();
    }

    @Override
    protected void drawContents(net.minecraft.client.gui.@NotNull GuiGraphics guiGraphics) {
        if (!inventorySlot.getStack().isEmpty()) {
            super.drawContents(guiGraphics);
            return;
        }

        if (ghostStack.isEmpty()) {
            return;
        }

        int x = relativeX + 1;
        int y = relativeY + 1;

        guiGraphics.renderFakeItem(ghostStack, x, y);
        guiGraphics.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, GHOST_ALPHA);
    }

    private record GhostVertexConsumer(VertexConsumer parent, float alphaScale) implements VertexConsumer {

        @Override
        public @NotNull VertexConsumer addVertex(float x, float y, float z) {
            parent.addVertex(x, y, z);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setColor(int r, int g, int b, int a) {
            parent.setColor(r, g, b, (int) (a * alphaScale));
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv(float u, float v) {
            parent.setUv(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv1(int u, int v) {
            parent.setUv1(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv2(int u, int v) {
            parent.setUv2(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setNormal(float x, float y, float z) {
            parent.setNormal(x, y, z);
            return this;
        }
    }
}