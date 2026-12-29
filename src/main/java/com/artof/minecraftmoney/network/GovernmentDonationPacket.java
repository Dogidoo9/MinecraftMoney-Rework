package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.data.PlayerCurrencyData;
import com.artof.minecraftmoney.government.GovernmentDonationMenu;
import com.artof.minecraftmoney.government.GovernmentRegistry;
import com.artof.minecraftmoney.government.GovernmentSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GovernmentDonationPacket(BlockPos pos, String amount) implements CustomPacketPayload {
    public static final Type<GovernmentDonationPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "government_donation"));
    public static final StreamCodec<FriendlyByteBuf, GovernmentDonationPacket> STREAM_CODEC =
        StreamCodec.composite(BlockPos.STREAM_CODEC, GovernmentDonationPacket::pos,
            ByteBufCodecs.STRING_UTF8, GovernmentDonationPacket::amount, GovernmentDonationPacket::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(GovernmentDonationPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || packet.pos() == null) return;
            if (!(player.containerMenu instanceof GovernmentDonationMenu menu)
                    || !menu.getPos().equals(packet.pos())
                    || !player.level().getBlockState(packet.pos()).is(GovernmentRegistry.DONATION_BLOCK.get())
                    || player.distanceToSqr(packet.pos().getX()+0.5,packet.pos().getY()+0.5,packet.pos().getZ()+0.5)>64.0) return;
            try {
                long donation = Long.parseLong(packet.amount().trim());
                if (donation <= 0L) throw new IllegalArgumentException("Enter an amount greater than zero.");
                long wallet = PlayerCurrencyData.getCurrency(player);
                if (wallet < donation) throw new IllegalArgumentException("You do not have enough coins in your wallet.");
                if (!PlayerCurrencyData.removeCurrency(player, donation))
                    throw new IllegalStateException("The donation could not be withdrawn from your wallet.");
                GovernmentSavedData.get(player.level().getServer()).ledger().donate(donation, player.getGameProfile().name());
                NetworkHandler.sendToPlayer(player, new SyncCurrencyPacket(PlayerCurrencyData.getCurrency(player)));
                player.sendSystemMessage(Component.literal("§aThank you! You donated " + donation + " coins to the government treasury."));
            } catch (NumberFormatException exception) {
                player.sendSystemMessage(Component.literal("§cEnter a valid whole-number donation amount."));
            } catch (RuntimeException exception) {
                player.sendSystemMessage(Component.literal("§cDonation failed: " + exception.getMessage()));
            }
        });
    }
}
