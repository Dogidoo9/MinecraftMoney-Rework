package com.artof.minecraftmoney.government;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Removes legacy floating job-board nameplates. Job listings now live only in the GUI. */
public final class JobBoardDisplay {
    private JobBoardDisplay() {}

    public static void remove(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        AABB area = new AABB(pos).inflate(3.0);
        for (ArmorStand stand : serverLevel.getEntitiesOfClass(ArmorStand.class, area,
                JobBoardDisplay::isLegacyDisplay)) {
            stand.discard();
        }
    }

    public static void removeAll(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ArmorStand stand && isLegacyDisplay(stand)) stand.discard();
        }
    }

    private static boolean isLegacyDisplay(ArmorStand stand) {
        return stand.isInvisible() && stand.getCustomName() != null
                && stand.getCustomName().getString().startsWith("PUBLIC WORKS");
    }
}