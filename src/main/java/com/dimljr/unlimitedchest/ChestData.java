package com.dimljr.unlimitedchest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.Objects;

/**
 * All data of an expanded chest.
 *
 * <p>Everything is stored inside the chest's NeoForge persistent data tag
 * ({@link ChestBlockEntity#getPersistentData()}), which is saved together with the block entity and
 * needs no extra registration or codec:
 * <pre>
 *   "Level" : int   - expansion level (0 = vanilla chest)
 *   "Extra" : tag   - item list of the slots that vanilla does not know about
 * </pre>
 *
 * <p>Slot layout of an expanded chest:
 * <pre>
 *   slots 0..26             -> the vanilla chest inventory
 *   slots 27..capacity-1    -> additional slots stored in the persistent data
 * </pre>
 */
public final class ChestData {

    /** Amount of slots a vanilla (unexpanded) chest has. */
    public static final int BASE_SLOTS = 27;

    /** Amount of slots shown per GUI page. */
    public static final int SLOTS_PER_PAGE = 54;

    /** Highest reachable expansion level (9 pages / 486 slots). */
    public static final int MAX_LEVEL = 9;

    private static final String TAG_LEVEL = "Level";
    private static final String TAG_EXTRA = "Extra";

    private ChestData() {
    }

    public static int getLevel(ChestBlockEntity chest) {
        return Mth.clamp(chest.getPersistentData().getInt(TAG_LEVEL), 0, MAX_LEVEL);
    }

    /** Total amount of slots for the given expansion level. */
    public static int capacity(int level) {
        return level <= 0 ? BASE_SLOTS : SLOTS_PER_PAGE * Math.min(level, MAX_LEVEL);
    }

    /** Amount of slots that are not part of the vanilla chest inventory. */
    public static int extraSize(int level) {
        return Math.max(0, capacity(level) - BASE_SLOTS);
    }

    /** Amount of chests needed to go from {@code level} to {@code level + 1}. */
    public static int upgradeCost(int level) {
        return 4 * (level + 1);
    }

    /** Amount of GUI pages for the given expansion level. */
    public static int pages(int level) {
        return Math.max(1, (capacity(level) + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE);
    }

    /**
     * Sets the expansion level and resizes the stored extra slots, keeping every item that still
     * fits into the new size.
     */
    public static void applyLevel(ChestBlockEntity chest, int newLevel) {
        int level = Mth.clamp(newLevel, 0, MAX_LEVEL);
        NonNullList<ItemStack> previous = loadExtras(chest);

        NonNullList<ItemStack> resized = NonNullList.withSize(extraSize(level), ItemStack.EMPTY);
        for (int i = 0; i < Math.min(previous.size(), resized.size()); i++) {
            resized.set(i, previous.get(i));
        }

        chest.getPersistentData().putInt(TAG_LEVEL, level);
        saveExtras(chest, resized);
    }

    /** Loads the extra slots, sized after the current expansion level. */
    public static NonNullList<ItemStack> loadExtras(ChestBlockEntity chest) {
        int size = extraSize(getLevel(chest));
        NonNullList<ItemStack> slots = NonNullList.withSize(size, ItemStack.EMPTY);
        if (size > 0) {
            CompoundTag tag = chest.getPersistentData();
            if (tag.contains(TAG_EXTRA, Tag.TAG_COMPOUND)) {
                ContainerHelper.loadAllItems(tag.getCompound(TAG_EXTRA), slots, registryAccess(chest));
            }
        }
        return slots;
    }

    /** Stores the extra slots in the persistent data. */
    public static void saveExtras(ChestBlockEntity chest, NonNullList<ItemStack> slots) {
        CompoundTag extra = new CompoundTag();
        ContainerHelper.saveAllItems(extra, slots, registryAccess(chest));
        chest.getPersistentData().put(TAG_EXTRA, extra);
        chest.setChanged();
    }

    /**
     * Drops every item stored in the extra slots and resets the chest to level 0. Called before the
     * chest block is removed so that no items are lost.
     */
    public static void dropExtras(ChestBlockEntity chest) {
        Level level = chest.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockPos pos = chest.getBlockPos();
        for (ItemStack stack : loadExtras(chest)) {
            if (!stack.isEmpty()) {
                Block.popResource(level, pos, stack);
            }
        }
        CompoundTag tag = chest.getPersistentData();
        tag.remove(TAG_EXTRA);
        tag.putInt(TAG_LEVEL, 0);
        chest.setChanged();
    }

    private static HolderLookup.Provider registryAccess(ChestBlockEntity chest) {
        Level level = Objects.requireNonNull(chest.getLevel(), "chest block entity is not in a level");
        return level.registryAccess();
    }
}
