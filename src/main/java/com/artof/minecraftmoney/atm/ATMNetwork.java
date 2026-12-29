package com.artof.minecraftmoney.atm;

import com.artof.minecraftmoney.network.ATMAccountSyncPacket;
import com.artof.minecraftmoney.network.ATMActionPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ATMNetwork {
    private ATMNetwork() {}

    public static void register(IEventBus bus) {
        bus.addListener(ATMNetwork::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("minecraftmoney").versioned("1");
        registrar.playToServer(ATMActionPacket.TYPE, ATMActionPacket.STREAM_CODEC, ATMActionPacket::handle);
        registrar.playToClient(ATMAccountSyncPacket.TYPE, ATMAccountSyncPacket.STREAM_CODEC, ATMAccountSyncPacket::handle);
    }
}
