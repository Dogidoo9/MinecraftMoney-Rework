package com.artof.minecraftmoney.atm;

import com.artof.minecraftmoney.client.screen.ATMScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "minecraftmoney", value = Dist.CLIENT)
public final class ATMClientSetup {
    private ATMClientSetup() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ATMRegistry.ATM_MENU.get(), ATMScreen::new);
    }
}
