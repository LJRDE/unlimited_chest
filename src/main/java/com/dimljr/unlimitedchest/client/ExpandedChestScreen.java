package com.dimljr.unlimitedchest.client;

import com.dimljr.unlimitedchest.ExpandedChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen for {@link ExpandedChestMenu}: renders the 6 row vanilla chest background and lets the
 * player scroll through the pages of an expanded chest.
 */
public class ExpandedChestScreen extends AbstractContainerScreen<ExpandedChestMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public ExpandedChestScreen(ExpandedChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageHeight = 222;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);

        int pages = this.menu.getPageCount();
        if (pages > 1) {
            Component label = Component.translatable("gui.unlimited_chest.page",
                    this.menu.getPage() + 1, pages);
            int width = this.font.width(label);
            guiGraphics.drawString(this.font, label, this.imageWidth - 8 - width, 6, 0x404040, false);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.menu.getPageCount() > 1
                && this.isHovering(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseX, mouseY)) {
            if (scrollY != 0.0D && this.minecraft != null) {
                int button = scrollY > 0.0D ? 0 : 1;
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
