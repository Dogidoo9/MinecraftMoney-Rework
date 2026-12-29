package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.block.entity.BankBlockEntity;
import com.artof.minecraftmoney.data.PlayerCurrencyData;
import com.artof.minecraftmoney.menu.BankMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BankActionPacket(BlockPos pos, boolean isDeposit, long amount) implements CustomPacketPayload {
    public static final Type<BankActionPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "bank_action"));
    public static final StreamCodec<FriendlyByteBuf, BankActionPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, BankActionPacket::pos,
        ByteBufCodecs.BOOL, BankActionPacket::isDeposit,
        ByteBufCodecs.VAR_LONG, BankActionPacket::amount,
        BankActionPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(BankActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || packet.amount() <= 0L) return;
            if (player.distanceToSqr(packet.pos().getX() + 0.5, packet.pos().getY() + 0.5,
                    packet.pos().getZ() + 0.5) > 64.0) return;
            BlockEntity entity = player.level().getBlockEntity(packet.pos());
            if (!(entity instanceof BankBlockEntity bank)) return;
            if (!(player.containerMenu instanceof BankMenu menu) || menu.getBlockEntity() != bank) return;

            long wallet = PlayerCurrencyData.getCurrency(player);
            long bankBalance = bank.getBalance((Player)player);
            if (packet.isDeposit()) {
                if (wallet < packet.amount() || bankBalance > Long.MAX_VALUE - packet.amount()) return;
                if (PlayerCurrencyData.removeCurrency((Player)player, packet.amount())) {
                    bank.deposit((Player)player, packet.amount());
                }
            } else {
                if (bankBalance < packet.amount() || wallet > Long.MAX_VALUE - packet.amount()) return;
                if (bank.withdraw((Player)player, packet.amount())) {
                    PlayerCurrencyData.addCurrency((Player)player, packet.amount());
                }
            }
        });
    }
}
