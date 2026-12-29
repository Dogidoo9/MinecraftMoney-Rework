package com.artof.minecraftmoney.government;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "minecraftmoney", value = Dist.CLIENT)
public final class GovernmentClientSetup {
    private GovernmentClientSetup() {}
    @SubscribeEvent public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(GovernmentRegistry.ADMIN_MENU.get(), GovernmentAdminScreen::new);
        event.register(GovernmentRegistry.JOBS_MENU.get(), PublicJobsScreen::new);
        event.register(GovernmentRegistry.DONATION_MENU.get(), GovernmentDonationScreen::new);
    }
}
