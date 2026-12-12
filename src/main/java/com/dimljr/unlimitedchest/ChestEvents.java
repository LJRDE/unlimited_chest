package com.dimljr.unlimitedchest;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

import java.util.ArrayList;

/**
 * All in-game behaviour of the mod:
 * <ul>
 *     <li>sneak + right click a single chest while holding chests -> upgrade it, consuming chests;</li>
 *     <li>sneak + right click with anything else -> show the current level and the next upgrade cost;</li>
 *     <li>right click an expanded chest -> open the paged container menu;</li>
 *     <li>breaking/exploding an expanded chest -> drop the items stored in the extra slots.</li>
 * </ul>
 */
@EventBusSubscriber(modid = UnlimitedChest.MODID)
public final class ChestEvents {

    private ChestEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Level level = event.getLevel();
        // The client lets vanilla send the interaction packet; everything happens on the server.
        if (level.isClientSide()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock) || !state.hasProperty(ChestBlock.TYPE)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        if (state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return;
        }

        Player player = event.getEntity();
        int chestLevel = ChestData.getLevel(chest);

        if (player.isShiftKeyDown()) {
            event.setCanceled(true);
            if (player.getMainHandItem().is(Items.CHEST)) {
                tryUpgrade(player, chest, chestLevel);
            } else {
                sendInfo(player, chestLevel);
            }
            return;
        }

        if (chestLevel > 0 && player instanceof ServerPlayer serverPlayer) {
            event.setCanceled(true);
            openExpandedChest(serverPlayer, chest, chestLevel);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) {
            return;
        }
        BlockPos pos = event.getPos();
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest && ChestData.getLevel(chest) > 0) {
            ChestData.dropExtras(chest);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        for (BlockPos pos : new ArrayList<>(event.getAffectedBlocks())) {
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest && ChestData.getLevel(chest) > 0) {
                ChestData.dropExtras(chest);
            }
        }
    }

    private static void openExpandedChest(ServerPlayer player, ChestBlockEntity chest, int chestLevel) {
        int pages = ChestData.pages(chestLevel);
        ExpandedChestContainer storage = new ExpandedChestContainer(chest, ChestData.loadExtras(chest));
        PagedContainer paged = new PagedContainer(storage);

        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return chest.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player p) {
                storage.startOpen(p);
                return new ExpandedChestMenu(containerId, inventory, paged, pages);
            }
        });
    }

    private static void tryUpgrade(Player player, ChestBlockEntity chest, int currentLevel) {
        if (currentLevel >= ChestData.MAX_LEVEL) {
            player.displayClientMessage(Component.translatable("message.unlimited_chest.max_level",
                    ChestData.capacity(ChestData.MAX_LEVEL)).withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        int cost = ChestData.upgradeCost(currentLevel);
        if (!player.isCreative()) {
            if (countChests(player) < cost) {
                player.displayClientMessage(Component.translatable("message.unlimited_chest.not_enough",
                        cost, currentLevel, ChestData.MAX_LEVEL).withStyle(ChatFormatting.RED), true);
                return;
            }
            consumeChests(player, cost);
        }

        int newLevel = currentLevel + 1;
        ChestData.applyLevel(chest, newLevel);

        Level level = chest.getLevel();
        if (level != null) {
            level.playSound(null, chest.getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS,
                    0.8F, 1.0F + 0.05F * newLevel);
            player.displayClientMessage(Component.translatable("message.unlimited_chest.upgraded",
                    ChestData.capacity(newLevel), newLevel, ChestData.MAX_LEVEL).withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static void sendInfo(Player player, int chestLevel) {
        int capacity = ChestData.capacity(chestLevel);
        if (chestLevel >= ChestData.MAX_LEVEL) {
            player.displayClientMessage(Component.translatable("message.unlimited_chest.max_level", capacity)
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        player.displayClientMessage(Component.translatable("message.unlimited_chest.info",
                        chestLevel, ChestData.MAX_LEVEL, capacity, ChestData.upgradeCost(chestLevel))
                .withStyle(ChatFormatting.GRAY), true);
    }

    private static int countChests(Player player) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.CHEST)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeChests(Player player, int amount) {
        Inventory inventory = player.getInventory();
        int remaining = amount;
        for (int i = 0; i < 36 && remaining > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(Items.CHEST)) {
                continue;
            }
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        inventory.setChanged();
    }
}
