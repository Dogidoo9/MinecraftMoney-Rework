package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.network.ATMAccountSyncPacket;
import com.artof.minecraftmoney.network.ATMActionPacket;
import com.artof.minecraftmoney.network.GovernmentActionPacket;
import com.artof.minecraftmoney.network.BankActionPacket;
import com.artof.minecraftmoney.network.ExperienceActionPacket;
import com.artof.minecraftmoney.network.PortableBankActionPacket;
import com.artof.minecraftmoney.network.ShopBuyPacket;
import com.artof.minecraftmoney.network.ShopSellPacket;
import com.artof.minecraftmoney.network.SyncCurrencyPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NetworkHandler {
    public static final String PROTOCOL_VERSION = "1";

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NetworkHandler::registerPackets);
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("minecraftmoney").versioned(PROTOCOL_VERSION);
        registrar.playToClient(SyncCurrencyPacket.TYPE, SyncCurrencyPacket.STREAM_CODEC, SyncCurrencyPacket::handle);
        registrar.playToServer(BankActionPacket.TYPE, BankActionPacket.STREAM_CODEC, BankActionPacket::handle);
        registrar.playToServer(ShopBuyPacket.TYPE, ShopBuyPacket.STREAM_CODEC, ShopBuyPacket::handle);
        registrar.playToServer(ShopSellPacket.TYPE, ShopSellPacket.STREAM_CODEC, ShopSellPacket::handle);
        registrar.playToServer(ExperienceActionPacket.TYPE, ExperienceActionPacket.STREAM_CODEC, ExperienceActionPacket::handle);
        registrar.playToServer(PortableBankActionPacket.TYPE, PortableBankActionPacket.STREAM_CODEC, PortableBankActionPacket::handle);
        registrar.playToServer(ATMActionPacket.TYPE, ATMActionPacket.STREAM_CODEC, ATMActionPacket::handle);
        registrar.playToClient(ATMAccountSyncPacket.TYPE, ATMAccountSyncPacket.STREAM_CODEC, ATMAccountSyncPacket::handle);
        registrar.playToServer(GovernmentActionPacket.TYPE, GovernmentActionPacket.STREAM_CODEC, GovernmentActionPacket::handle);
        registrar.playToClient(PublicJobsSyncPacket.TYPE, PublicJobsSyncPacket.STREAM_CODEC, PublicJobsSyncPacket::handle);
        registrar.playToServer(GovernmentDonationPacket.TYPE, GovernmentDonationPacket.STREAM_CODEC, GovernmentDonationPacket::handle);
    }

    public static void sendToPlayer(ServerPlayer player, SyncCurrencyPacket packet) {
        PacketDistributor.sendToPlayer(player, (CustomPacketPayload)packet, new CustomPacketPayload[0]);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("minecraftmoney", path);
    }
}
