package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.atm.ATMAccounts;
import com.artof.minecraftmoney.data.PlayerCurrencyData;
import com.artof.minecraftmoney.government.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GovernmentActionPacket(BlockPos pos, String action, String id, String a, String b, String c)
        implements CustomPacketPayload {
    public static final Type<GovernmentActionPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "government_action"));
    public static final StreamCodec<FriendlyByteBuf, GovernmentActionPacket> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, GovernmentActionPacket::pos,
        ByteBufCodecs.STRING_UTF8, GovernmentActionPacket::action,
        ByteBufCodecs.STRING_UTF8, GovernmentActionPacket::id,
        ByteBufCodecs.STRING_UTF8, GovernmentActionPacket::a,
        ByteBufCodecs.STRING_UTF8, GovernmentActionPacket::b,
        ByteBufCodecs.STRING_UTF8, GovernmentActionPacket::c,
        GovernmentActionPacket::new
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    private static UUID findContract(GovernmentLedger ledger, String input) {
        try { UUID id = UUID.fromString(input); if (ledger.contracts().containsKey(id)) return id; } catch (IllegalArgumentException ignored) {}
        return ledger.contracts().values().stream().filter(c -> c.status() == GovernmentLedger.ContractStatus.SUBMITTED)
            .filter(c -> c.title().equalsIgnoreCase(input.trim())).map(GovernmentLedger.Contract::id).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No submitted job with that title was found."));
    }

    public static void handle(GovernmentActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || packet.pos() == null) return;
            if (player.distanceToSqr(packet.pos().getX()+0.5, packet.pos().getY()+0.5, packet.pos().getZ()+0.5) > 64.0) return;
            boolean adminMenu = player.containerMenu instanceof GovernmentAdminMenu menu
                && menu.getPos().equals(packet.pos())
                && player.level().getBlockState(packet.pos()).is(GovernmentRegistry.ADMIN_BLOCK.get());
            boolean jobsMenu = player.containerMenu instanceof PublicJobsMenu menu
                && menu.getPos().equals(packet.pos())
                && player.level().getBlockState(packet.pos()).is(GovernmentRegistry.JOB_BOARD_BLOCK.get());
            if (!adminMenu && !jobsMenu) return;
            GovernmentLedger ledger = GovernmentSavedData.get(player.level().getServer()).ledger();
            try {
                switch (packet.action()) {
                    case "refresh" -> {
                        if (!jobsMenu) return;
                        PublicJobsSyncPacket.send(player, ledger);
                        return;
                    }
                    case "assess" -> {
                        if (!adminMenu || !player.level().getServer().getPlayerList().isOp(player.nameAndId())) return;
                        ServerPlayer targetPlayer = player.level().getServer().getPlayerList().getPlayerByName(packet.id());
                        if (targetPlayer == null) throw new IllegalArgumentException("Player must be online. Enter their exact Minecraft username.");
                        UUID target = targetPlayer.getUUID();
                        long value = Long.parseLong(packet.a());
                        double percentage = Double.parseDouble(packet.b());
                        int rate = (int)Math.round(percentage * 100.0);
                        if (value < 0 || !Double.isFinite(percentage) || percentage < 0 || percentage > 1.0) throw new IllegalArgumentException("Weekly rate must be between 0.00% and 1.00%.");
                        ledger.setAssessment(target, value, rate, System.currentTimeMillis() + GovernmentLedger.WEEK_MILLIS);
                        player.sendSystemMessage(Component.literal("Assessment saved: value " + value + ", weekly rate " + String.format(java.util.Locale.ROOT, "%.2f%%", rate / 100.0)));
                    }
                    case "treasury_deposit" -> {
                        if (!adminMenu || !player.level().getServer().getPlayerList().isOp(player.nameAndId())) return;
                        long amount = Long.parseLong(packet.a());
                        ledger.depositTreasury(amount);
                        player.sendSystemMessage(Component.literal("Deposited " + amount
                            + " coins. Government treasury available balance: " + ledger.treasury() + " coins."));
                    }
                    case "publish" -> {
                        if (!adminMenu || !player.level().getServer().getPlayerList().isOp(player.nameAndId())) return;
                        long payout = Long.parseLong(packet.c());
                        GovernmentLedger.Contract contract = ledger.publishContract(packet.a(), packet.b(), payout, System.currentTimeMillis());
                        player.sendSystemMessage(Component.literal("Published contract " + contract.id() + " (reserved " + payout + " coins)."));
                    }
                    case "approve" -> {
                        if (!adminMenu || !player.level().getServer().getPlayerList().isOp(player.nameAndId())) return;
                        UUID id = findContract(ledger, packet.id());
                        GovernmentLedger.Contract c = ledger.contracts().get(id);
                        if (c == null) throw new IllegalArgumentException("Unknown contract.");
                        ServerPlayer worker = player.level().getServer().getPlayerList().getPlayer(c.workerId());
                        if (worker == null) throw new IllegalStateException("Worker must be online before this contract can be approved.");
                        long payout = ledger.approve(id);
                        PlayerCurrencyData.addCurrency(worker, payout);
                        NetworkHandler.sendToPlayer(worker, new SyncCurrencyPacket(PlayerCurrencyData.getCurrency(worker)));
                        worker.sendSystemMessage(Component.literal("Public works contract approved: +" + payout + " coins."));
                        player.sendSystemMessage(Component.literal("Paid " + payout + " coins to " + worker.getName().getString() + "."));
                    }
                    case "reject" -> {
                        if (!adminMenu || !player.level().getServer().getPlayerList().isOp(player.nameAndId())) return;
                        ledger.reject(findContract(ledger, packet.id()));
                        player.sendSystemMessage(Component.literal("Contract rejected; reserved funds refunded."));
                    }
                    case "accept" -> {
                        if (!jobsMenu) return;
                        GovernmentLedger.Contract c = ledger.accept(UUID.fromString(packet.id()), player.getUUID());
                        player.sendSystemMessage(Component.literal("Accepted public works contract: " + c.title()));
                    }
                    case "submit" -> {
                        if (!jobsMenu) return;
                        ledger.submit(UUID.fromString(packet.id()), player.getUUID(), System.currentTimeMillis());
                        player.sendSystemMessage(Component.literal("Contract submitted for government review."));
                    }
                    default -> { return; }
                }
                if (jobsMenu) PublicJobsSyncPacket.send(player, ledger);
                player.containerMenu.broadcastChanges();
            } catch (RuntimeException exception) {
                player.sendSystemMessage(Component.literal("§cGovernment action failed: " + exception.getMessage()));
            }
        });
    }
}
