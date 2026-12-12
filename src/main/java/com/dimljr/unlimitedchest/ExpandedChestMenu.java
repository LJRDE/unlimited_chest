package com.dimljr.unlimitedchest;

import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for expanded chests.
 *
 * <p>The menu always shows a 6x9 area (54 slots). Paging is implemented by {@link PagedContainer},
 * which maps those 54 slots onto the current page of the chest storage, so both sides build exactly
 * the same menu layout. Only the page number travels over the network, through a data slot.
 */
public class ExpandedChestMenu extends AbstractContainerMenu {

    public static final int COLUMNS = 9;
    public static final int ROWS = 6;
    public static final int PAGE_SIZE = COLUMNS * ROWS;

    private static final int CHEST_SLOT_X = 8;
    private static final int CHEST_SLOT_Y = 18;
    private static final int PLAYER_INV_X = 8;
    private static final int PLAYER_INV_Y = 139;
    private static final int HOTBAR_Y = 197;

    private static final int DATA_PAGE = 0;
    private static final int DATA_PAGES = 1;

    private final Container container;
    private final PageData data;
    private int page;

    /** Server side; {@code container} must expose exactly {@link #PAGE_SIZE} slots. */
    public ExpandedChestMenu(int containerId, Inventory playerInventory, Container container, int pages) {
        super(ModMenus.EXPANDED_CHEST.get(), containerId);
        this.container = container;
        this.data = new PageData(pages);

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                this.addSlot(new Slot(container, column + row * COLUMNS,
                        CHEST_SLOT_X + column * 18, CHEST_SLOT_Y + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9,
                        PLAYER_INV_X + column * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int column = 0; column < COLUMNS; column++) {
            this.addSlot(new Slot(playerInventory, column, PLAYER_INV_X + column * 18, HOTBAR_Y));
        }

        this.addDataSlots(this.data);
    }

    /** Client side; the page count is filled in by the server through the data slots. */
    public ExpandedChestMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(PAGE_SIZE), 1);
    }

    public int getPage() {
        return this.page;
    }

    public int getPageCount() {
        return Math.max(1, this.data.pages);
    }

    /** Server side page change; forces a full slot resync so the client shows the new page. */
    public void setPage(int newPage) {
        int clamped = Mth.clamp(newPage, 0, this.getPageCount() - 1);
        if (clamped == this.page) {
            return;
        }
        this.page = clamped;
        this.data.page = clamped;
        if (this.container instanceof PagedContainer paged) {
            paged.setPage(clamped);
        }
        this.broadcastFullState();
    }

    @Override
    public void setData(int id, int value) {
        super.setData(id, value);
        if (id == DATA_PAGE) {
            this.page = value;
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.getPageCount() <= 1) {
            return false;
        }
        if (id == 0) {
            this.setPage(this.page - 1);
            return true;
        }
        if (id == 1) {
            this.setPage(this.page + 1);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack moved = slot.getItem();
        result = moved.copy();

        if (index < PAGE_SIZE) {
            if (!this.moveItemStackTo(moved, PAGE_SIZE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(moved, 0, PAGE_SIZE, false)) {
            return ItemStack.EMPTY;
        }

        if (moved.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private static final class PageData implements ContainerData {

        private int page;
        private int pages;

        private PageData(int pages) {
            this.pages = Math.max(1, pages);
        }

        @Override
        public int get(int index) {
            return index == DATA_PAGE ? this.page : this.pages;
        }

        @Override
        public void set(int index, int value) {
            if (index == DATA_PAGE) {
                this.page = value;
            } else if (index == DATA_PAGES) {
                this.pages = Math.max(1, value);
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    }
}
