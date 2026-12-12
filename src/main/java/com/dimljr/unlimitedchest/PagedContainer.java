package com.dimljr.unlimitedchest;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A 54 slot window onto {@link ExpandedChestContainer}: every slot index is offset by the current
 * page. Because the menu always exposes exactly {@link ExpandedChestMenu#PAGE_SIZE} slots, the
 * client menu can be built without any extra packet data - only the page number is synchronised.
 */
public class PagedContainer implements Container {

    private final ExpandedChestContainer storage;
    private int page;

    public PagedContainer(ExpandedChestContainer storage) {
        this.storage = storage;
    }

    public void setPage(int page) {
        this.page = Math.max(0, page);
    }

    private int storageIndex(int slot) {
        return this.page * ExpandedChestMenu.PAGE_SIZE + slot;
    }

    private boolean inRange(int index) {
        return index >= 0 && index < this.storage.getContainerSize();
    }

    @Override
    public int getContainerSize() {
        return ExpandedChestMenu.PAGE_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        int index = this.storageIndex(slot);
        return this.inRange(index) ? this.storage.getItem(index) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        int index = this.storageIndex(slot);
        return this.inRange(index) ? this.storage.removeItem(index, amount) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        int index = this.storageIndex(slot);
        return this.inRange(index) ? this.storage.removeItemNoUpdate(index) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        int index = this.storageIndex(slot);
        if (this.inRange(index)) {
            this.storage.setItem(index, stack);
        }
    }

    @Override
    public void setChanged() {
        this.storage.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.storage.stillValid(player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        int index = this.storageIndex(slot);
        return this.inRange(index) && this.storage.canPlaceItem(index, stack);
    }

    public void clearContent() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            int index = this.storageIndex(i);
            if (this.inRange(index)) {
                this.storage.setItem(index, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void startOpen(Player player) {
        this.storage.startOpen(player);
    }

    @Override
    public void stopOpen(Player player) {
        this.storage.stopOpen(player);
    }
}
