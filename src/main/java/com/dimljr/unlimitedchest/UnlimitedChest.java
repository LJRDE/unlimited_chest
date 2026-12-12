package com.dimljr.unlimitedchest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Unlimited Chest - lets players expand a vanilla chest by feeding it chests.
 *
 * <p>Design notes:
 * <ul>
 *     <li>The vanilla chest block/block entity is kept untouched, so vanilla behaviour (double
 *     chests, hoppers, comparators, breaking, opening animation) keeps working.</li>
 *     <li>Expansion data (level + the extra slots) lives in the chest's NeoForge persistent data,
 *     so it is saved together with the chest.</li>
 *     <li>Chests with a level greater than zero are opened with a paged container menu that always
 *     shows 54 slots per page (see {@link ExpandedChestMenu}).</li>
 * </ul>
 */
@Mod(UnlimitedChest.MODID)
public final class UnlimitedChest {

    public static final String MODID = "unlimited_chest";

    public UnlimitedChest(IEventBus modEventBus) {
        ModMenus.MENUS.register(modEventBus);
    }
}
