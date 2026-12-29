package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.government.GovernmentLedger;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.ArrayList;
import java.util.List;

public record PublicJobsSyncPacket(List<Job> jobs) implements CustomPacketPayload {
    public record Job(String id, String title, String description, long payout, String status, String workerId) {}
    public static final Type<PublicJobsSyncPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath("minecraftmoney", "public_jobs_sync"));
    private static final StreamCodec<FriendlyByteBuf, Job> JOB_CODEC = StreamCodec.of(
        (buf, job) -> { buf.writeUtf(job.id()); buf.writeUtf(job.title()); buf.writeUtf(job.description()); buf.writeVarLong(job.payout()); buf.writeUtf(job.status()); buf.writeUtf(job.workerId()); },
        buf -> new Job(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarLong(), buf.readUtf(), buf.readUtf())
    );
    public static final StreamCodec<FriendlyByteBuf, PublicJobsSyncPacket> STREAM_CODEC = StreamCodec.of(
        (buf, packet) -> { buf.writeVarInt(packet.jobs().size()); for (Job job : packet.jobs()) JOB_CODEC.encode(buf, job); },
        buf -> { int count = Math.min(buf.readVarInt(), 256); List<Job> jobs = new ArrayList<>(count); for (int i=0;i<count;i++) jobs.add(JOB_CODEC.decode(buf)); return new PublicJobsSyncPacket(List.copyOf(jobs)); }
    );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void send(ServerPlayer player, GovernmentLedger ledger) {
        List<Job> jobs = ledger.contracts().values().stream().map(c -> new Job(c.id().toString(), c.title(), c.description(), c.payout(), c.status().name(), c.workerId()==null?"":c.workerId().toString())).toList();
        PacketDistributor.sendToPlayer(player, new PublicJobsSyncPacket(jobs), new CustomPacketPayload[0]);
    }
    public static void handle(PublicJobsSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> { if (Minecraft.getInstance().screen instanceof com.artof.minecraftmoney.government.PublicJobsScreen screen) screen.updateJobs(packet.jobs()); });
    }
}
