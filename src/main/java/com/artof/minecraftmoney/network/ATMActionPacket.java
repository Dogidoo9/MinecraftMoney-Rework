package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.atm.ATMAccounts;
import com.artof.minecraftmoney.atm.ATMRegistry;
import com.artof.minecraftmoney.atm.ATMMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ATMActionPacket(BlockPos pos, boolean deposit, long amount) implements CustomPacketPayload {
    public static final Type<ATMActionPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "atm_action"));
    public static final StreamCodec<FriendlyByteBuf, ATMActionPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, ATMActionPacket::pos,
        ByteBufCodecs.BOOL, ATMActionPacket::deposit,
        ByteBufCodecs.VAR_LONG, ATMActionPacket::amount,
        ATMActionPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ATMActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (packet.amount() <= 0L || packet.pos() == null) return;
            if (player.distanceToSqr(packet.pos().getX() + 0.5, packet.pos().getY() + 0.5,
                    packet.pos().getZ() + 0.5) > 64.0) return;
            if (!player.level().getBlockState(packet.pos()).is(ATMRegistry.ATM_BLOCK.get())) return;
            if (!(player.containerMenu instanceof ATMMenu menu) || !menu.getPos().equals(packet.pos())) return;
            ATMAccounts.transact(player, packet.deposit(), packet.amount());
            ATMAccounts.sync(player);
        });
    }
}
