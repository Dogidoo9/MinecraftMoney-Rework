package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.atm.ATMClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ATMAccountSyncPacket(double balance, long wallet, String history, long nextInterestAt)
        implements CustomPacketPayload {
    public static final Type<ATMAccountSyncPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "atm_account_sync"));
    public static final StreamCodec<FriendlyByteBuf, ATMAccountSyncPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, ATMAccountSyncPacket::balance,
        ByteBufCodecs.VAR_LONG, ATMAccountSyncPacket::wallet,
        ByteBufCodecs.STRING_UTF8, ATMAccountSyncPacket::history,
        ByteBufCodecs.VAR_LONG, ATMAccountSyncPacket::nextInterestAt,
        ATMAccountSyncPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ATMAccountSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ATMClientData.update(packet));
    }
}
