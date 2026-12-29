package com.artof.minecraftmoney.network;

import com.artof.minecraftmoney.government.PublicJobsScreen;
import net.minecraft.client.Minecraft;
import java.util.List;

public final class PublicJobsClientHandler {
    private PublicJobsClientHandler() {}
    public static void update(List<PublicJobsSyncPacket.Job> jobs) {
        if (Minecraft.getInstance().screen instanceof PublicJobsScreen screen) screen.updateJobs(jobs);
    }
}
