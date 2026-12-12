package com.dimljr.unlimitedchest.client;

import com.dimljr.unlimitedchest.ModMenus;
import com.dimljr.unlimitedchest.UnlimitedChest;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only setup. {@link RegisterMenuScreensEvent} implements {@code IModBusEvent}, so FML
 * registers this class on the mod event bus automatically (no {@code bus} attribute needed).
 */
@EventBusSubscriber(modid = UnlimitedChest.MODID, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.EXPANDED_CHEST.get(), ExpandedChestScreen::new);
    }
}
