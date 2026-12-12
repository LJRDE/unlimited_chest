package com.dimljr.unlimitedchest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/**
 * The complete storage of an expanded chest: the vanilla 27 slots plus the extra slots that live in
 * the chest's persistent data.
 */
public class ExpandedChestContainer implements Container {

    private final ChestBlockEntity chest;
    private final NonNullList<ItemStack> extras;

    public ExpandedChestContainer(ChestBlockEntity chest, NonNullList<ItemStack> extras) {
        this.chest = chest;
        this.extras = extras;
    }

    @Override
    public int getContainerSize() {
        return ChestData.BASE_SLOTS + this.extras.size();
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
        if (slot < 0 || slot >= this.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        if (slot < ChestData.BASE_SLOTS) {
            return this.chest.getItem(slot);
        }
        return this.extras.get(slot - ChestData.BASE_SLOTS);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < ChestData.BASE_SLOTS) {
            return this.chest.removeItem(slot, amount);
        }
        int index = slot - ChestData.BASE_SLOTS;
        if (index < 0 || index >= this.extras.size() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = this.extras.get(index);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = stack.split(amount);
        if (stack.isEmpty()) {
            this.extras.set(index, ItemStack.EMPTY);
        }
        this.setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < ChestData.BASE_SLOTS) {
            return this.chest.removeItemNoUpdate(slot);
        }
        int index = slot - ChestData.BASE_SLOTS;
        if (index < 0 || index >= this.extras.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = this.extras.get(index);
        this.extras.set(index, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < ChestData.BASE_SLOTS) {
            this.chest.setItem(slot, stack);
            return;
        }
        int index = slot - ChestData.BASE_SLOTS;
        if (index < 0 || index >= this.extras.size()) {
            return;
        }
        this.extras.set(index, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        ChestData.saveExtras(this.chest, this.extras);
        this.chest.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        BlockPos pos = this.chest.getBlockPos();
        return player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot < ChestData.BASE_SLOTS) {
            return this.chest.canPlaceItem(slot, stack);
        }
        return true;
    }

    public void clearContent() {
        for (int i = 0; i < this.extras.size(); i++) {
            this.extras.set(i, ItemStack.EMPTY);
        }
        this.setChanged();
    }

    @Override
    public void startOpen(Player player) {
        this.chest.startOpen(player);
    }

    @Override
    public void stopOpen(Player player) {
        this.chest.stopOpen(player);
    }
}
