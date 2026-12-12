package com.dimljr.unlimitedchest;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, UnlimitedChest.MODID);

    /**
     * The menu type for expanded chests. Both sides create the menu through
     * {@link ExpandedChestMenu#ExpandedChestMenu(int, net.minecraft.world.entity.player.Inventory)},
     * which always builds the same 54 slot layout.
     */
    public static final DeferredHolder<MenuType<?>, MenuType<ExpandedChestMenu>> EXPANDED_CHEST =
            MENUS.register("expanded_chest",
                    () -> new MenuType<>(ExpandedChestMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }
}
