package com.dimljr.unlimitedchest.client;

import com.dimljr.unlimitedchest.ExpandedChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen for {@link ExpandedChestMenu}: renders the 6 row vanilla chest background and lets the
 * player switch pages with the mouse wheel or by clicking the arrows next to the page label.
 */
public class ExpandedChestScreen extends AbstractContainerScreen<ExpandedChestMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    private static final int LABEL_Y = 6;
    private static final int ARROW_HIT_WIDTH = 10;

    /** X positions of the drawn arrows, relative to the GUI origin. -1 when not drawn. */
    private int prevArrowX = -1;
    private int nextArrowX = -1;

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
        if (pages <= 1) {
            this.prevArrowX = -1;
            this.nextArrowX = -1;
            return;
        }

        Component label = Component.translatable("gui.unlimited_chest.page",
                this.menu.getPage() + 1, pages);
        int labelWidth = this.font.width(label);
        int textX = this.imageWidth - 8 - labelWidth;

        this.prevArrowX = textX - 11;
        this.nextArrowX = textX + labelWidth + 3;

        boolean hasPrev = this.menu.getPage() > 0;
        boolean hasNext = this.menu.getPage() < pages - 1;

        guiGraphics.drawString(this.font, "<", this.prevArrowX, LABEL_Y, hasPrev ? 0x404040 : 0xA8A8A8, false);
        guiGraphics.drawString(this.font, label, textX, LABEL_Y, 0x404040, false);
        guiGraphics.drawString(this.font, ">", this.nextArrowX, LABEL_Y, hasNext ? 0x404040 : 0xA8A8A8, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.menu.getPageCount() > 1) {
            int x = (int) mouseX - this.leftPos;
            int y = (int) mouseY - this.topPos;
            if (y >= LABEL_Y - 2 && y <= LABEL_Y + 9) {
                if (this.prevArrowX >= 0 && x >= this.prevArrowX - 2 && x <= this.prevArrowX + ARROW_HIT_WIDTH) {
                    this.requestPage(-1);
                    return true;
                }
                if (this.nextArrowX >= 0 && x >= this.nextArrowX - 2 && x <= this.nextArrowX + ARROW_HIT_WIDTH) {
                    this.requestPage(1);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.menu.getPageCount() > 1
                && this.isHovering(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseX, mouseY)) {
            if (scrollY != 0.0D) {
                this.requestPage(scrollY > 0.0D ? -1 : 1);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** Asks the server to move one page; the answer comes back as a data slot update. */
    private void requestPage(int delta) {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, delta < 0 ? 0 : 1);
    }
}
